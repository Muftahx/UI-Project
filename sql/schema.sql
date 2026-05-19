-- Halı Saha Organizatör — şema ve örnek veri
-- Çalıştırma: mysql -u root -p < schema.sql   (veya MySQL Workbench'te aç ve çalıştır)

DROP DATABASE IF EXISTS halisaha_db;
CREATE DATABASE halisaha_db CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci;
USE halisaha_db;

CREATE TABLE players (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  full_name     VARCHAR(100) NOT NULL,
  phone         VARCHAR(20),
  position      ENUM('Kaleci','Defans','Orta Saha','Forvet') NOT NULL,
  skill_rating  INT NOT NULL DEFAULT 5,
  notes         TEXT,
  CONSTRAINT chk_skill CHECK (skill_rating BETWEEN 1 AND 10)
) ENGINE=InnoDB;

CREATE TABLE teams (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100) NOT NULL UNIQUE,
  color       VARCHAR(30),
  created_at  DATE NOT NULL DEFAULT (CURRENT_DATE)
) ENGINE=InnoDB;

CREATE TABLE team_players (
  team_id   INT NOT NULL,
  player_id INT NOT NULL,
  PRIMARY KEY (team_id, player_id),
  FOREIGN KEY (team_id)   REFERENCES teams(id)   ON DELETE CASCADE,
  FOREIGN KEY (player_id) REFERENCES players(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE matches (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  match_date    DATETIME NOT NULL,
  location      VARCHAR(150),
  home_team_id  INT NOT NULL,
  away_team_id  INT NOT NULL,
  home_score    INT NOT NULL DEFAULT 0,
  away_score    INT NOT NULL DEFAULT 0,
  status        ENUM('PLANLANDI','OYNANDI','IPTAL') NOT NULL DEFAULT 'PLANLANDI',
  notes         TEXT,
  FOREIGN KEY (home_team_id) REFERENCES teams(id),
  FOREIGN KEY (away_team_id) REFERENCES teams(id)
) ENGINE=InnoDB;

-- Örnek veri
INSERT INTO players (full_name, phone, position, skill_rating, notes) VALUES
 ('Ahmet Yılmaz',  '0532 111 22 33', 'Kaleci',    7, 'Sol ayağı güçlü.'),
 ('Mehmet Demir',  '0533 222 33 44', 'Defans',    6, NULL),
 ('Burak Şahin',   '0535 333 44 55', 'Orta Saha', 8, 'Takım kaptanı.'),
 ('Emre Kaya',     '0537 444 55 66', 'Forvet',    9, 'Gol kralı.'),
 ('Can Öztürk',    '0539 555 66 77', 'Defans',    5, NULL),
 ('Onur Aksoy',    '0541 666 77 88', 'Orta Saha', 6, NULL),
 ('Selim Doğan',   '0543 777 88 99', 'Forvet',    7, 'Hızlı.'),
 ('Kerem Çelik',   '0545 888 99 00', 'Kaleci',    6, 'Yedek kaleci.');

INSERT INTO teams (name, color) VALUES
 ('Şimşekler', 'Sarı-Kırmızı'),
 ('Yıldırımlar', 'Mavi-Beyaz');

INSERT INTO team_players (team_id, player_id) VALUES
 (1,1),(1,2),(1,3),(1,4),
 (2,5),(2,6),(2,7),(2,8);

INSERT INTO matches (match_date, location, home_team_id, away_team_id, home_score, away_score, status, notes) VALUES
 ('2026-05-25 20:00:00', 'Yıldız Halı Saha — Saha 1', 1, 2, 0, 0, 'PLANLANDI', 'Hafta sonu maçı.'),
 ('2026-05-10 21:00:00', 'Yıldız Halı Saha — Saha 2', 2, 1, 4, 3, 'OYNANDI',   'Çekişmeli geçti.');
