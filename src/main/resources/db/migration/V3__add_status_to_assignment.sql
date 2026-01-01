-- Add status column to assignment table
ALTER TABLE assignment
ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'PENDING';

-- Update existing assignments to have PENDING status
UPDATE assignment SET status = 'PENDING' WHERE status IS NULL OR status = '';
