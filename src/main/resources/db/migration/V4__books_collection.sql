-- Expand books into full collection module with genres and reading status

ALTER TABLE books
    ADD COLUMN subtitle VARCHAR(255),
    ADD COLUMN description TEXT,
    ADD COLUMN isbn VARCHAR(20),
    ADD COLUMN publisher VARCHAR(255),
    ADD COLUMN publication_date DATE,
    ADD COLUMN page_count INTEGER,
    ADD COLUMN cover_image VARCHAR(2048),
    ADD COLUMN reading_status VARCHAR(30) NOT NULL DEFAULT 'WANT_TO_READ';

ALTER TABLE books
    ADD CONSTRAINT books_page_count_check CHECK (page_count IS NULL OR page_count > 0),
    ADD CONSTRAINT books_reading_status_check CHECK (
        reading_status IN ('WANT_TO_READ', 'READING', 'COMPLETED', 'PAUSED', 'ABANDONED')
    );

CREATE TABLE book_genres (
    book_id UUID NOT NULL REFERENCES books(id) ON DELETE CASCADE,
    genre   VARCHAR(50) NOT NULL,
    PRIMARY KEY (book_id, genre),
    CONSTRAINT book_genres_genre_check CHECK (
        genre IN (
            'FANTASY', 'SCIENCE_FICTION', 'MYSTERY', 'ROMANCE', 'HISTORY',
            'BIOGRAPHY', 'PROGRAMMING', 'MANGA', 'COMIC'
        )
    )
);

CREATE INDEX idx_book_genres_genre ON book_genres(genre);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_books_reading_status ON books(reading_status);
CREATE INDEX idx_books_title ON books(title);
