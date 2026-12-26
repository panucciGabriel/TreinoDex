<img src="./assets/banner.svg" width="100%" alt="TreinoDex: API para personal trainers. Cada um só acessa os próprios alunos.">

API REST em **Java 21** e **Spring Boot 4** para personal trainers gerenciarem alunos, fichas de treino e exercícios. Projeto pessoal de estudo, com foco em **autenticação e controle de acesso**.

## O que a API protege

<img src="./assets/acesso.svg" width="100%" alt="Com o mesmo ID, o personal dono recebe 200 e outro personal recebe 404.">

Ter um token válido não basta: a API confere quem é o dono antes de responder. Em alunos e treinos, o dono já faz parte da busca no banco:

```java
Optional<Student> findByIdAndPersonalTrainer(UUID id, User personal);
```

Nos exercícios, a API percorre ficha, aluno e personal, e responde `403` quando o dono é outro.

## O que mais tem

- **Senhas** guardadas com BCrypt, nunca em texto puro
- **Paginação** nas listas de alunos e de exercícios
- **Erros de validação** com o campo e a mensagem, em um só lugar (`@RestControllerAdvice`)
- **Documentação** no Swagger e **testes unitários** com JUnit 5 e Mockito

## Como os dados se ligam

<img src="./assets/modelo.svg" width="100%" alt="Um personal tem vários alunos, cada aluno tem várias fichas e cada ficha tem vários exercícios.">

## Rotas

Fora as de `/auth`, todas exigem `Authorization: Bearer <token>`.

| Rota | Métodos | Para quê |
| :--- | :--- | :--- |
| `/auth/register` | `POST` | Criar conta |
| `/auth/login` | `POST` | Receber o token |
| `/students` | `GET` `POST` | Listar e cadastrar alunos |
| `/students/{id}` | `PUT` `DELETE` | Atualizar e remover um aluno |
| `/workouts/student/{studentId}` | `GET` `POST` | Listar e criar fichas |
| `/exercises/workout/{workoutId}` | `GET` `POST` | Listar e adicionar exercícios |

## Como rodar

Você precisa de Java 21 e Docker. O banco usa a porta `5433`, para não brigar com um PostgreSQL que já esteja na `5432`.

**1. Baixe o projeto e suba o banco**

```bash
git clone https://github.com/panucciGabriel/TreinoDex.git
cd TreinoDex
docker run --name treinodex-db -p 5433:5432 -e POSTGRES_DB=treinodex_db -e POSTGRES_PASSWORD=postgres -d postgres:16
```

**2. Defina as variáveis e inicie a API**

No Windows (PowerShell):

```powershell
$bytes = New-Object byte[] 32
[Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
$env:DB_URL = "jdbc:postgresql://localhost:5433/treinodex_db"
.\mvnw.cmd spring-boot:run
```

No Linux ou macOS:

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
export DB_URL="jdbc:postgresql://localhost:5433/treinodex_db"
sh mvnw spring-boot:run
```

Sem a variável `JWT_SECRET`, a aplicação não inicia. É proposital: nenhuma chave fica no código.

**3. Crie uma conta e teste**

Abra o Swagger em `http://localhost:8080/swagger-ui/index.html` e envie isto em `POST /auth/register`:

```json
{
  "name": "Ana",
  "email": "ana@exemplo.com",
  "password": "uma-senha",
  "role": "USER"
}
```

Depois, faça o login em `POST /auth/login`, copie o token e cole no botão **Authorize**.

<details>
<summary><b>Rodar os testes</b></summary>

```bash
sh mvnw test "-Dtest=StudentControllerTest"   # unitários, sem banco
sh mvnw test                                  # todos, com o banco e a DB_URL do passo 2
```

No Windows, troque `sh mvnw` por `.\mvnw.cmd`. Os testes unitários cobrem a listagem de alunos.

</details>

<details>
<summary><b>Próximos passos</b></summary>

- [ ] Remover aluno que já tem fichas (hoje a API responde erro 500)
- [ ] Testar as regras de acesso entre personais diferentes
- [ ] Definir o papel do usuário no servidor, e não no cadastro
- [ ] Ativar o Flyway e versionar todas as tabelas (hoje o Hibernate gera o schema)
- [ ] Validar a entrada em todos os endpoints (hoje, só em exercícios)
- [ ] Atualizar e remover treinos e exercícios

</details>

---

Feito por **[Gabriel Panucci](https://github.com/panucciGabriel)** · [LinkedIn](https://www.linkedin.com/in/gabriel-panucci)
