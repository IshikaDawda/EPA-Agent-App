import http from 'k6/http';
import { check, sleep } from 'k6';
import { Rate, Trend, Counter } from 'k6/metrics';
import { randomIntBetween } from 'https://jslib.k6.io/k6-utils/1.2.0/index.js';

// Custom metrics
const errorRate = new Rate('errors');
const requestDuration = new Trend('request_duration');
const successfulRequests = new Counter('successful_requests');
const failedRequests = new Counter('failed_requests');

// Load test configuration
export const options = {
  scenarios: {
    constant_load: {
      executor: 'constant-arrival-rate',
      rate: 100, // 100 requests per second
      timeUnit: '1s',
      duration: '24h', // Run for 24 hours
      preAllocatedVUs: 50, // Pre-allocate 50 virtual users
      maxVUs: 200, // Allow up to 200 VUs if needed
    },
  },
  thresholds: {
    http_req_duration: ['p(95)<500'], // 95% of requests should be below 500ms
    http_req_failed: ['rate<0.1'], // Less than 10% of requests should fail
    errors: ['rate<0.1'],
  },
};

// API Gateway base URL
const BASE_URL = 'http://host.docker.internal:8080';

// Request scenarios with weights
const scenarios = [
  // Service M1 - Products (50% of traffic)
  { name: 'M1_Get_All_Products', method: 'GET', url: `${BASE_URL}/m1/api/products`, weight: 20 },
  { name: 'M1_Get_Product_By_ID', method: 'GET', url: `${BASE_URL}/m1/api/products/`, idRange: [1, 10], weight: 15 },
  { name: 'M1_Search_Products', method: 'GET', url: `${BASE_URL}/m1/api/products/search?name=laptop`, weight: 10 },
  {
    name: 'M1_Create_Product',
    method: 'POST',
    url: `${BASE_URL}/m1/api/products`,
    headers: { 'Content-Type': 'application/json' },
    body: () => JSON.stringify({
      name: `Product_${Date.now()}`,
      price: randomIntBetween(10, 1000),
      category: ['Electronics', 'Books', 'Clothing'][randomIntBetween(0, 2)]
    }),
    weight: 5
  },

  // Service M2 - Orders (30% of traffic)
  { name: 'M2_Get_All_Orders', method: 'GET', url: `${BASE_URL}/m2/api/orders`, weight: 20 },
  { name: 'M2_Get_Order_By_ID', method: 'GET', url: `${BASE_URL}/m2/api/orders/`, idRange: [1, 10], weight: 15 },
  { name: 'M2_Orders_By_Status', method: 'GET', url: `${BASE_URL}/m2/api/orders/status/PENDING`, weight: 10 },

  // Service M3 - Transactions (20% of traffic)
  { name: 'M3_Get_All_Transactions', method: 'GET', url: `${BASE_URL}/m3/api/transactions`, weight: 15 },
  { name: 'M3_Get_Transaction_By_ID', method: 'GET', url: `${BASE_URL}/m3/api/transactions/`, idRange: [1, 10], weight: 10 },
  { name: 'M3_Account_Analysis', method: 'GET', url: `${BASE_URL}/m3/api/transactions/account/1001/analysis`, weight: 5 },

  // Health checks (minimal traffic)
  { name: 'Health_M1', method: 'GET', url: `${BASE_URL}/m1/api/products/health`, weight: 2 },
  { name: 'Health_M2', method: 'GET', url: `${BASE_URL}/m2/api/orders/health`, weight: 2 },
  { name: 'Health_M3', method: 'GET', url: `${BASE_URL}/m3/api/transactions/health`, weight: 2 },
];

// Calculate total weight
const totalWeight = scenarios.reduce((sum, scenario) => sum + scenario.weight, 0);

// Select a scenario based on weights
function selectScenario() {
  const random = Math.random() * totalWeight;
  let cumulative = 0;

  for (const scenario of scenarios) {
    cumulative += scenario.weight;
    if (random <= cumulative) {
      return scenario;
    }
  }

  return scenarios[0]; // Fallback
}

// Main test function
export default function () {
  const scenario = selectScenario();

  let url = scenario.url;
  let requestBody = null;
  let params = {
    headers: scenario.headers || {},
    tags: { name: scenario.name },
  };

  // Add random ID if needed
  if (scenario.idRange) {
    url += randomIntBetween(scenario.idRange[0], scenario.idRange[1]);
  }

  // Prepare body if needed
  if (scenario.body) {
    requestBody = typeof scenario.body === 'function' ? scenario.body() : JSON.stringify(scenario.body);
  }

  // Execute request
  const startTime = new Date().getTime();
  let response;

  try {
    if (scenario.method === 'GET') {
      response = http.get(url, params);
    } else if (scenario.method === 'POST') {
      response = http.post(url, requestBody, params);
    } else if (scenario.method === 'PUT') {
      response = http.put(url, requestBody, params);
    } else if (scenario.method === 'DELETE') {
      response = http.del(url, params);
    }

    const duration = new Date().getTime() - startTime;
    requestDuration.add(duration);

    // Check response
    const success = check(response, {
      'status is 200': (r) => r.status === 200,
      'status is not 5xx': (r) => r.status < 500,
      'response time < 1000ms': (r) => r.timings.duration < 1000,
    });

    if (success) {
      successfulRequests.add(1);
    } else {
      failedRequests.add(1);
      errorRate.add(1);
      console.error(`Failed: ${scenario.name} - Status: ${response.status} - URL: ${url}`);
    }

    // Log slow requests
    if (response.timings.duration > 2000) {
      console.warn(`Slow request: ${scenario.name} - ${response.timings.duration}ms - URL: ${url}`);
    }

  } catch (error) {
    errorRate.add(1);
    failedRequests.add(1);
    console.error(`Error in ${scenario.name}: ${error.message}`);
  }

  // Small random sleep to simulate realistic user behavior
  sleep(randomIntBetween(0, 2) / 10); // 0-200ms
}

// Setup function - runs once at the start
export function setup() {
  console.log('=== Load Test Setup ===');
  console.log(`Target: ${BASE_URL}`);
  console.log('Configuration: 100 RPS for 24 hours');
  console.log('Total scenarios:', scenarios.length);
  console.log('======================');

  // Warm-up: Check if services are reachable
  const healthChecks = [
    `${BASE_URL}/m1/api/products/health`,
    `${BASE_URL}/m2/api/orders/health`,
    `${BASE_URL}/m3/api/transactions/health`,
  ];

  for (const url of healthChecks) {
    const response = http.get(url);
    console.log(`Health check ${url}: ${response.status}`);
    if (response.status !== 200) {
      console.warn(`Warning: Service at ${url} is not responding correctly`);
    }
  }
}

// Teardown function - runs once at the end
export function teardown(data) {
  console.log('=== Load Test Complete ===');
  console.log('Test duration: 24 hours');
  console.log('Target RPS: 100');
  console.log('Check Grafana dashboard for detailed metrics');
  console.log('==========================');
}
