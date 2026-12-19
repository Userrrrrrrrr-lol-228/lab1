INSERT INTO users (name) VALUES ('Учебная лаборатория'), ('Отдел контроля');

INSERT INTO samples (material, customer_id, status, received_date)
VALUES ('Metal', 1, 'RECEIVED', CURRENT_DATE), ('Water', 2, 'RECEIVED', CURRENT_DATE);

INSERT INTO analysis_methods (name, allowed_material, min_value, max_value, max_spread)
VALUES ('Твёрдость', 'Metal', 40, 60, 5), ('Кислотность', 'Water', 6.5, 8.5, 0.5);

INSERT INTO analyses (sample_id, method_id, status)
VALUES (1, 1, 'DRAFT'), (2, 2, 'DRAFT');

INSERT INTO measurements (analysis_id, value, confirmed, measured_at)
VALUES (1, 50, FALSE, CURRENT_TIMESTAMP), (1, 52, FALSE, CURRENT_TIMESTAMP),
       (2, 7, FALSE, CURRENT_TIMESTAMP), (2, 7.2, FALSE, CURRENT_TIMESTAMP);
