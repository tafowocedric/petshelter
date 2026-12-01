INSERT INTO animals (name, species, breed, age, gender, weight, color, description, is_trained, is_indoor, can_fly)

SELECT * FROM (VALUES
    ('Rex', 'DOG', 'Labrador', 3, 'MALE', 25.50, 'Golden', 'Friendly and energetic', 1, NULL, NULL),
    ('Buddy','DOG', 'Golden Retriever', 5, 'MALE', 30.00, 'Cream', 'Loves children and walks', 1, NULL, NULL),
    ('Whiskers', 'CAT',  'Persian', 2, 'FEMALE', 4.20, 'White', 'Calm and affectionate', NULL, 1, NULL),
    ('Mittens', 'CAT',  'Siamese', 4, 'FEMALE', 3.80, 'Cream', 'Curious and playful', NULL, 1,    NULL),
    ('Tweety', 'BIRD', 'Canary', 1, 'MALE', 0.02, 'Yellow', 'Loves to sing', NULL, NULL, 1),
    ('Coco', 'BIRD', 'Parrot', 7, 'FEMALE', 0.45, 'Green', 'Can mimic words', NULL, NULL, 1)
)

WHERE NOT EXISTS (SELECT 1 FROM users);

INSERT INTO users (username, password, full_name, email, phone, role)
SELECT * FROM (VALUES
    ('admin', '$2a$12$wqdDeWaQPOXkWqPgoYkJZeVZNTOXW2ykqgyv6Z.KpnYHJOol7hqia', 'System Administrator', 'admin@shelter.com', '+1234567890', 'ADMIN'),
    ('john_doe', '$2a$12$wqdDeWaQPOXkWqPgoYkJZeVZNTOXW2ykqgyv6Z.KpnYHJOol7hqia', 'John Doe', 'john@example.com', '+1234567891', 'CLIENT')
)
WHERE NOT EXISTS (SELECT 1 FROM users);
