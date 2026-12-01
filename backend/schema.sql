-- Sistema Central do Oscar App

CREATE TABLE IF NOT EXISTS usuario (
    id    INTEGER PRIMARY KEY AUTOINCREMENT,
    login TEXT    NOT NULL UNIQUE,
    senha TEXT    NOT NULL,          -- hash scrypt "salt:hash", nunca devolvida
    nome  TEXT    NOT NULL,
    token INTEGER UNIQUE CHECK (token BETWEEN 0 AND 100)  -- token da sessão de login atual
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_usuario_login ON usuario(login);

CREATE TABLE IF NOT EXISTS filme (
    id     TEXT PRIMARY KEY,         -- id vem como texto no filme.json
    nome   TEXT NOT NULL,
    genero TEXT NOT NULL,
    foto   TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS diretor (
    id   TEXT PRIMARY KEY,
    nome TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS voto (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    usuario_id INTEGER NOT NULL UNIQUE REFERENCES usuario(id),  -- 1 voto por usuário
    filme_id   TEXT    NOT NULL REFERENCES filme(id),
    diretor_id TEXT    NOT NULL REFERENCES diretor(id),
    criado_em  TEXT    NOT NULL DEFAULT CURRENT_TIMESTAMP
);
