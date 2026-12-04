INSERT INTO books (title, author, publication_year)
SELECT 'El principito', 'Antoine de Saint-Exupery', 1943
WHERE NOT EXISTS (
    SELECT 1 FROM books WHERE title = 'El principito'
);