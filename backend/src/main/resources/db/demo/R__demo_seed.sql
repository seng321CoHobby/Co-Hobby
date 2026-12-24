-- Demo seed data for the public demo (demo profile only, issue #72).
-- Repeatable and idempotent: fixed IDs with ON CONFLICT DO NOTHING, so it never duplicates rows
-- and never touches data that users create in the demo.

-- Demo users (the "sub" of their tokens). Each one has an account, so the demo can be shown with
-- the real login (#113). The password of all four is "demo-password" (see README "Run with Docker").
--   Ada   ada@demo.cohobby    11111111-1111-4111-8111-111111111111  Music / Guitarist
--   Bora  bora@demo.cohobby   22222222-2222-4222-8222-222222222222  Music / Drummer
--   Cem   cem@demo.cohobby    33333333-3333-4333-8333-333333333333  Short Film / Director
--   Deniz deniz@demo.cohobby  44444444-4444-4444-8444-444444444444  Short Film / Editor
-- Because they have accounts, the demo sign-in (POST /dev/token) refuses their IDs.

-- BCrypt hash of "demo-password" (cost 10).
INSERT INTO users (id, email, password_hash)
VALUES ('11111111-1111-4111-8111-111111111111', 'ada@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('22222222-2222-4222-8222-222222222222', 'bora@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('33333333-3333-4333-8333-333333333333', 'cem@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS'),
       ('44444444-4444-4444-8444-444444444444', 'deniz@demo.cohobby', '$2a$10$vn7oQ5IxqORuGc07/eQ7uuOwpIvn3mvMpZ.2bkWIbyt6zex02j0ZS')
ON CONFLICT DO NOTHING;

INSERT INTO profile (id, user_id, display_name, bio, category_id, skill_role_id)
SELECT p.id::uuid, p.user_id::uuid, p.display_name, p.bio, r.category_id, r.id
FROM (VALUES
          ('a1000000-0000-4000-8000-000000000001', '11111111-1111-4111-8111-111111111111', 'Ada', 'Weekend guitarist looking for a garage band.', 'Music', 'Guitarist'),
          ('a1000000-0000-4000-8000-000000000002', '22222222-2222-4222-8222-222222222222', 'Bora', 'Drummer, mostly rock and funk.', 'Music', 'Drummer'),
          ('a1000000-0000-4000-8000-000000000003', '33333333-3333-4333-8333-333333333333', 'Cem', 'Shoots short films on a phone and a tripod.', 'Short Film', 'Director'),
          ('a1000000-0000-4000-8000-000000000004', '44444444-4444-4444-8444-444444444444', 'Deniz', 'Edits anything with a timeline.', 'Short Film', 'Editor')
     ) AS p (id, user_id, display_name, bio, category, role)
         JOIN tag_category c ON c.name = p.category
         JOIN skill_role r ON r.category_id = c.id AND r.name = p.role
ON CONFLICT DO NOTHING;

INSERT INTO hobby_group (id, name, description, category_id)
SELECT g.id::uuid, g.name, g.description, c.id
FROM (VALUES
          ('b1000000-0000-4000-8000-000000000001', 'Garage Riffs', 'Covers and a few originals, rehearsing on Saturdays.', 'Music'),
          ('b1000000-0000-4000-8000-000000000002', 'Campus Shorts', 'A 5-minute short film for the spring festival.', 'Short Film'),
          ('b1000000-0000-4000-8000-000000000003', 'Lo-fi Sessions', 'Recording one lo-fi track a month.', 'Music')
     ) AS g (id, name, description, category)
         JOIN tag_category c ON c.name = g.category
ON CONFLICT DO NOTHING;

-- Members: each group's creator is its OWNER; Campus Shorts already has an Editor.
INSERT INTO group_member (id, group_id, category_id, user_id, member_role, skill_role_id)
SELECT m.id::uuid, g.id, g.category_id, m.user_id::uuid, m.member_role, r.id
FROM (VALUES
          ('c1000000-0000-4000-8000-000000000001', 'b1000000-0000-4000-8000-000000000001', '11111111-1111-4111-8111-111111111111', 'OWNER', 'Guitarist'),
          ('c1000000-0000-4000-8000-000000000002', 'b1000000-0000-4000-8000-000000000002', '33333333-3333-4333-8333-333333333333', 'OWNER', 'Director'),
          ('c1000000-0000-4000-8000-000000000003', 'b1000000-0000-4000-8000-000000000002', '44444444-4444-4444-8444-444444444444', 'MEMBER', 'Editor'),
          ('c1000000-0000-4000-8000-000000000004', 'b1000000-0000-4000-8000-000000000003', '22222222-2222-4222-8222-222222222222', 'OWNER', 'Drummer')
     ) AS m (id, group_id, user_id, member_role, role)
         JOIN hobby_group g ON g.id = m.group_id::uuid
         JOIN skill_role r ON r.category_id = g.category_id AND r.name = m.role
ON CONFLICT DO NOTHING;

-- Needed roles: open slots show up in group search; the Editor slot is filled by Deniz.
INSERT INTO group_role_slot (id, group_id, category_id, skill_role_id, member_id)
SELECT s.id::uuid, g.id, g.category_id, r.id, s.member_id::uuid
FROM (VALUES
          ('d1000000-0000-4000-8000-000000000001', 'b1000000-0000-4000-8000-000000000001', 'Drummer', NULL),
          ('d1000000-0000-4000-8000-000000000002', 'b1000000-0000-4000-8000-000000000001', 'Vocalist', NULL),
          ('d1000000-0000-4000-8000-000000000003', 'b1000000-0000-4000-8000-000000000002', 'Actor', NULL),
          ('d1000000-0000-4000-8000-000000000004', 'b1000000-0000-4000-8000-000000000002', 'Editor', 'c1000000-0000-4000-8000-000000000003'),
          ('d1000000-0000-4000-8000-000000000005', 'b1000000-0000-4000-8000-000000000003', 'Bassist', NULL)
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
