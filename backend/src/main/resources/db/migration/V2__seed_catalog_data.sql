-- V2: Seed Plans, Genres, and Sample Catalog Titles with Public HLS Streams

INSERT INTO plans (name, price_cents, max_resolution, max_concurrent_streams) VALUES
('Basic', 699, '720p', 1),
('Standard', 1549, '1080p', 2),
('Premium', 2299, '4K', 4);

INSERT INTO genres (name, slug) VALUES
('Action', 'action'),
('Sci-Fi', 'sci-fi'),
('Drama', 'drama'),
('Animation', 'animation'),
('Thriller', 'thriller'),
('Documentary', 'documentary');

INSERT INTO titles (id, type, title, synopsis, release_year, maturity_rating, duration_minutes, poster_url, backdrop_url, featured) VALUES
(1, 'MOVIE', 'Big Buck Bunny', 'A large and lovable rabbit deals with three tiny bullies in this open-source animated short.', 2008, 'G', 10, 'https://peach.blender.org/wp-content/uploads/title_anouncement.jpg?x11217', 'https://peach.blender.org/wp-content/uploads/bbb-splash.png', TRUE),
(2, 'MOVIE', 'Sintel', 'A lonely young woman searches for a baby dragon she befriended, facing perilous landscapes.', 2010, 'PG-13', 15, 'https://durian.blender.org/wp-content/uploads/2010/06/sintel_poster.jpg', 'https://durian.blender.org/wp-content/uploads/2010/09/sintel_trailer_1080p.jpg', TRUE),
(3, 'MOVIE', 'Tears of Steel', 'In a dystopian Amsterdam, a group of warriors and scientists gather to save the world from robots.', 2012, 'PG-13', 12, 'https://mango.blender.org/wp-content/uploads/2012/09/ToS_poster.jpg', 'https://mango.blender.org/wp-content/uploads/2012/09/01_thom_celia_bridge.jpg', FALSE),
(4, 'MOVIE', 'Elephant Dream', 'Two strange characters explore a capricious and seemingly infinite machine.', 2006, 'PG', 11, 'https://orange.blender.org/wp-content/themes/orange/images/media/gallery/s1_proog_emo_1.jpg', 'https://orange.blender.org/wp-content/themes/orange/images/media/gallery/s4_proog_1.jpg', FALSE),
(5, 'SERIES', 'Cosmos Laundromat', 'On a desolate island, a suicidal sheep meets a quirky salesman who offers him a chance at a new life.', 2015, 'TV-14', NULL, 'https://gooseberry.blender.org/wp-content/uploads/2015/07/cosmos_laundromat_poster.jpg', 'https://gooseberry.blender.org/wp-content/uploads/2015/06/franck_victoria.jpg', TRUE),
(6, 'SERIES', 'Agent 327', 'A Dutch secret agent uncovers a sinister plot inside an unassuming barbershop.', 2017, 'TV-14', NULL, 'https://cloud.blender.org/p/agent-327/58e3a8e4280e1c0e2a8d2c6a', 'https://studio.blender.org/files/cache/3f/2b/3f2b8b9e6c1c4e1a8b9d0c1e2f3a4b5c.jpg', FALSE);

-- Genre mappings
INSERT INTO title_genres (title_id, genre_id) VALUES
(1, 4), (1, 3),
(2, 1), (2, 4), (2, 3),
(3, 1), (3, 2), (3, 5),
(4, 2), (4, 4),
(5, 2), (5, 3), (5, 4),
(6, 1), (6, 4), (6, 5);

-- Seasons for series
INSERT INTO seasons (id, title_id, season_number, name) VALUES
(1, 5, 1, 'Season 1'),
(2, 6, 1, 'Season 1');

-- Episodes (using public HLS test streams so playback works immediately)
INSERT INTO episodes (title_id, season_id, episode_number, name, synopsis, duration_seconds, manifest_url, status) VALUES
(1, NULL, 1, 'Big Buck Bunny', 'Full feature animated short.', 596, 'https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8', 'READY'),
(2, NULL, 1, 'Sintel', 'Full feature animated short.', 888, 'https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8', 'READY'),
(3, NULL, 1, 'Tears of Steel', 'Full feature sci-fi short.', 734, 'https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8', 'READY'),
(4, NULL, 1, 'Elephant Dream', 'Full feature experimental short.', 653, 'https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8', 'READY'),
(5, 1, 1, 'First Cycle', 'Franck meets Victor on the desolate island.', 720, 'https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8', 'READY'),
(5, 1, 2, 'The Laundromat', 'A portal opens to another world.', 680, 'https://bitdash-a.akamaihd.net/content/sintel/hls/playlist.m3u8', 'READY'),
(6, 2, 1, 'Operation Barbershop', 'Agent 327 faces Boris Kloris.', 240, 'https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8', 'READY');
