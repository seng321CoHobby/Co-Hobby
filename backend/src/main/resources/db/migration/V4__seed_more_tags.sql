-- More predefined hobby categories and skill roles returned by getTags (FR-1.1).
-- They are listed after the ones from V2.
INSERT INTO tag_category (name)
VALUES ('Game Development'), ('Dance'), ('Theatre'), ('Sports'), ('Hiking');

-- Ordered insert, so roles keep this order in getTags.
-- The Sports roles are football positions.
INSERT INTO skill_role (category_id, name)
SELECT c.id, r.name
FROM (VALUES
          (1, 'Game Development', 'Programmer'),
          (2, 'Game Development', 'Game Designer'),
          (3, 'Game Development', '2D/3D Artist'),
          (4, 'Game Development', 'Sound Designer'),
          (5, 'Dance', 'Dancer'),
          (6, 'Dance', 'Choreographer'),
          (7, 'Dance', 'Dance Instructor'),
          (8, 'Theatre', 'Stage Actor'),
          (9, 'Theatre', 'Stage Director'),
          (10, 'Theatre', 'Playwright'),
          (11, 'Theatre', 'Set Designer'),
          (12, 'Sports', 'Goalkeeper'),
          (13, 'Sports', 'Defender'),
          (14, 'Sports', 'Midfielder'),
          (15, 'Sports', 'Forward'),
          (16, 'Hiking', 'Hike Leader'),
          (17, 'Hiking', 'Hiker')
     ) AS r (position, category, name)
         JOIN tag_category c ON c.name = r.category
ORDER BY r.position;
