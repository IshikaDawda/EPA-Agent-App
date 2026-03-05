package com.epa.agent.m2.util;

import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Simulates latency without using Thread.sleep() by performing CPU-intensive operations.
 * Latency increases over time and recovers after 5 hours.
 */
@Component
public class LatencySimulator {

    private final LocalDateTime startTime;
    private static final long DEGRADATION_PERIOD_HOURS = 5;
    private static final long CYCLE_PERIOD_HOURS = 10; // 5 hours degradation + 5 hours normal

    public LatencySimulator() {
        this.startTime = LocalDateTime.now();
    }

    /**
     * Introduces latency based on elapsed time since service start.
     * Latency increases for first 5 hours, then recovers to normal.
     */
    public void simulateLatency() {
        Duration elapsed = Duration.between(startTime, LocalDateTime.now());
        long elapsedHours = elapsed.toHours();
        long cyclePosition = elapsedHours % CYCLE_PERIOD_HOURS;

        int latencyIterations;
        if (cyclePosition < DEGRADATION_PERIOD_HOURS) {
            // Degradation phase: increase latency linearly
            double degradationFactor = (double) cyclePosition / DEGRADATION_PERIOD_HOURS;
            latencyIterations = (int) (1000 + degradationFactor * 9000); // 1000 to 10000
        } else {
            // Recovery phase: back to normal
            latencyIterations = 1000;
        }

        performCpuIntensiveWork(latencyIterations);
    }

    /**
     * Simulates database latency with CPU-intensive operations.
     */
    public void simulateDatabaseLatency() {
        Duration elapsed = Duration.between(startTime, LocalDateTime.now());
        long elapsedHours = elapsed.toHours();
        long cyclePosition = elapsedHours % CYCLE_PERIOD_HOURS;

        int latencyIterations;
        if (cyclePosition < DEGRADATION_PERIOD_HOURS) {
            double degradationFactor = (double) cyclePosition / DEGRADATION_PERIOD_HOURS;
            latencyIterations = (int) (2000 + degradationFactor * 13000); // 2000 to 15000
        } else {
            latencyIterations = 2000;
        }

        performCpuIntensiveWork(latencyIterations);
    }

    /**
     * Performs CPU-intensive operations to simulate latency.
     * Combines multiple techniques to create realistic processing delays.
     */
    private void performCpuIntensiveWork(int iterations) {
        // Technique 1: Prime number calculations
        for (int i = 0; i < iterations / 10; i++) {
            calculatePrimes(100);
        }

        // Technique 2: String operations
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < iterations / 5; i++) {
            sb.append("X").reverse();
        }

        // Technique 3: Mathematical operations
        double result = 0.0;
        for (int i = 0; i < iterations; i++) {
            result += Math.sqrt(Math.pow(i, 2) + Math.sin(i));
        }

        // Technique 4: List operations
        List<Integer> numbers = new ArrayList<>();
        for (int i = 0; i < iterations / 20; i++) {
            numbers.add(i);
            numbers.remove(0);
        }

        // Technique 5: Hash calculations
        int hash = 0;
        for (int i = 0; i < iterations / 10; i++) {
            hash = hash * 31 + String.valueOf(i).hashCode();
        }
    }

    /**
     * Calculates prime numbers up to the given limit.
     */
    private List<Integer> calculatePrimes(int limit) {
        List<Integer> primes = new ArrayList<>();
        for (int num = 2; num <= limit; num++) {
            if (isPrime(num)) {
                primes.add(num);
            }
        }
        return primes;
    }

    /**
     * Checks if a number is prime.
     */
    private boolean isPrime(int num) {
        if (num < 2) return false;
        for (int i = 2; i <= Math.sqrt(num); i++) {
            if (num % i == 0) return false;
        }
        return true;
    }

    /**
     * Returns current latency status information.
     */
    public String getLatencyStatus() {
        Duration elapsed = Duration.between(startTime, LocalDateTime.now());
        long elapsedHours = elapsed.toHours();
        long elapsedMinutes = elapsed.toMinutes() % 60;
        long cyclePosition = elapsedHours % CYCLE_PERIOD_HOURS;

        String phase;
        double degradationPercent;

        if (cyclePosition < DEGRADATION_PERIOD_HOURS) {
            phase = "DEGRADING";
            degradationPercent = (double) cyclePosition / DEGRADATION_PERIOD_HOURS * 100;
        } else {
            phase = "RECOVERED";
            degradationPercent = 0;
        }

        return String.format(
            "Phase: %s | Elapsed: %dh %dm | Degradation: %.1f%% | Cycle: %d/%d hours",
            phase, elapsedHours, elapsedMinutes, degradationPercent, cyclePosition, CYCLE_PERIOD_HOURS
        );
    }
}
