const { DatabaseSync } = require('node:sqlite');
const crypto = require('node:crypto');
const fs = require('node:fs');
const path = require('node:path');

const DB_PATH = path.join(__dirname, 'oscar.db');
const URL_FILMES = 'http://200.236.3.97/filme.json';
const URL_DIRETORES = 'http://200.236.3.97/diretor.json';

function abrir() {
    const db = new DatabaseSync(DB_PATH);
    db.exec('PRAGMA foreign_keys = ON');
    db.exec(fs.readFileSync(path.join(__dirname, 'schema.sql'), 'utf8'));
    return db;
}

function hashSenha(senha) {
    const salt = crypto.randomBytes(16).toString('hex');
    return salt + ':' + crypto.scryptSync(senha, salt, 64).toString('hex');
}

function conferirSenha(senha, salvo) {
    const [salt, hash] = salvo.split(':');
    const teste = crypto.scryptSync(senha, salt, 64);
    return crypto.timingSafeEqual(teste, Buffer.from(hash, 'hex'));
}

// Busca os JSONs do servidor da Academia e atualiza as tabelas filme e diretor
async function sincronizarCatalogo(db) {
    const [filmes, diretores] = await Promise.all([
        fetch(URL_FILMES).then(r => r.json()),
        fetch(URL_DIRETORES).then(r => r.json()),
    ]);
    const upFilme = db.prepare(
        `INSERT INTO filme (id, nome, genero, foto) VALUES (?, ?, ?, ?)
         ON CONFLICT(id) DO UPDATE SET nome = excluded.nome, genero = excluded.genero, foto = excluded.foto`);
    const upDiretor = db.prepare(
        `INSERT INTO diretor (id, nome) VALUES (?, ?)
         ON CONFLICT(id) DO UPDATE SET nome = excluded.nome`);
    for (const f of filmes) upFilme.run(String(f.id), f.nome, f.genero, f.foto || '');
    for (const d of diretores) upDiretor.run(String(d.id), d.nome);
    return { filmes: filmes.length, diretores: diretores.length };
}

module.exports = { abrir, hashSenha, conferirSenha, sincronizarCatalogo, DB_PATH };
