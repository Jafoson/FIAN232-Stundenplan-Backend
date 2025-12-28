-- Variablen definieren
DO $$
DECLARE
    start_date DATE := '2024-08-01';  -- Startdatum (August 2024)
    end_date DATE := '2025-07-31';    -- Enddatum (Juli 2025)
    curr_date DATE;
    course_id INTEGER;
    room_id INTEGER;
    schueler_id INTEGER;
    lehrer_id INTEGER;
    schueler_start INTEGER := 3;
    schueler_end INTEGER := 22;
    lehrer_start INTEGER := 23;
    lehrer_end INTEGER := 29;
    raum_count INTEGER := 60;
    kurs_count INTEGER := 16;
    kurse_pro_schueler INTEGER := 4; -- Jeder Schüler ist in 4 Kursen
    lehrer_idx INTEGER;
    -- Ferienzeiten
    summer_holidays_start DATE := '2024-07-22';
    summer_holidays_end DATE := '2024-08-31';
    autumn_holidays_start DATE := '2024-10-14';
    autumn_holidays_end DATE := '2024-10-25';
    christmas_holidays_start DATE := '2024-12-23';
    christmas_holidays_end DATE := '2025-01-03';
    easter_holidays_start DATE := '2025-03-24';
    easter_holidays_end DATE := '2025-04-04';
    summer_holidays_start_2025 DATE := '2025-07-14';
    summer_holidays_end_2025 DATE := '2025-08-31';
    i INTEGER;
    j INTEGER;
    stunden_am_tag INTEGER;
    stunden_slot INTEGER;
BEGIN
    -- Nur Verknüpfungen und Lessons, keine Kurse oder Räume anlegen/löschen
    DELETE FROM course_teachers;
    DELETE FROM course_students;
    DELETE FROM lessons;
    ALTER SEQUENCE lessons_id_seq RESTART WITH 1;

    -- Jeder Schüler wird mehreren Kursen zugewiesen (gleichmäßig verteilt)
    FOR schueler_id IN schueler_start..schueler_end LOOP
        FOR i IN 0..(kurse_pro_schueler-1) LOOP
            course_id := ((schueler_id - schueler_start + i) % kurs_count) + 1;
            INSERT INTO course_students (course_id, student_id) VALUES (course_id, schueler_id);
        END LOOP;
    END LOOP;

    -- Lehrer zu Kursen zuweisen (rotierend, jeder Kurs bekommt einen Lehrer)
    lehrer_idx := lehrer_start;
    FOR course_id IN 1..kurs_count LOOP
        INSERT INTO course_teachers (course_id, teacher_id) VALUES (course_id, lehrer_idx);
        lehrer_idx := lehrer_idx + 1;
        IF lehrer_idx > lehrer_end THEN
            lehrer_idx := lehrer_start;
        END IF;
    END LOOP;

    -- Unterrichtsstunden für das gesamte Schuljahr erstellen
    curr_date := start_date;
    WHILE curr_date <= end_date LOOP
        -- Prüfen ob aktuelles Datum in den Ferien liegt
        IF NOT (
            (curr_date BETWEEN summer_holidays_start AND summer_holidays_end) OR
            (curr_date BETWEEN autumn_holidays_start AND autumn_holidays_end) OR
            (curr_date BETWEEN christmas_holidays_start AND christmas_holidays_end) OR
            (curr_date BETWEEN easter_holidays_start AND easter_holidays_end) OR
            (curr_date BETWEEN summer_holidays_start_2025 AND summer_holidays_end_2025)
        ) THEN
            -- Nur Montag bis Freitag
            IF EXTRACT(DOW FROM curr_date) BETWEEN 1 AND 5 THEN
                FOR course_id IN 1..kurs_count LOOP
                    -- Für jeden Kurs pro Tag: 0, 1 oder 2 Stunden (zufällig)
                    stunden_am_tag := FLOOR(random() * 3); -- 0, 1 oder 2
                    -- Slots 1-5: 1=07:30, 2=09:20, 3=11:10, 4=13:00, 5=14:50
                    -- Zufällige Auswahl der Slots ohne Wiederholung
                    DECLARE
                        slots integer[] := ARRAY[1,2,3,4,5];
                        slot_idx integer;
                        slot integer;
                    BEGIN
                        FOR j IN 1..stunden_am_tag LOOP
                            slot_idx := FLOOR(random() * (6-j))::integer + 1;
                            slot := slots[slot_idx];
                            -- Slot aus Array entfernen
                            slots := array_remove(slots, slot);
                            -- Zeitfenster bestimmen
                            IF slot = 1 THEN
                                INSERT INTO lessons (name, startzeit, endzeit, is_cancelled, course_id, room_id)
                                VALUES (
                                    'Unterricht ' || course_id || ' - 1. Stunde',
                                    curr_date + INTERVAL '7 hours 30 minutes',
                                    curr_date + INTERVAL '9 hours',
                                    false,
                                    course_id,
                                    ((course_id + EXTRACT(DOY FROM curr_date) + slot) % raum_count) + 1
                                );
                            ELSIF slot = 2 THEN
                                INSERT INTO lessons (name, startzeit, endzeit, is_cancelled, course_id, room_id)
                                VALUES (
                                    'Unterricht ' || course_id || ' - 2. Stunde',
                                    curr_date + INTERVAL '9 hours 20 minutes',
                                    curr_date + INTERVAL '10 hours 50 minutes',
                                    false,
                                    course_id,
                                    ((course_id + EXTRACT(DOY FROM curr_date) + slot) % raum_count) + 1
                                );
                            ELSIF slot = 3 THEN
                                INSERT INTO lessons (name, startzeit, endzeit, is_cancelled, course_id, room_id)
                                VALUES (
                                    'Unterricht ' || course_id || ' - 3. Stunde',
                                    curr_date + INTERVAL '11 hours 10 minutes',
                                    curr_date + INTERVAL '12 hours 40 minutes',
                                    false,
                                    course_id,
                                    ((course_id + EXTRACT(DOY FROM curr_date) + slot) % raum_count) + 1
                                );
                            ELSIF slot = 4 THEN
                                INSERT INTO lessons (name, startzeit, endzeit, is_cancelled, course_id, room_id)
                                VALUES (
                                    'Unterricht ' || course_id || ' - 4. Stunde',
                                    curr_date + INTERVAL '13 hours',
                                    curr_date + INTERVAL '14 hours 30 minutes',
                                    false,
                                    course_id,
                                    ((course_id + EXTRACT(DOY FROM curr_date) + slot) % raum_count) + 1
                                );
                            ELSIF slot = 5 THEN
                                INSERT INTO lessons (name, startzeit, endzeit, is_cancelled, course_id, room_id)
                                VALUES (
                                    'Unterricht ' || course_id || ' - 5. Stunde',
                                    curr_date + INTERVAL '14 hours 50 minutes',
                                    curr_date + INTERVAL '16 hours 20 minutes',
                                    false,
                                    course_id,
                                    ((course_id + EXTRACT(DOY FROM curr_date) + slot) % raum_count) + 1
                                );
                            END IF;
                        END LOOP;
                    END;
                END LOOP;
            END IF;
        END IF;
        curr_date := curr_date + INTERVAL '1 day';
    END LOOP;
END $$; 