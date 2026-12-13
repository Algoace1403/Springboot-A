-- Skill catalogue. Developers and projects refer to these rows by skill_id.
-- Safe to run on every startup: a skill is only inserted if its name is missing.
INSERT INTO skills (name, category)
SELECT v.name, v.category
FROM (VALUES
    (1, 'Java', 'Language'),
    (2, 'Spring Boot', 'Framework'),
    (3, 'PostgreSQL', 'Database'),
    (4, 'React', 'Framework'),
    (5, 'Python', 'Language'),
    (6, 'Docker', 'DevOps')
) AS v(position, name, category)
WHERE NOT EXISTS (SELECT 1 FROM skills s WHERE LOWER(s.name) = LOWER(v.name))
ORDER BY v.position;

-- One owner cannot have two projects with the same title (case is ignored)
CREATE UNIQUE INDEX IF NOT EXISTS ux_projects_owner_title
    ON projects (owner_id, LOWER(project_title));
