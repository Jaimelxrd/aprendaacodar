ALTER TABLE payments DROP CONSTRAINT IF EXISTS payments_transaction_reference_key;
ALTER TABLE payments ALTER COLUMN transaction_reference DROP NOT NULL;
ALTER TABLE payments ADD COLUMN payer_contact VARCHAR(30);
ALTER TABLE ebook_purchases ADD COLUMN payer_contact VARCHAR(30);