-- Script do banco da Clínica Médica (NP2) - MySQL 8+
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS clinica_np2
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE clinica_np2;

CREATE TABLE IF NOT EXISTS pacientes (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nome VARCHAR(120) NOT NULL,
  data_nascimento DATE NOT NULL,
  telefone VARCHAR(25) NOT NULL
);

CREATE TABLE IF NOT EXISTS medicos (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  nome VARCHAR(120) NOT NULL,
  especialidade VARCHAR(80) NOT NULL,
  crm VARCHAR(30) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS consultas (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  paciente_id BIGINT NOT NULL,
  medico_id BIGINT NOT NULL,
  data_hora DATETIME NOT NULL,
  status VARCHAR(20) NOT NULL,
  -- Coluna gerada: só tem valor quando a consulta está AGENDADA.
  -- O UNIQUE abaixo impede 2 consultas ativas do mesmo médico no mesmo horário
  -- (valores NULL não colidem, então CANCELADA/REALIZADA liberam o horário).
  horario_ativo DATETIME GENERATED ALWAYS AS
      (CASE WHEN status = 'AGENDADA' THEN data_hora ELSE NULL END) STORED,
  CONSTRAINT fk_consulta_paciente FOREIGN KEY (paciente_id) REFERENCES pacientes(id) ON DELETE RESTRICT,
  CONSTRAINT fk_consulta_medico   FOREIGN KEY (medico_id)   REFERENCES medicos(id)   ON DELETE RESTRICT,
  CONSTRAINT ck_status CHECK (status IN ('AGENDADA','REALIZADA','CANCELADA')),
  CONSTRAINT uq_medico_horario_ativo UNIQUE (medico_id, horario_ativo)
);

-- Dados fictícios para teste (só entram se as tabelas estiverem vazias; pode rodar o script de novo)
INSERT INTO pacientes (nome, data_nascimento, telefone)
SELECT * FROM (
  SELECT 'Maria Fictícia' AS nome, DATE '1990-05-10' AS data_nascimento, '(85) 90000-0001' AS telefone
  UNION ALL
  SELECT 'João de Teste', DATE '1985-11-23', '(85) 90000-0002'
) AS novos
WHERE NOT EXISTS (SELECT 1 FROM pacientes);

INSERT IGNORE INTO medicos (nome, especialidade, crm) VALUES
  ('Dra. Ana Exemplo', 'Cardiologia',  'CRM-TESTE-001'),
  ('Dr. Paulo Modelo', 'Dermatologia', 'CRM-TESTE-002');
