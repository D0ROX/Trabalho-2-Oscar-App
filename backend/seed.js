// Recria o banco com dados de teste para a apresentação.
//
// Usuários (senha de todos: oscar123)
//   ana    - pode votar
//   bruno  - pode votar
//   carla  - já tem voto confirmado (entra bloqueada)
//   diego  - nunca usado, sem votos
//   eva    - nunca usada, sem votos
const fs = require('node:fs');
const { abrir, hashSenha, sincronizarCatalogo, DB_PATH } = require('./db');

async function main() {
    fs.rmSync(DB_PATH, { force: true });
    const db = abrir();

    const total = await sincronizarCatalogo(db);
    console.log(`Catálogo importado: ${total.filmes} filmes, ${total.diretores} diretores`);

    const insere = db.prepare('INSERT INTO usuario (login, senha, nome) VALUES (?, ?, ?)');
    for (const [login, nome] of [['ana', 'Ana'], ['bruno', 'Bruno'], ['carla', 'Carla'], ['diego', 'Diego'], ['eva', 'Eva']]) {
        insere.run(login, hashSenha('oscar123'), nome);
    }

    // Carla já logou e confirmou o voto
    const carla = db.prepare("SELECT id FROM usuario WHERE login = 'carla'").get();
    const filme = db.prepare('SELECT id FROM filme ORDER BY rowid LIMIT 1').get();
    const diretor = db.prepare('SELECT id FROM diretor ORDER BY rowid LIMIT 1').get();
    db.prepare('UPDATE usuario SET token = 7 WHERE id = ?').run(carla.id);
    db.prepare('INSERT INTO voto (usuario_id, filme_id, diretor_id) VALUES (?, ?, ?)').run(carla.id, filme.id, diretor.id);

    console.log('5 usuários criados (senha: oscar123). Banco em', DB_PATH);
    db.close();
}

main().catch(e => {
    console.error('Erro no seed:', e.message);
    process.exit(1);
});
