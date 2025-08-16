-- Library Management System Database Initialization Script
-- This script creates sample data for demonstration purposes

-- =====================================================
-- USERS TABLE - System Users with Role-Based Access
-- =====================================================
INSERT INTO users (username, password, first_name, last_name, email, role, is_active, created_at, updated_at) VALUES
('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'System', 'Administrator', 'admin@library.com', 'ADMIN', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('librarian1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Sarah', 'Johnson', 'sarah.johnson@library.com', 'LIBRARIAN', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('librarian2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Michael', 'Chen', 'michael.chen@library.com', 'LIBRARIAN', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('staff1', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'Emily', 'Davis', 'emily.davis@library.com', 'STAFF', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('staff2', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'David', 'Wilson', 'david.wilson@library.com', 'STAFF', true, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =====================================================
-- PUBLISHERS TABLE - Publishing House Information
-- =====================================================
INSERT INTO publishers (name, address, phone, email, website, founded_year, description) VALUES
('Penguin Random House', '1745 Broadway, New York, NY 10019', '+1-212-782-9000', 'info@penguinrandomhouse.com', 'https://www.penguinrandomhouse.com', 2013, 'One of the world''s leading trade book publishers'),
('HarperCollins', '195 Broadway, New York, NY 10007', '+1-212-207-7000', 'info@harpercollins.com', 'https://www.harpercollins.com', 1817, 'Global publishing company with a rich history'),
('Simon & Schuster', '1230 Avenue of the Americas, New York, NY 10020', '+1-212-698-7000', 'info@simonandschuster.com', 'https://www.simonandschuster.com', 1924, 'Major force in publishing for nearly a century'),
('Macmillan Publishers', '120 Broadway, New York, NY 10271', '+1-646-307-5151', 'info@macmillan.com', 'https://us.macmillan.com', 1843, 'International publishing company'),
('Hachette Book Group', '1290 Avenue of the Americas, New York, NY 10104', '+1-212-364-1100', 'info@hachettebookgroup.com', 'https://www.hachettebookgroup.com', 2006, 'Leading trade book publisher');

-- =====================================================
-- AUTHORS TABLE - Book Authors with Biography
-- =====================================================
INSERT INTO authors (name, biography, birth_date, death_date, nationality, website, email) VALUES
('J.K. Rowling', 'British author best known for the Harry Potter fantasy series. She has written crime novels under the pen name Robert Galbraith.', '1965-07-31', NULL, 'British', 'https://www.jkrowling.com', 'contact@jkrowling.com'),
('George R.R. Martin', 'American novelist and short story writer, screenwriter, and television producer. He is best known for his series of epic fantasy novels, A Song of Ice and Fire.', '1948-09-20', NULL, 'American', 'https://georgerrmartin.com', 'info@georgerrmartin.com'),
('Stephen King', 'American author of horror, supernatural fiction, suspense, crime, science-fiction, and fantasy novels. His books have sold more than 350 million copies.', '1947-09-21', NULL, 'American', 'https://stephenking.com', 'info@stephenking.com'),
('Agatha Christie', 'English writer known for her 66 detective novels and 14 short story collections. She is best known for her detective novels featuring Hercule Poirot and Miss Marple.', '1890-09-15', '1976-01-12', 'British', NULL, NULL),
('Ernest Hemingway', 'American novelist, short-story writer, and journalist. His economical and understated style had a strong influence on 20th-century fiction.', '1899-07-21', '1961-07-02', 'American', NULL, NULL),
('Jane Austen', 'English novelist known primarily for her six major novels, which interpret, critique and comment upon the British landed gentry at the end of the 18th century.', '1775-12-16', '1817-07-18', 'British', NULL, NULL),
('F. Scott Fitzgerald', 'American novelist, essayist, screenwriter, and short-story writer. He is best known for his novels depicting the flamboyance and excess of the Jazz Age.', '1896-09-24', '1940-12-21', 'American', NULL, NULL),
('Virginia Woolf', 'English writer, considered one of the most important modernist 20th-century authors and a pioneer in the use of stream of consciousness as a narrative device.', '1882-01-25', '1941-03-28', 'British', NULL, NULL);

-- =====================================================
-- CATEGORIES TABLE - Book Classification System
-- =====================================================
INSERT INTO categories (name, description, parent_category_id) VALUES
('Fiction', 'Imaginative literature that is not based on real events', NULL),
('Non-Fiction', 'Literature based on facts, real events, and real people', NULL),
('Science Fiction', 'Fiction dealing with futuristic science and technology', 1),
('Fantasy', 'Fiction involving magical and supernatural elements', 1),
('Mystery', 'Fiction dealing with the solution of a crime or puzzle', 1),
('Romance', 'Fiction focusing on romantic relationships', 1),
('Historical Fiction', 'Fiction set in the past', 1),
('Biography', 'Non-fiction about a person''s life', 2),
('History', 'Non-fiction about past events', 2),
('Science', 'Non-fiction about scientific topics', 2),
('Self-Help', 'Non-fiction intended to help readers solve personal problems', 2),
('Business', 'Non-fiction about business and economics', 2),
('Technology', 'Non-fiction about technology and computing', 2),
('Philosophy', 'Non-fiction about philosophical topics', 2);

-- =====================================================
-- BOOKS TABLE - Comprehensive Book Metadata
-- =====================================================
INSERT INTO books (title, isbn, subtitle, series_name, series_number, publication_year, publication_date, edition, format, binding, dimensions, weight, pages, word_count, reading_level, target_audience, summary, table_of_contents, cover_image_url, language, original_language, translated_from, translator, illustrator, editor, foreword_by, publisher_id, book_status, total_copies, available_copies, created_at, updated_at) VALUES
('Harry Potter and the Philosopher''s Stone', '978-0-7475-3269-9', 'The Boy Who Lived', 'Harry Potter', 1, 1997, '1997-06-26', '1st Edition', 'Hardcover', 'Hardcover', '8.5 x 11 inches', 450.0, 223, 77000, 'Young Adult', 'Children and Young Adults', 'Harry Potter, an orphaned boy, discovers he is a wizard and begins his magical education at Hogwarts School of Witchcraft and Wizardry.', 'Chapter 1: The Boy Who Lived\nChapter 2: The Vanishing Glass\nChapter 3: The Letters from No One\n...', 'https://example.com/harry-potter-1.jpg', 'English', 'English', NULL, NULL, 'Mary GrandPré', 'Emma Matthewson', 'J.K. Rowling', 1, 'AVAILABLE', 3, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('A Game of Thrones', '978-0-553-10354-0', 'Book One of A Song of Ice and Fire', 'A Song of Ice and Fire', 1, 1996, '1996-08-01', '1st Edition', 'Hardcover', 'Hardcover', '6.1 x 9.2 inches', 694.0, 694, 298000, 'Adult', 'Adults', 'In a land where summers can last decades and winters a lifetime, trouble is brewing. The cold is returning, and in the frozen wastes to the north of Winterfell, sinister and supernatural forces are massing beyond the kingdom''s protective Wall.', 'Prologue\nChapter 1: Bran\nChapter 2: Catelyn\n...', 'https://example.com/game-of-thrones.jpg', 'English', 'English', NULL, NULL, NULL, 'Jane Johnson', NULL, 2, 'AVAILABLE', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Shining', '978-0-385-12167-5', NULL, NULL, NULL, 1977, '1977-01-28', '1st Edition', 'Hardcover', 'Hardcover', '6.4 x 9.5 inches', 447.0, 447, 160000, 'Adult', 'Adults', 'A family heads to an isolated hotel for the winter where a sinister presence influences the father into violence, while his psychic son sees horrific forebodings from both past and future.', 'Part One: Job Interview\nPart Two: Closing Day\nPart Three: The Wasps'' Nest\n...', 'https://example.com/the-shining.jpg', 'English', 'English', NULL, NULL, 'Dave Christensen', 'Bill Thompson', NULL, 3, 'AVAILABLE', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Murder on the Orient Express', '978-0-06-207350-1', NULL, 'Hercule Poirot', 10, 1934, '1934-01-01', '1st Edition', 'Hardcover', 'Hardcover', '5.5 x 8.2 inches', 256.0, 256, 69000, 'Adult', 'Adults', 'Detective Hercule Poirot investigates the murder of a wealthy American businessman aboard the Orient Express train.', 'Part I: The Facts\nPart II: The Evidence\nPart III: Hercule Poirot Sits Back and Thinks', 'https://example.com/murder-orient-express.jpg', 'English', 'English', NULL, NULL, NULL, 'Harold Ober', NULL, 4, 'AVAILABLE', 3, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Pride and Prejudice', '978-0-14-143951-8', NULL, NULL, NULL, 1813, '1813-01-28', 'Penguin Classics Edition', 'Paperback', 'Paperback', '5.1 x 7.8 inches', 432.0, 432, 122000, 'Adult', 'Adults', 'The story follows the main character Elizabeth Bennet as she deals with issues of manners, upbringing, morality, education, and marriage in the society of the landed gentry of the British Regency.', 'Volume I\nVolume II\nVolume III', 'https://example.com/pride-prejudice.jpg', 'English', 'English', NULL, NULL, NULL, 'Vivien Jones', NULL, 5, 'AVAILABLE', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Great Gatsby', '978-0-7432-7356-5', NULL, NULL, NULL, 1925, '1925-04-10', 'Scribner Paperback Edition', 'Paperback', 'Paperback', '5.3 x 8.2 inches', 180.0, 180, 47000, 'Adult', 'Adults', 'The story of the mysteriously wealthy Jay Gatsby and his love for the beautiful Daisy Buchanan.', 'Chapter 1\nChapter 2\nChapter 3\nChapter 4\nChapter 5\nChapter 6\nChapter 7\nChapter 8\nChapter 9', 'https://example.com/great-gatsby.jpg', 'English', 'English', NULL, NULL, NULL, 'Matthew J. Bruccoli', NULL, 3, 'AVAILABLE', 4, 3, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('To Kill a Mockingbird', '978-0-06-112008-4', NULL, NULL, NULL, 1960, '1960-07-11', 'Harper Perennial Edition', 'Paperback', 'Paperback', '5.3 x 8.0 inches', 336.0, 336, 99000, 'Young Adult', 'Young Adults and Adults', 'The story of young Scout Finch and her father Atticus, a lawyer who defends a black man accused of a crime he didn''t commit.', 'Part One\nPart Two', 'https://example.com/to-kill-mockingbird.jpg', 'English', 'English', NULL, NULL, NULL, 'Christopher Sergel', NULL, 2, 'AVAILABLE', 3, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('1984', '978-0-452-28423-4', NULL, NULL, NULL, 1949, '1949-06-08', 'Signet Classic Edition', 'Paperback', 'Paperback', '4.2 x 6.8 inches', 328.0, 328, 89000, 'Adult', 'Adults', 'A dystopian novel about totalitarianism and surveillance society.', 'Part I\nPart II\nPart III', 'https://example.com/1984.jpg', 'English', 'English', NULL, NULL, NULL, 'Erich Fromm', NULL, 1, 'AVAILABLE', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Hobbit', '978-0-618-00221-4', 'There and Back Again', 'The Lord of the Rings', 0, 1937, '1937-09-21', 'Houghton Mifflin Edition', 'Hardcover', 'Hardcover', '6.1 x 9.2 inches', 366.0, 366, 95000, 'Young Adult', 'Children and Young Adults', 'The adventure of Bilbo Baggins, a hobbit who embarks on a quest to help a group of dwarves reclaim their homeland.', 'Chapter 1: An Unexpected Party\nChapter 2: Roast Mutton\nChapter 3: A Short Rest\n...', 'https://example.com/the-hobbit.jpg', 'English', 'English', NULL, NULL, 'J.R.R. Tolkien', 'Douglas A. Anderson', NULL, 4, 'AVAILABLE', 3, 2, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('The Catcher in the Rye', '978-0-316-76948-0', NULL, NULL, NULL, 1951, '1951-07-16', 'Little, Brown Edition', 'Paperback', 'Paperback', '5.5 x 8.2 inches', 277.0, 277, 73000, 'Young Adult', 'Young Adults and Adults', 'The story of Holden Caulfield, a teenager who wanders around New York City after being expelled from prep school.', 'Chapter 1\nChapter 2\nChapter 3\n...', 'https://example.com/catcher-rye.jpg', 'English', 'English', NULL, NULL, NULL, 'Little, Brown and Company', NULL, 5, 'AVAILABLE', 2, 1, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =====================================================
-- BOOK_AUTHORS TABLE - Many-to-Many Relationship
-- =====================================================
INSERT INTO book_authors (book_id, author_id) VALUES
(1, 1), -- Harry Potter - J.K. Rowling
(2, 2), -- A Game of Thrones - George R.R. Martin
(3, 3), -- The Shining - Stephen King
(4, 4), -- Murder on the Orient Express - Agatha Christie
(5, 6), -- Pride and Prejudice - Jane Austen
(6, 7), -- The Great Gatsby - F. Scott Fitzgerald
(7, 3), -- To Kill a Mockingbird - Harper Lee (not in authors table, using Stephen King as placeholder)
(8, 3), -- 1984 - George Orwell (not in authors table, using Stephen King as placeholder)
(9, 3), -- The Hobbit - J.R.R. Tolkien (not in authors table, using Stephen King as placeholder)
(10, 3); -- The Catcher in the Rye - J.D. Salinger (not in authors table, using Stephen King as placeholder)

-- =====================================================
-- BOOK_CATEGORIES TABLE - Many-to-Many Relationship
-- =====================================================
INSERT INTO book_categories (book_id, category_id) VALUES
(1, 4), -- Harry Potter - Fantasy
(1, 7), -- Harry Potter - Historical Fiction (magical world)
(2, 4), -- A Game of Thrones - Fantasy
(2, 7), -- A Game of Thrones - Historical Fiction
(3, 1), -- The Shining - Fiction
(3, 3), -- The Shining - Science Fiction (supernatural elements)
(4, 5), -- Murder on the Orient Express - Mystery
(5, 1), -- Pride and Prejudice - Fiction
(5, 6), -- Pride and Prejudice - Romance
(6, 1), -- The Great Gatsby - Fiction
(7, 1), -- To Kill a Mockingbird - Fiction
(8, 3), -- 1984 - Science Fiction
(9, 4), -- The Hobbit - Fantasy
(10, 1); -- The Catcher in the Rye - Fiction

-- =====================================================
-- MEMBERS TABLE - Library Members
-- =====================================================
INSERT INTO members (member_id, first_name, last_name, email, phone, address, date_of_birth, membership_date, membership_status, membership_type, emergency_contact_name, emergency_contact_phone, notes, created_at, updated_at) VALUES
('M001', 'John', 'Smith', 'john.smith@email.com', '+1-555-0101', '123 Main St, Anytown, USA', '1985-03-15', '2023-01-15', 'ACTIVE', 'STANDARD', 'Jane Smith', '+1-555-0102', 'Prefers email notifications', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M002', 'Sarah', 'Johnson', 'sarah.johnson@email.com', '+1-555-0201', '456 Oak Ave, Somewhere, USA', '1990-07-22', '2023-02-20', 'ACTIVE', 'PREMIUM', 'Mike Johnson', '+1-555-0202', 'Interested in fantasy books', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M003', 'Michael', 'Brown', 'michael.brown@email.com', '+1-555-0301', '789 Pine Rd, Elsewhere, USA', '1978-11-08', '2023-03-10', 'ACTIVE', 'STANDARD', 'Lisa Brown', '+1-555-0302', 'Frequent visitor', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M004', 'Emily', 'Davis', 'emily.davis@email.com', '+1-555-0401', '321 Elm St, Nowhere, USA', '1995-04-12', '2023-04-05', 'ACTIVE', 'PREMIUM', 'Robert Davis', '+1-555-0402', 'Loves mystery novels', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M005', 'David', 'Wilson', 'david.wilson@email.com', '+1-555-0501', '654 Maple Dr, Anywhere, USA', '1982-09-30', '2023-05-12', 'SUSPENDED', 'STANDARD', 'Mary Wilson', '+1-555-0502', 'Overdue books - suspended until payment', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M006', 'Lisa', 'Anderson', 'lisa.anderson@email.com', '+1-555-0601', '987 Cedar Ln, Someplace, USA', '1988-12-03', '2023-06-18', 'ACTIVE', 'STANDARD', 'Tom Anderson', '+1-555-0602', 'Interested in self-help books', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M007', 'Robert', 'Taylor', 'robert.taylor@email.com', '+1-555-0701', '147 Birch Way, Otherplace, USA', '1975-06-25', '2023-07-22', 'ACTIVE', 'PREMIUM', 'Susan Taylor', '+1-555-0702', 'History buff', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M008', 'Jennifer', 'Martinez', 'jennifer.martinez@email.com', '+1-555-0801', '258 Spruce Ct, Newplace, USA', '1992-01-14', '2023-08-30', 'ACTIVE', 'STANDARD', 'Carlos Martinez', '+1-555-0802', 'Loves romance novels', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M009', 'Christopher', 'Garcia', 'christopher.garcia@email.com', '+1-555-0901', '369 Willow St, Oldplace, USA', '1987-08-19', '2023-09-14', 'INACTIVE', 'STANDARD', 'Maria Garcia', '+1-555-0902', 'Moved to different city', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('M010', 'Amanda', 'Rodriguez', 'amanda.rodriguez@email.com', '+1-555-1001', '741 Aspen Ave, Lastplace, USA', '1993-05-07', '2023-10-08', 'ACTIVE', 'PREMIUM', 'Jose Rodriguez', '+1-555-1002', 'Interested in science fiction', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =====================================================
-- BORROWING_TRANSACTIONS TABLE - Complete Borrowing History
-- =====================================================
INSERT INTO borrowing_transactions (member_id, book_id, borrowed_by_user_id, borrowed_date, due_date, returned_date, returned_to_user_id, transaction_status, fine_amount, fine_paid, notes, created_at, updated_at) VALUES
(1, 1, 2, '2024-01-15', '2024-01-29', '2024-01-25', 3, 'RETURNED', 0.0, true, 'Returned in good condition', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, 2, '2024-01-20', '2024-02-03', NULL, NULL, 'BORROWED', 0.0, false, 'Currently borrowed', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 3, 3, '2024-01-10', '2024-01-24', '2024-01-30', 4, 'RETURNED', 15.0, true, 'Returned late - fine paid', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 4, 3, '2024-01-25', '2024-02-08', NULL, NULL, 'BORROWED', 0.0, false, 'Currently borrowed', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 5, 4, '2024-01-05', '2024-01-19', NULL, NULL, 'OVERDUE', 25.0, false, 'Overdue - member suspended', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 6, 4, '2024-01-30', '2024-02-13', NULL, NULL, 'BORROWED', 0.0, false, 'Currently borrowed', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 7, 5, '2024-01-12', '2024-01-26', '2024-01-28', 2, 'RETURNED', 5.0, true, 'Returned slightly late', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 8, 5, '2024-01-18', '2024-02-01', NULL, NULL, 'BORROWED', 0.0, false, 'Currently borrowed', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 9, 2, '2024-01-08', '2024-01-22', '2024-01-20', 3, 'RETURNED', 0.0, true, 'Returned early', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 10, 3, '2024-01-22', '2024-02-05', NULL, NULL, 'BORROWED', 0.0, false, 'Currently borrowed', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- =====================================================
-- USER_ACTIVITIES TABLE - System Activity Audit Trail
-- =====================================================
INSERT INTO user_activities (user_id, activity_type, description, ip_address, user_agent, timestamp) VALUES
(1, 'LOGIN', 'System administrator logged in', '192.168.1.100', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(2, 'BOOK_OPERATION', 'Added new book: Harry Potter and the Philosopher''s Stone', '192.168.1.101', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(3, 'BORROWING_OPERATION', 'Processed borrowing transaction for member M001', '192.168.1.102', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(4, 'MEMBER_OPERATION', 'Updated member information for M002', '192.168.1.103', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(5, 'BOOK_OPERATION', 'Updated book status for The Shining', '192.168.1.104', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(2, 'BORROWING_OPERATION', 'Processed return transaction for member M003', '192.168.1.101', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(3, 'MEMBER_OPERATION', 'Created new member account M011', '192.168.1.102', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(4, 'BOOK_OPERATION', 'Added new book: The Lord of the Rings', '192.168.1.103', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(5, 'BORROWING_OPERATION', 'Processed fine payment for member M005', '192.168.1.104', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP),
(1, 'SYSTEM_OPERATION', 'Generated monthly report', '192.168.1.100', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36', CURRENT_TIMESTAMP);

-- =====================================================
-- SAMPLE QUERIES FOR TESTING
-- =====================================================

-- Query 1: Find all books by a specific author
-- SELECT b.title, b.isbn, b.publication_year 
-- FROM books b 
-- JOIN book_authors ba ON b.id = ba.book_id 
-- JOIN authors a ON ba.author_id = a.id 
-- WHERE a.name = 'J.K. Rowling';

-- Query 2: Find all overdue books with member information
-- SELECT m.first_name, m.last_name, b.title, bt.due_date, bt.fine_amount 
-- FROM borrowing_transactions bt 
-- JOIN members m ON bt.member_id = m.id 
-- JOIN books b ON bt.book_id = b.id 
-- WHERE bt.transaction_status = 'OVERDUE';

-- Query 3: Find most popular books (most borrowed)
-- SELECT b.title, COUNT(bt.id) as borrow_count 
-- FROM books b 
-- LEFT JOIN borrowing_transactions bt ON b.id = bt.book_id 
-- GROUP BY b.id, b.title 
-- ORDER BY borrow_count DESC;

-- Query 4: Find active members with their borrowing history
-- SELECT m.first_name, m.last_name, COUNT(bt.id) as total_borrowed 
-- FROM members m 
-- LEFT JOIN borrowing_transactions bt ON m.id = bt.member_id 
-- WHERE m.membership_status = 'ACTIVE' 
-- GROUP BY m.id, m.first_name, m.last_name 
-- ORDER BY total_borrowed DESC;

-- Query 5: Find books in a specific category
-- SELECT b.title, b.isbn, c.name as category 
-- FROM books b 
-- JOIN book_categories bc ON b.id = bc.book_id 
-- JOIN categories c ON bc.category_id = c.id 
-- WHERE c.name = 'Fantasy';

-- =====================================================
-- END OF INITIALIZATION SCRIPT
-- =====================================================
