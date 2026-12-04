-- ==============================================================
-- GameTrack: dados de exemplo para demonstração
-- Acrescenta jogos ao catálogo e a conta "maria" (senha: senha1234), com biblioteca,
-- categorias e reviews. A conta "admin" é criada pelo servidor, não por este script.
-- Uso: mysql -u <usuario> -p < sql/03_dados_demonstracao.sql
-- Pode ser executado de novo: só insere o que ainda não existe e não apaga nada.
-- ==============================================================

SET NAMES utf8mb4;

USE gametrack;

-- Catálogo de jogos (RF003)
INSERT INTO Jogo (titulo, genero, desenvolvedora, ano)
SELECT novo.titulo, novo.genero, novo.desenvolvedora, novo.ano
FROM (
    SELECT 'Hollow Knight' AS titulo, 'Metroidvania' AS genero,
           'Team Cherry' AS desenvolvedora, 2017 AS ano
    UNION ALL SELECT 'Hades', 'Roguelike', 'Supergiant Games', 2020
    UNION ALL SELECT 'Celeste', 'Plataforma', 'Maddy Makes Games', 2018
    UNION ALL SELECT 'Stardew Valley', 'Simulação', 'ConcernedApe', 2016
    UNION ALL SELECT 'Portal 2', 'Quebra-cabeça', 'Valve', 2011
    UNION ALL SELECT 'The Witcher 3: Wild Hunt', 'RPG', 'CD Projekt Red', 2015
    UNION ALL SELECT 'Elden Ring', 'RPG', 'FromSoftware', 2022
    UNION ALL SELECT 'Minecraft', 'Sobrevivência', 'Mojang Studios', 2011
    UNION ALL SELECT 'Street Fighter 6', 'Luta', 'Capcom', 2023
    UNION ALL SELECT 'Forza Horizon 5', 'Corrida', 'Playground Games', 2021
) AS novo
WHERE NOT EXISTS (SELECT 1 FROM Jogo j WHERE j.titulo = novo.titulo);

-- Conta comum de exemplo (RF001). O hash bcrypt corresponde à senha "senha1234".
INSERT INTO Usuario (apelido, senha_hash, perfil)
SELECT 'maria', '$2a$12$4UoGwsLdDppg2b1Umv5myuo76o7AnJRUuKgvAFJ2sI6EpyCOYzyJC', 'USUARIO'
WHERE NOT EXISTS (SELECT 1 FROM Usuario WHERE apelido = 'maria');

SET @maria = (SELECT id FROM Usuario WHERE apelido = 'maria');

-- Categorias da maria (RF011)
INSERT INTO Categoria (usuario_id, nome, descricao)
SELECT @maria, nova.nome, nova.descricao
FROM (
    SELECT 'Favoritos' AS nome, 'Os jogos que mais gostei' AS descricao
    UNION ALL SELECT 'Para jogar com amigos', 'Jogos cooperativos'
) AS nova
WHERE NOT EXISTS (
    SELECT 1 FROM Categoria c WHERE c.usuario_id = @maria AND c.nome = nova.nome);

-- Biblioteca da maria (RF007, RF009, RF011.1 e RF012)
INSERT INTO ItemBiblioteca
    (usuario_id, jogo_id, plataforma, status, tempo_jogado_min, categoria_id, nota, review)
SELECT @maria, j.id, novo.plataforma, novo.status, novo.minutos, c.id, novo.nota, novo.review
FROM (
    SELECT 'Hollow Knight' AS titulo, 'PC' AS plataforma, 'CONCLUIDO' AS status,
           1800 AS minutos, 'Favoritos' AS categoria, 5 AS nota,
           'Exploração incrível e chefes desafiadores.' AS review
    UNION ALL SELECT 'Celeste', 'NINTENDO', 'PLATINADO', 900, 'Favoritos', 4,
           'Difícil na medida certa, com uma história bonita.'
    UNION ALL SELECT 'Stardew Valley', 'PC', 'SENDO_JOGADO', 1200,
           'Para jogar com amigos', NULL, NULL
    UNION ALL SELECT 'Elden Ring', 'PLAYSTATION', 'BACKLOG', 0, NULL, NULL, NULL
) AS novo
JOIN Jogo j ON j.titulo = novo.titulo
LEFT JOIN Categoria c ON c.usuario_id = @maria AND c.nome = novo.categoria
WHERE NOT EXISTS (
    SELECT 1 FROM ItemBiblioteca i
    WHERE i.usuario_id = @maria AND i.jogo_id = j.id AND i.plataforma = novo.plataforma);
