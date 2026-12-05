DROP DATABASE IF EXISTS techlaudo;

CREATE DATABASE techlaudo
DEFAULT CHARACTER SET utf8mb4
DEFAULT COLLATE utf8mb4_unicode_ci;

USE techlaudo;

CREATE TABLE clientes (
    id_cliente INT AUTO_INCREMENT PRIMARY KEY,
    nome_completo VARCHAR(150) NOT NULL,
    telefone_whatsapp VARCHAR(30) NOT NULL,
    email VARCHAR(120)
);

CREATE TABLE equipamentos (
    id_equipamento INT AUTO_INCREMENT PRIMARY KEY,
    tipo VARCHAR(50) NOT NULL,
    processador VARCHAR(100),
    placa_mae VARCHAR(100),
    memoria_ram VARCHAR(50),
    id_cliente INT NOT NULL,
    CONSTRAINT fk_equipamento_cliente
        FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
);

CREATE TABLE ordens_servico (
    id_os INT AUTO_INCREMENT PRIMARY KEY,
    data_entrada DATE NOT NULL,
    servico_contratado VARCHAR(150) NOT NULL,
    problema_relatado TEXT NOT NULL,
    status_os VARCHAR(30) NOT NULL,
    id_equipamento INT NOT NULL,
    CONSTRAINT fk_os_equipamento
        FOREIGN KEY (id_equipamento) REFERENCES equipamentos(id_equipamento)
        ON UPDATE CASCADE
        ON DELETE RESTRICT
) AUTO_INCREMENT = 1001;

INSERT INTO clientes (nome_completo, telefone_whatsapp, email) VALUES
('João Silva', '11998153271', 'joao@email.com'),
('Ana Clara Souza', '27999112233', 'ana@email.com'),
('Carlos Eduardo', '27988776655', 'carlos@email.com');

INSERT INTO equipamentos (tipo, processador, placa_mae, memoria_ram, id_cliente) VALUES
('Notebook', 'Core i7 8ª', 'Dell Inspiron', '8GB DDR4', 1),
('Desktop', 'Ryzen 5 5600', 'B450M', '16GB DDR4', 2),
('Notebook', 'Core i5 11ª', 'Lenovo IdeaPad', '8GB DDR4', 3);

INSERT INTO ordens_servico (data_entrada, servico_contratado, problema_relatado, status_os, id_equipamento) VALUES
(DATE_SUB(CURDATE(), INTERVAL 2 DAY), 'Formatação e Limpeza', 'Sistema lento e aquecendo', 'Concluído', 3),
(DATE_SUB(CURDATE(), INTERVAL 1 DAY), 'Upgrade SSD e RAM', 'Instalação de SSD NVMe 512GB', 'Em Andamento', 2),
(CURDATE(), 'Diagnóstico Geral', 'Notebook não liga ao pressionar power', 'Em Análise', 1);