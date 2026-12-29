DROP TABLE IF EXISTS movies;

CREATE TABLE movies (
                        id INTEGER PRIMARY KEY,
                        title TEXT NOT NULL,
                        genre TEXT NOT NULL,
                        release_year INTEGER NOT NULL,
                        rating REAL NOT NULL
);

INSERT INTO movies (id, title, genre, release_year, rating) VALUES
                                                                (1, 'Inception', 'Sci-Fi', 2010, 8.8),
                                                                (2, 'Interstellar', 'Sci-Fi', 2014, 8.7),
                                                                (3, 'The Dark Knight', 'Action', 2008, 9.0),
                                                                (4, 'Parasite', 'Thriller', 2019, 8.5),
                                                                (5, 'Spirited Away', 'Animation', 2001, 8.6),
                                                                (6, 'Blade Runner 2049', 'Sci-Fi', 2017, 8.0),
                                                                (7, 'Mad Max: Fury Road', 'Action', 2015, 8.1),
                                                                (8, 'Your Name', 'Animation', 2016, 8.4);
