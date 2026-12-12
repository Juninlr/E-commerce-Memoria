-- This file allow to write SQL commands that will be emitted in test and dev.
-- The commands are commented as their support depends of the database
-- insert into myentity (id, field) values(1, 'field-1');
-- insert into myentity (id, field) values(2, 'field-2');
-- insert into myentity (id, field) values(3, 'field-3');
-- alter sequence myentity_seq restart with 4;

-- Fornecedores (ids 1 e 2) e Fabricantes (ids 3 e 4)
insert into empresa (nome, cnpj, telefone, email) values ('Kabum','12345678901234','11999999999','kabum@example.com');
insert into fornecedor (id, prazoEntrega) values(1, 7);
insert into empresa (nome, cnpj, telefone, email) values ('Terabyte','98765432109876','11988888888','terabyte@example.com');
insert into fornecedor (id, prazoEntrega) values(2, 5);
insert into empresa (nome, cnpj, telefone, email) values ('Kingston','45678901234567','11977777777','kingston@example.com');
insert into fabricante (id, paisOrigem, site) values(3, 'EUA', 'https://www.kingston.com');
insert into empresa (nome, cnpj, telefone, email) values ('Corsair','56789012345678','11966666666','corsair@example.com');
insert into fabricante (id, paisOrigem, site) values(4, 'EUA', 'https://www.corsair.com');
 
-- Categorias (ids 1, 2 e 3)
insert into categoria (nome, descricao) values ('Desktop', 'Memórias para PC de mesa');
insert into categoria (nome, descricao) values ('Notebook', 'Memórias SODIMM para notebooks');
insert into categoria (nome, descricao) values ('Gamer', 'Memórias de alta performance');
 
-- Estoques (ids 1 a 4): um para cada memória, pois o relacionamento é 1:1
insert into estoque (quantidade, quantidadeMinima, localizacao) values (50, 10, 'Prateleira A1');
insert into estoque (quantidade, quantidadeMinima, localizacao) values (30, 5, 'Prateleira A2');
insert into estoque (quantidade, quantidadeMinima, localizacao) values (20, 5, 'Prateleira A3');
insert into estoque (quantidade, quantidadeMinima, localizacao) values (15, 3, 'Prateleira B1');
 
-- Memórias (ids 1 a 4), cada uma com fornecedor, fabricante e estoque
insert into memoria (preco, modelo, gigas, velocidade, fornecedor_id, fabricante_id, estoque_id) values (249.90, 'DDR4', '16GB', '3600Mhz', 1, 3, 1);
insert into memoria (preco, modelo, gigas, velocidade, fornecedor_id, fabricante_id, estoque_id) values (599.90, 'DDR5', '32GB', '5600Mhz', 2, 4, 2);
insert into memoria (preco, modelo, gigas, velocidade, fornecedor_id, fabricante_id, estoque_id) values (89.90, 'DDR3', '8GB', '1600Mhz', 1, 3, 3);
insert into memoria (preco, modelo, gigas, velocidade, fornecedor_id, fabricante_id, estoque_id) values (139.90, 'DDR4', '8GB', '3200Mhz', 2, 4, 4);
 
-- N:N Memória x Categoria (só depois de existirem memórias e categorias)
insert into memoria_categoria (memoria_id, categoria_id) values (1, 1);
insert into memoria_categoria (memoria_id, categoria_id) values (1, 3);
insert into memoria_categoria (memoria_id, categoria_id) values (2, 1);
insert into memoria_categoria (memoria_id, categoria_id) values (2, 3);
insert into memoria_categoria (memoria_id, categoria_id) values (3, 2);
insert into memoria_categoria (memoria_id, categoria_id) values (4, 1);
insert into memoria_categoria (memoria_id, categoria_id) values (4, 2);

-- Usuários (perfil: 1 = ADM, 2 = CLIENTE)
-- admin / admin123  e  cliente / cliente123  (senhas guardadas como hash bcrypt)
insert into usuario (nome, email, login, senha, cpf, telefone, perfil) values ('Administrador', 'admin@memorias.com.br', 'admin', '$2a$12$NuFAjpX84oMYS3pZtcvg9egfWLKF4xecDHpMoRWUwmBFaeLcONDTi', null, null, 1);
insert into usuario (nome, email, login, senha, cpf, telefone, perfil) values ('Cliente Exemplo', 'cliente@email.com', 'cliente', '$2a$12$SyD7.xw8NXFKzvi2shTMsurIFlyu/o54li4moJd2iqGqdogZpykbS', '12345678901', '63999990000', 2);

-- Endereço do cliente (id 1)
insert into endereco (cep, logradouro, numero, complemento, bairro, cidade, uf, usuario_id) values ('77001002', 'Quadra 104 Norte, Rua NE 5', '10', 'Apto 201', 'Plano Diretor Norte', 'Palmas', 'TO', 2);
