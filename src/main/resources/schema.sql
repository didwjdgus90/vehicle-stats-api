-- Minimal sample. Automatic initialization is restricted to embedded databases.
CREATE TABLE region (
  region_id INT PRIMARY KEY, region_name VARCHAR(50) NOT NULL UNIQUE
);
CREATE TABLE vehicle_type (
  type_id INT PRIMARY KEY, type_name VARCHAR(20) NOT NULL UNIQUE
);
CREATE TABLE usage_type (
  usage_id INT PRIMARY KEY, usage_name VARCHAR(20) NOT NULL UNIQUE
);
CREATE TABLE vehicle_stat (
  stat_id INT PRIMARY KEY,
  stat_year_month CHAR(6) NOT NULL,
  region_id INT NOT NULL REFERENCES region(region_id),
  type_id INT NOT NULL REFERENCES vehicle_type(type_id),
  usage_id INT NOT NULL REFERENCES usage_type(usage_id),
  vehicle_count INT NOT NULL
);

INSERT INTO region VALUES (1,'서울'), (2,'예시지역');
INSERT INTO vehicle_type VALUES (1,'승용'), (2,'예시차종');
INSERT INTO usage_type VALUES (1,'관용'), (2,'자가용'), (3,'영업용');
-- Seoul passenger vehicle example from car_db.sql, lines 52–55.
INSERT INTO vehicle_stat VALUES
(1,'202602',1,1,1,4834),
(2,'202602',1,1,2,2658313),
(3,'202602',1,1,3,107041);
-- Synthetic rows to detect missing filters and verify aggregation.
INSERT INTO vehicle_stat VALUES
(4,'202601',1,1,1,11),
(5,'202602',2,1,1,7),
(6,'202602',2,1,1,3),
(7,'202602',1,2,2,13);
