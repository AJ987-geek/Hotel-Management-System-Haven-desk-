-- Run once on an existing hotel database whose staff_members table predates these fields.
ALTER TABLE staff_members
    ADD COLUMN phone VARCHAR(30) NULL,
    ADD COLUMN salary DECIMAL(12,2) NULL,
    ADD COLUMN address VARCHAR(255) NULL;
