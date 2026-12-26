-- Demo seed data for the public demo (demo profile only, issue #72).
-- Repeatable and idempotent: fixed IDs with ON CONFLICT DO NOTHING, so it never duplicates rows
-- and never touches data that users create in the demo.

-- Demo users (the "sub" of their tokens). Each one has an account, so the demo can be shown with
-- the real login (#113). The password of all of them is "demo-password" (see README "Run with Docker").
--   Ada    ada@demo.cohobby     11111111-1111-4111-8111-111111111111  Music / Guitarist
--   Bora   bora@demo.cohobby    22222222-2222-4222-8222-222222222222  Music / Drummer
--   Cem    cem@demo.cohobby     33333333-3333-4333-8333-333333333333  Short Film / Director
--   Deniz  deniz@demo.cohobby   44444444-4444-4444-8444-444444444444  Short Film / Editor
--   Elif   elif@demo.cohobby    55555555-5555-4555-8555-555555555555  Game Development / Programmer
--   Furkan furkan@demo.cohobby  66666666-6666-4666-8666-666666666666  Game Development / 2D/3D Artist
--   Gizem  gizem@demo.cohobby   77777777-7777-4777-8777-777777777777  Dance / Choreographer
--   Hakan  hakan@demo.cohobby   88888888-8888-4888-8888-888888888888  Dance / Dancer
--   Ipek   ipek@demo.cohobby    99999999-9999-4999-8999-999999999999  Theatre / Stage Director
--   Kaan   kaan@demo.cohobby    aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa  Theatre / Stage Actor
--   Lale   lale@demo.cohobby    bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb  Sports / Midfielder
--   Mert   mert@demo.cohobby    cccccccc-cccc-4ccc-8ccc-cccccccccccc  Sports / Goalkeeper
--   Nehir  nehir@demo.cohobby   dddddddd-dddd-4ddd-8ddd-dddddddddddd  Hiking / Hike Leader
--   Onur   onur@demo.cohobby    eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee  Hiking / Hiker
-- Because they have accounts, the demo sign-in (POST /dev/token) refuses their IDs.

-- BCrypt hash of "demo-password" (cost 10).
INSERT INTO users (id, email, password_hash)
VALUES ('11111111-1111-4111-8111-111111111111', 'ada@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('22222222-2222-4222-8222-222222222222', 'bora@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('33333333-3333-4333-8333-333333333333', 'cem@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('44444444-4444-4444-8444-444444444444', 'deniz@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('55555555-5555-4555-8555-555555555555', 'elif@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('66666666-6666-4666-8666-666666666666', 'furkan@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('77777777-7777-4777-8777-777777777777', 'gizem@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('88888888-8888-4888-8888-888888888888', 'hakan@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('99999999-9999-4999-8999-999999999999', 'ipek@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', 'kaan@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', 'lale@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('cccccccc-cccc-4ccc-8ccc-cccccccccccc', 'mert@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('dddddddd-dddd-4ddd-8ddd-dddddddddddd', 'nehir@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee', 'onur@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS')
ON CONFLICT DO NOTHING;

INSERT INTO profile (id, user_id, display_name, bio, category_id, skill_role_id)
SELECT p.id::uuid, p.user_id::uuid, p.display_name, p.bio, r.category_id, r.id
FROM (VALUES
          ('a1000000-0000-4000-8000-000000000001', '11111111-1111-4111-8111-111111111111', 'Ada', 'Weekend guitarist looking for a garage band.', 'Music', 'Guitarist'),
          ('a1000000-0000-4000-8000-000000000002', '22222222-2222-4222-8222-222222222222', 'Bora', 'Drummer, mostly rock and funk.', 'Music', 'Drummer'),
          ('a1000000-0000-4000-8000-000000000003', '33333333-3333-4333-8333-333333333333', 'Cem', 'Shoots short films on a phone and a tripod.', 'Short Film', 'Director'),
          ('a1000000-0000-4000-8000-000000000004', '44444444-4444-4444-8444-444444444444', 'Deniz', 'Edits anything with a timeline.', 'Short Film', 'Editor'),
          ('a1000000-0000-4000-8000-000000000005', '55555555-5555-4555-8555-555555555555', 'Elif', 'Writes gameplay code, new to game jams.', 'Game Development', 'Programmer'),
          ('a1000000-0000-4000-8000-000000000006', '66666666-6666-4666-8666-666666666666', 'Furkan', 'Pixel art and low-poly models.', 'Game Development', '2D/3D Artist'),
          ('a1000000-0000-4000-8000-000000000007', '77777777-7777-4777-8777-777777777777', 'Gizem', 'Choreographs modern dance for small stages.', 'Dance', 'Choreographer'),
          ('a1000000-0000-4000-8000-000000000008', '88888888-8888-4888-8888-888888888888', 'Hakan', 'Hip hop dancer, trains twice a week.', 'Dance', 'Dancer'),
          ('a1000000-0000-4000-8000-000000000009', '99999999-9999-4999-8999-999999999999', 'Ipek', 'Directs one-act plays.', 'Theatre', 'Stage Director'),
          ('a1000000-0000-4000-8000-000000000010', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', 'Kaan', 'Stage actor, comedy more than drama.', 'Theatre', 'Stage Actor'),
          ('a1000000-0000-4000-8000-000000000011', 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', 'Lale', 'Plays football every Sunday morning.', 'Sports', 'Midfielder'),
          ('a1000000-0000-4000-8000-000000000012', 'cccccccc-cccc-4ccc-8ccc-cccccccccccc', 'Mert', 'Goalkeeper, happy to play five-a-side too.', 'Sports', 'Goalkeeper'),
          ('a1000000-0000-4000-8000-000000000013', 'dddddddd-dddd-4ddd-8ddd-dddddddddddd', 'Nehir', 'Plans day hikes around Ankara.', 'Hiking', 'Hike Leader'),
          ('a1000000-0000-4000-8000-000000000014', 'eeeeeeee-eeee-4eee-8eee-eeeeeeeeeeee', 'Onur', 'Looking for weekend walks with a group.', 'Hiking', 'Hiker')
     ) AS p (id, user_id, display_name, bio, category, role)
         JOIN tag_category c ON c.name = p.category
         JOIN skill_role r ON r.category_id = c.id AND r.name = p.role
ON CONFLICT DO NOTHING;

INSERT INTO hobby_group (id, name, description, category_id)
SELECT g.id::uuid, g.name, g.description, c.id
FROM (VALUES
          ('b1000000-0000-4000-8000-000000000001', 'Garage Riffs', 'Covers and a few originals, rehearsing on Saturdays.', 'Music'),
          ('b1000000-0000-4000-8000-000000000002', 'Campus Shorts', 'A 5-minute short film for the spring festival.', 'Short Film'),
          ('b1000000-0000-4000-8000-000000000003', 'Lo-fi Sessions', 'Recording one lo-fi track a month.', 'Music'),
          ('b1000000-0000-4000-8000-000000000004', 'Pixel Forge', 'A small puzzle game for a weekend game jam.', 'Game Development'),
          ('b1000000-0000-4000-8000-000000000005', 'Studio Steps', 'One dance routine for the spring show.', 'Dance'),
          ('b1000000-0000-4000-8000-000000000006', 'Black Box Players', 'A one-act play on the campus stage.', 'Theatre'),
          ('b1000000-0000-4000-8000-000000000007', 'Sunday Eleven', 'Friendly football matches on Sunday mornings.', 'Sports'),
          ('b1000000-0000-4000-8000-000000000008', 'Trail Mates', 'One day hike every month, easy to medium routes.', 'Hiking')
     ) AS g (id, name, description, category)
         JOIN tag_category c ON c.name = g.category
ON CONFLICT DO NOTHING;

-- Members: each group's creator is its OWNER. Some groups already have a second member. Onur is in
-- no group, so the Hiker slot of Trail Mates can be filled in a demo.
INSERT INTO group_member (id, group_id, category_id, user_id, member_role, skill_role_id)
SELECT m.id::uuid, g.id, g.category_id, m.user_id::uuid, m.member_role, r.id
FROM (VALUES
          ('c1000000-0000-4000-8000-000000000001', 'b1000000-0000-4000-8000-000000000001', '11111111-1111-4111-8111-111111111111', 'OWNER', 'Guitarist'),
          ('c1000000-0000-4000-8000-000000000002', 'b1000000-0000-4000-8000-000000000002', '33333333-3333-4333-8333-333333333333', 'OWNER', 'Director'),
          ('c1000000-0000-4000-8000-000000000003', 'b1000000-0000-4000-8000-000000000002', '44444444-4444-4444-8444-444444444444', 'MEMBER', 'Editor'),
          ('c1000000-0000-4000-8000-000000000004', 'b1000000-0000-4000-8000-000000000003', '22222222-2222-4222-8222-222222222222', 'OWNER', 'Drummer'),
          ('c1000000-0000-4000-8000-000000000005', 'b1000000-0000-4000-8000-000000000004', '55555555-5555-4555-8555-555555555555', 'OWNER', 'Programmer'),
          ('c1000000-0000-4000-8000-000000000006', 'b1000000-0000-4000-8000-000000000004', '66666666-6666-4666-8666-666666666666', 'MEMBER', '2D/3D Artist'),
          ('c1000000-0000-4000-8000-000000000007', 'b1000000-0000-4000-8000-000000000005', '77777777-7777-4777-8777-777777777777', 'OWNER', 'Choreographer'),
          ('c1000000-0000-4000-8000-000000000008', 'b1000000-0000-4000-8000-000000000005', '88888888-8888-4888-8888-888888888888', 'MEMBER', 'Dancer'),
          ('c1000000-0000-4000-8000-000000000009', 'b1000000-0000-4000-8000-000000000006', '99999999-9999-4999-8999-999999999999', 'OWNER', 'Stage Director'),
          ('c1000000-0000-4000-8000-000000000010', 'b1000000-0000-4000-8000-000000000006', 'aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa', 'MEMBER', 'Stage Actor'),
          ('c1000000-0000-4000-8000-000000000011', 'b1000000-0000-4000-8000-000000000007', 'bbbbbbbb-bbbb-4bbb-8bbb-bbbbbbbbbbbb', 'OWNER', 'Midfielder'),
          ('c1000000-0000-4000-8000-000000000012', 'b1000000-0000-4000-8000-000000000007', 'cccccccc-cccc-4ccc-8ccc-cccccccccccc', 'MEMBER', 'Goalkeeper'),
          ('c1000000-0000-4000-8000-000000000013', 'b1000000-0000-4000-8000-000000000008', 'dddddddd-dddd-4ddd-8ddd-dddddddddddd', 'OWNER', 'Hike Leader')
     ) AS m (id, group_id, user_id, member_role, role)
         JOIN hobby_group g ON g.id = m.group_id::uuid
         JOIN skill_role r ON r.category_id = g.category_id AND r.name = m.role
ON CONFLICT DO NOTHING;

-- Needed roles: open slots show up in group search; a slot with a member_id is already filled.
INSERT INTO group_role_slot (id, group_id, category_id, skill_role_id, member_id)
SELECT s.id::uuid, g.id, g.category_id, r.id, s.member_id::uuid
FROM (VALUES
          ('d1000000-0000-4000-8000-000000000001', 'b1000000-0000-4000-8000-000000000001', 'Drummer', NULL),
          ('d1000000-0000-4000-8000-000000000002', 'b1000000-0000-4000-8000-000000000001', 'Vocalist', NULL),
          ('d1000000-0000-4000-8000-000000000003', 'b1000000-0000-4000-8000-000000000002', 'Actor', NULL),
          ('d1000000-0000-4000-8000-000000000004', 'b1000000-0000-4000-8000-000000000002', 'Editor', 'c1000000-0000-4000-8000-000000000003'),
          ('d1000000-0000-4000-8000-000000000005', 'b1000000-0000-4000-8000-000000000003', 'Bassist', NULL),
          ('d1000000-0000-4000-8000-000000000006', 'b1000000-0000-4000-8000-000000000004', '2D/3D Artist', 'c1000000-0000-4000-8000-000000000006'),
          ('d1000000-0000-4000-8000-000000000007', 'b1000000-0000-4000-8000-000000000004', 'Game Designer', NULL),
          ('d1000000-0000-4000-8000-000000000008', 'b1000000-0000-4000-8000-000000000004', 'Sound Designer', NULL),
          ('d1000000-0000-4000-8000-000000000009', 'b1000000-0000-4000-8000-000000000005', 'Dancer', 'c1000000-0000-4000-8000-000000000008'),
          ('d1000000-0000-4000-8000-000000000010', 'b1000000-0000-4000-8000-000000000005', 'Dance Instructor', NULL),
          ('d1000000-0000-4000-8000-000000000011', 'b1000000-0000-4000-8000-000000000006', 'Stage Actor', 'c1000000-0000-4000-8000-000000000010'),
          ('d1000000-0000-4000-8000-000000000012', 'b1000000-0000-4000-8000-000000000006', 'Playwright', NULL),
          ('d1000000-0000-4000-8000-000000000013', 'b1000000-0000-4000-8000-000000000006', 'Set Designer', NULL),
          ('d1000000-0000-4000-8000-000000000014', 'b1000000-0000-4000-8000-000000000007', 'Goalkeeper', 'c1000000-0000-4000-8000-000000000012'),
          ('d1000000-0000-4000-8000-000000000015', 'b1000000-0000-4000-8000-000000000007', 'Defender', NULL),
          ('d1000000-0000-4000-8000-000000000016', 'b1000000-0000-4000-8000-000000000007', 'Forward', NULL),
          ('d1000000-0000-4000-8000-000000000017', 'b1000000-0000-4000-8000-000000000008', 'Hiker', NULL)
     ) AS s (id, group_id, role, member_id)
         JOIN hobby_group g ON g.id = s.group_id::uuid
         JOIN skill_role r ON r.category_id = g.category_id AND r.name = s.role
ON CONFLICT DO NOTHING;

-- Projects: one completed and shared (shows in the feed), one still in progress.
INSERT INTO project (id, group_id, title, description, progress_stage, is_shared, shared_at)
VALUES ('e1000000-0000-4000-8000-000000000001', 'b1000000-0000-4000-8000-000000000002',
        'Last Bus Home', 'A 4-minute short about missing the last bus, shot in one night.',
        'COMPLETED', TRUE, now()),
       ('e1000000-0000-4000-8000-000000000002', 'b1000000-0000-4000-8000-000000000001',
        'First Cover Set', 'Three covers for the open-mic night.',
        'WEEK_1', FALSE, NULL)
ON CONFLICT DO NOTHING;
