-- Données de démonstration : INSERT IGNORE évite les doublons à chaque redémarrage
INSERT IGNORE INTO departement (id, code, nom, description) VALUES
 (1, 'INFO', 'Informatique', 'Génie logiciel, réseaux, data'),
 (2, 'MATH', 'Mathématiques', 'Analyse, algèbre, statistiques'),
 (3, 'LANG', 'Langues et communication', 'Français, anglais, soft skills'),
 (4, 'GC',   'Génie civil', 'Structures, matériaux, BTP');

INSERT IGNORE INTO enseignant (id, matricule, nom, prenom, email, telephone, grade, specialite, keycloak_id, actif, date_creation, departement_id) VALUES
 (1, 'ENS-001', 'Ben Salah', 'Amine', 'amine.bensalah@edumanage.tn', '+216 20 111 222', 'MAITRE_ASSISTANT', 'Architecture logicielle', NULL, b'1', NOW(), 1),
 (2, 'ENS-002', 'Trabelsi', 'Sonia', 'sonia.trabelsi@edumanage.tn', '+216 22 333 444', 'PROFESSEUR', 'Bases de données', NULL, b'1', NOW(), 1),
 (3, 'ENS-003', 'Gharbi', 'Karim', 'karim.gharbi@edumanage.tn', '+216 98 555 666', 'MAITRE_CONFERENCES', 'Probabilités', NULL, b'1', NOW(), 2),
 (4, 'ENS-004', 'Hammami', 'Leila', 'leila.hammami@edumanage.tn', '+216 50 777 888', 'ASSISTANT', 'Anglais technique', NULL, b'0', NOW(), 3);

INSERT IGNORE INTO disponibilite (id, jour, heure_debut, heure_fin, enseignant_id) VALUES
 (1, 'MONDAY',    '08:30:00', '12:00:00', 1),
 (2, 'WEDNESDAY', '13:30:00', '17:00:00', 1),
 (3, 'TUESDAY',   '08:30:00', '12:00:00', 2);

INSERT IGNORE INTO absence (id, date_debut, date_fin, motif, justifiee, date_declaration, enseignant_id) VALUES
 (1, '2026-12-01', '2026-12-02', 'Conférence scientifique', b'1', NOW(), 2);
