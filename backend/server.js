const express = require('express');
const { abrir, conferirSenha, sincronizarCatalogo } = require('./db');

const db = abrir();
const app = express();
app.use(express.json());

const PORTA = process.env.PORT || 3000;

const texto = v => (typeof v === 'string' || typeof v === 'number') ? String(v).trim() : '';

function buscarVoto(usuarioId) {
    const v = db.prepare(
        `SELECT f.id AS fId, f.nome AS fNome, f.genero AS fGenero, f.foto AS fFoto, d.id AS dId, d.nome AS dNome
         FROM voto v JOIN filme f ON f.id = v.filme_id JOIN diretor d ON d.id = v.diretor_id
         WHERE v.usuario_id = ?`).get(usuarioId);
    if (!v) return { votou: false, filme: null, diretor: null };
    return {
        votou: true,
        filme: { id: v.fId, nome: v.fNome, genero: v.fGenero, foto: v.fFoto },
        diretor: { id: v.dId, nome: v.dNome },
    };
}

// Sorteia um token 0-100 que nenhum outro usuário esteja usando
function gerarToken(usuarioId) {
    const usados = new Set(db.prepare('SELECT token FROM usuario WHERE token IS NOT NULL AND id <> ?')
        .all(usuarioId).map(u => u.token));
    const livres = [];
    for (let t = 0; t <= 100; t++) if (!usados.has(t)) livres.push(t);
    const token = livres[Math.floor(Math.random() * livres.length)];
    db.prepare('UPDATE usuario SET token = ? WHERE id = ?').run(token, usuarioId);
    return token;
}

// POST /login  { login, senha }
app.post('/login', (req, res) => {
    const login = texto(req.body?.login);
    const senha = texto(req.body?.senha);
    if (!login || !senha) return res.status(400).json({ erro: 'Login e senha são obrigatórios' });

    const usuario = db.prepare('SELECT id, nome, senha FROM usuario WHERE login = ?').get(login);
    if (!usuario || !conferirSenha(senha, usuario.senha)) {
        return res.status(401).json({ erro: 'Login ou senha inválidos' });
    }

    const token = gerarToken(usuario.id);
    res.json({ id: usuario.id, nome: usuario.nome, token, ...buscarVoto(usuario.id) });
});

// POST /votos  { usuarioId, token, filmeId, diretorId }
app.post('/votos', async (req, res) => {
    const usuarioId = Number(req.body?.usuarioId);
    const token = Number(req.body?.token);
    const filmeId = texto(req.body?.filmeId);
    const diretorId = texto(req.body?.diretorId);

    if (!Number.isInteger(usuarioId) || !Number.isInteger(token) || !filmeId || !diretorId) {
        return res.status(400).json({ erro: 'usuarioId, token, filmeId e diretorId são obrigatórios' });
    }

    const usuario = db.prepare('SELECT token FROM usuario WHERE id = ?').get(usuarioId);
    if (!usuario || usuario.token === null || usuario.token !== token) {
        return res.status(401).json({ erro: 'Token inválido' });
    }

    if (db.prepare('SELECT 1 FROM voto WHERE usuario_id = ?').get(usuarioId)) {
        return res.status(409).json({ erro: 'Usuário já votou' });
    }

    const existe = () =>
        db.prepare('SELECT 1 FROM filme WHERE id = ?').get(filmeId) &&
        db.prepare('SELECT 1 FROM diretor WHERE id = ?').get(diretorId);

    // Os JSONs da Academia podem mudar: tenta atualizar antes de recusar
    if (!existe()) {
        try {
            await sincronizarCatalogo(db);
        } catch (e) {
            console.error('Falha ao sincronizar catálogo:', e.message);
        }
        if (!existe()) return res.status(400).json({ erro: 'Filme ou diretor inexistente' });
    }

    try {
        db.prepare('INSERT INTO voto (usuario_id, filme_id, diretor_id) VALUES (?, ?, ?)')
            .run(usuarioId, filmeId, diretorId);
    } catch (e) {
        if (String(e.message).includes('UNIQUE')) return res.status(409).json({ erro: 'Usuário já votou' });
        throw e;
    }
    res.json({ mensagem: 'Voto registrado com sucesso' });
});

app.use((req, res) => res.status(404).json({ erro: 'Rota não encontrada' }));

// JSON mal formado ou erro inesperado: responde sempre em JSON
app.use((err, req, res, next) => {
    if (err.type === 'entity.parse.failed') return res.status(400).json({ erro: 'JSON inválido' });
    console.error(err);
    res.status(500).json({ erro: 'Erro interno do servidor' });
});

app.listen(PORTA, '0.0.0.0', () => console.log(`Sistema Central ouvindo na porta ${PORTA}`));
