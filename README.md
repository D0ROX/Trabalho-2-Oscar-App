# Oscar App 🎬

Trabalho 2 – DS151 Desenvolvimento para Dispositivos Móveis (UFPR, 2026/2).

Aplicativo Android de votação do Oscar (filme e diretor) com autenticação, token de votação e confirmação via web services REST.

## Integrantes

| Nome | GRR |
|---|---|
| Danniel Eduardo Dorox | 20243721 |
| Gabriel Silva Costa | 20242064 |
| Murilo da Silva Santos | 20240992 |
| Reinaldo Antônio Castellano Neto | 20241499 |

## Estrutura

```
android/   Oscar App – cliente Android (Kotlin, minSdk 29)
backend/   Sistema Central – API REST (Node + Express + SQLite)
```

## Como rodar

### Backend
```bash
cd backend
npm install
npm run seed   # cria o banco, usuários de teste e importa filmes/diretores
npm start      # http://localhost:3000
```

### Android
Abrir a pasta `android/` no Android Studio e executar.
No emulador a API fica em `http://10.0.2.2:3000/`; em celular real, trocar pelo IP da máquina do backend.

## Endpoints

| Método | Rota | Descrição |
|---|---|---|
| POST | `/login` | Autentica e gera o token de votação (0–100) |
| POST | `/votos` | Registra os votos (filme + diretor) validando o token |

Filmes e diretores: `http://200.236.3.97/filme.json` e `http://200.236.3.97/diretor.json`.
