-- Predefined hobby categories and skill roles returned by getTags (FR-1.1).
-- To add more, write a new migration instead of editing this one.
INSERT INTO tag_category (name) VALUES ('Music'), ('Short Film');

-- Ordered insert, so roles keep this order in getTags.
INSERT INTO skill_role (category_id, name)
SELECT c.id, r.name
FROM (VALUES
          (1, 'Music', 'Guitarist'),
          (2, 'Music', 'Drummer'),
          (3, 'Music', 'Vocalist'),
          (4, 'Music', 'Bassist'),
          (5, 'Short Film', 'Director'),
          (6, 'Short Film', 'Editor'),
          (7, 'Short Film', 'Actor')
     ) AS r (position, category, name)
         JOIN tag_category c ON c.name = r.category
ORDER BY r.position;
