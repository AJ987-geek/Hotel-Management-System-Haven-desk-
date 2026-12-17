-- Run once against the hotel database before using the updated application.
ALTER TABLE bookings ADD COLUMN actual_check_in DATETIME NULL;
