-- Account 1001 transactions
INSERT INTO transactions (transaction_ref, account_id, transaction_type, amount, balance, description, merchant_name, merchant_category, transaction_date, created_at) VALUES
('TXN-2024-001', 1001, 'CREDIT', 5000.00, 15000.00, 'Salary deposit', null, null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-002', 1001, 'DEBIT', 150.50, 14849.50, 'Grocery shopping', 'Whole Foods', 'GROCERIES', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-003', 1001, 'DEBIT', 89.99, 14759.51, 'Online purchase', 'Amazon', 'SHOPPING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-004', 1001, 'DEBIT', 45.00, 14714.51, 'Restaurant', 'The Italian Kitchen', 'DINING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-005', 1001, 'CREDIT', 200.00, 14914.51, 'Refund', 'Electronics Store', 'REFUND', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-006', 1001, 'DEBIT', 1200.00, 13714.51, 'Rent payment', 'Property Management', 'HOUSING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-007', 1001, 'DEBIT', 75.50, 13639.01, 'Utility bill', 'Electric Company', 'UTILITIES', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-008', 1001, 'DEBIT', 60.00, 13579.01, 'Gas station', 'Shell', 'TRANSPORTATION', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-009', 1001, 'TRANSFER', 500.00, 13079.01, 'Transfer to savings', null, 'TRANSFER', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-010', 1001, 'DEBIT', 120.00, 12959.01, 'Gym membership', 'Fitness Center', 'HEALTH', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Account 1002 transactions
INSERT INTO transactions (transaction_ref, account_id, transaction_type, amount, balance, description, merchant_name, merchant_category, transaction_date, created_at) VALUES
('TXN-2024-011', 1002, 'CREDIT', 3500.00, 8500.00, 'Salary deposit', null, null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-012', 1002, 'DEBIT', 200.00, 8300.00, 'Grocery shopping', 'Trader Joes', 'GROCERIES', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-013', 1002, 'DEBIT', 299.99, 8000.01, 'Electronics', 'Best Buy', 'SHOPPING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-014', 1002, 'DEBIT', 55.00, 7945.01, 'Coffee shop', 'Starbucks', 'DINING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-015', 1002, 'DEBIT', 950.00, 6995.01, 'Rent payment', 'Landlord', 'HOUSING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Account 1003 transactions
INSERT INTO transactions (transaction_ref, account_id, transaction_type, amount, balance, description, merchant_name, merchant_category, transaction_date, created_at) VALUES
('TXN-2024-016', 1003, 'CREDIT', 6000.00, 26000.00, 'Salary deposit', null, null, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-017', 1003, 'DEBIT', 2500.00, 23500.00, 'Mortgage payment', 'Bank of America', 'HOUSING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-018', 1003, 'DEBIT', 350.00, 23150.00, 'Car payment', 'Auto Finance', 'TRANSPORTATION', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-019', 1003, 'DEBIT', 180.00, 22970.00, 'Insurance', 'State Farm', 'INSURANCE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-020', 1003, 'DEBIT', 450.00, 22520.00, 'Grocery shopping', 'Costco', 'GROCERIES', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Recent transactions for all accounts
INSERT INTO transactions (transaction_ref, account_id, transaction_type, amount, balance, description, merchant_name, merchant_category, transaction_date, created_at) VALUES
('TXN-2024-021', 1001, 'DEBIT', 35.00, 12924.01, 'Coffee', 'Local Cafe', 'DINING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-022', 1001, 'DEBIT', 89.99, 12834.02, 'Clothing', 'H&M', 'SHOPPING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-023', 1001, 'CREDIT', 100.00, 12934.02, 'Cashback reward', 'Credit Card', 'CREDIT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-024', 1002, 'DEBIT', 125.00, 6870.01, 'Restaurant', 'Thai Kitchen', 'DINING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-025', 1003, 'DEBIT', 75.00, 22445.00, 'Gas station', 'Chevron', 'TRANSPORTATION', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-026', 1001, 'FEE', 15.00, 12919.02, 'Service fee', 'Bank', 'FEE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-027', 1002, 'DEBIT', 200.00, 6670.01, 'Online shopping', 'eBay', 'SHOPPING', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('TXN-2024-028', 1003, 'CREDIT', 1500.00, 23945.00, 'Bonus payment', 'Employer', 'CREDIT', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
