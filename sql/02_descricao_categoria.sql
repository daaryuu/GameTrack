-- ==============================================================
-- GameTrack: acrescenta a descrição opcional das categorias (RF011)
-- Só é necessário em bancos criados antes dessa coluna existir no 01_criar_tabelas.sql.
-- Uso: mysql -u <usuario> -p < sql/02_descricao_categoria.sql
-- Pode ser executado de novo: só cria a coluna se ela ainda não existir.
-- ==============================================================

USE gametrack;

SET @coluna_existe = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'gametrack'
      AND TABLE_NAME = 'Categoria'
      AND COLUMN_NAME = 'descricao');

SET @comando = IF(@coluna_existe = 0,
    'ALTER TABLE Categoria ADD COLUMN descricao VARCHAR(200) NULL AFTER nome',
    'DO 0');

PREPARE acrescentar_descricao FROM @comando;
EXECUTE acrescentar_descricao;
DEALLOCATE PREPARE acrescentar_descricao;
