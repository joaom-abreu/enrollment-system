# 🎓 Sistema de Matrículas

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Sistema web de <b>matrículas de uma universidade</b>. A secretaria cadastra cursos, disciplinas, professores e alunos, gera o <i>currículo de cada semestre</i> e define o <i>período de matrículas</i>. Durante o período, o aluno se matricula em até <b>4 disciplinas obrigatórias</b> e <b>2 optativas</b> e pode cancelar matrículas; cada mudança é enviada ao <b>sistema de cobranças</b>. Ao encerrar o período, só as disciplinas com pelo menos 3 alunos continuam ativas. Back-end em <b>Spring Boot</b>, front-end em <b>React + Vite</b> e banco no <b>MongoDB Atlas</b>, seguindo a arquitetura <b>MVC</b>.
      </div>
    </td>
    <td>
      <div>
        <img src="./docs/assets/logo.svg" alt="Logo do Sistema de Matrículas" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

[![CI](https://github.com/joaom-abreu/enrollment-system/actions/workflows/ci.yml/badge.svg)](https://github.com/joaom-abreu/enrollment-system/actions/workflows/ci.yml) [![Versão](https://img.shields.io/badge/Versão-v1.0.0-1F4E79)](https://github.com/joaom-abreu/enrollment-system/releases) ![Status](https://img.shields.io/badge/Status-protótipo_concluído-1F4E79) [![Licença](https://img.shields.io/github/license/joaom-abreu/enrollment-system)](#-licença)

![Java](https://img.shields.io/badge/Java-25-1F4E79?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-1F4E79?style=for-the-badge&logo=springboot&logoColor=white) ![MongoDB Atlas](https://img.shields.io/badge/MongoDB-Atlas-1F4E79?style=for-the-badge&logo=mongodb&logoColor=white) ![React](https://img.shields.io/badge/React-19.3-1F4E79?style=for-the-badge&logo=react&logoColor=white) ![Vite](https://img.shields.io/badge/Vite-8.4-1F4E79?style=for-the-badge&logo=vite&logoColor=white) ![React Router](https://img.shields.io/badge/React_Router-7.18-1F4E79?style=for-the-badge&logo=reactrouter&logoColor=white)

---

## 📚 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades](#-funcionalidades)
- [Diagrama de Casos de Uso](#-diagrama-de-casos-de-uso)
- [Regras de Negócio](#-regras-de-negócio)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
- [Contas de Demonstração](#-contas-de-demonstração)
- [Deploy](#-deploy)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Endpoints da API](#-endpoints-da-api)
- [Testes](#-testes)
- [Interpretações e Limitações](#-interpretações-e-limitações)
- [Documentações Utilizadas](#-documentações-utilizadas)
- [Autor](#-autor)
- [Licença](#-licença)

---

## 📝 Sobre o Projeto

Projeto do **LAB03** da disciplina **Desenvolvimento e Integração de Aplicações Web (DIAW)**, do curso de Engenharia de Software da **PUC Minas**, com o Prof. Dr. João Paulo Aramuni.

Hoje, a matrícula de uma universidade costuma depender de planilhas e de trabalho manual da secretaria: conferir limites de disciplinas por aluno, contar vagas, decidir quais turmas vão acontecer e avisar o setor financeiro. Este sistema informatiza esse processo:

- a **secretaria** mantém os cadastros, monta o currículo do semestre e controla o período de matrículas;
- o **aluno** escolhe as disciplinas dentro das regras (limites, vagas e prazo) e acompanha o resultado;
- o **professor** consulta os alunos matriculados nas suas disciplinas;
- o **sistema de cobranças** é avisado de cada mudança para cobrar o valor certo de cada aluno.

Todos entram com usuário e senha, e cada perfil só vê o que lhe cabe.

---

## ✨ Funcionalidades

- 🔐 **Login com usuário e senha** (JWT) para alunos, professores e secretaria; cada perfil vê só o próprio menu e as próprias telas.
- 🗂️ **Cadastros da secretaria:** cursos, disciplinas (com filtro por curso), professores e alunos (com busca por nome ou número de matrícula).
- 📅 **Currículo do semestre:** disciplinas ofertadas, cada uma com um professor, e o período de matrículas com datas editáveis.
- 📝 **Matrícula do aluno:** até 4 disciplinas obrigatórias e 2 optativas, com no máximo 60 alunos por disciplina e contadores na tela.
- ❌ **Cancelamento de matrícula** enquanto o período estiver aberto, liberando a vaga na hora.
- ✅ **Encerramento do período:** disciplinas com 3 ou mais alunos ficam ativas e as matrículas são confirmadas; as outras são canceladas.
- 💳 **Notificação ao sistema de cobranças** (simulado) a cada matrícula, cancelamento e encerramento, com a lista de disciplinas e o total de créditos.
- 👨‍🏫 **Turmas do professor:** lista de alunos matriculados em cada disciplina que ele ministra.
- 📖 **Documentação da API** com Swagger, incluindo o botão Authorize para testar com o token.

---

## 🎯 Diagrama de Casos de Uso

<img src="./docs/uml/v2/casos-de-uso.png" alt="Diagrama de casos de uso" width="800px">

Fonte em PlantUML: [`docs/uml/v2/casos-de-uso.puml`](./docs/uml/v2/casos-de-uso.puml). A versão inicial (v1), feita antes do código, está em [`docs/uml/v1`](./docs/uml/v1).

---

## 📏 Regras de Negócio

| Código | Regra |
| --- | --- |
| RN01 | Só o login, o status do sistema e a documentação da API são públicos. Não há cadastro público: só a secretaria cria alunos e professores, com senha inicial. |
| RN02 | O usuário (`username`) é único entre alunos, professores e secretaria, com 3 a 30 caracteres (letras minúsculas, números, `.` e `_`). A senha tem no mínimo 8 caracteres e é salva com BCrypt. Na edição, senha em branco mantém a atual. |
| RN03 | Curso tem nome único e créditos maior que zero. Disciplina tem código único (salvo em maiúsculas), créditos maior que zero e curso existente. Aluno tem número de matrícula único e curso existente. |
| RN04 | O semestre segue o formato `AAAA/1` ou `AAAA/2`, com um currículo por semestre. O período de matrículas tem data de início menor ou igual à de fim. |
| RN05 | Cada oferta tem disciplina e professor existentes, e a mesma disciplina não aparece duas vezes no currículo. Ofertas e período só mudam enquanto o currículo não foi encerrado. Oferta com matrícula ativa não pode ser removida. |
| RN06 | Matrícula e cancelamento só com o período aberto: a data de hoje (fuso de São Paulo) está entre o início e o fim, inclusive, e o período não foi encerrado. |
| RN07 | No semestre, o aluno tem no máximo 4 matrículas ativas obrigatórias e 2 optativas, e nunca duas matrículas ativas na mesma disciplina. |
| RN08 | Oferta com 60 matrículas ativas não aceita novas ("Inscrições encerradas: a disciplina atingiu 60 alunos."). Um cancelamento libera a vaga enquanto o período estiver aberto. |
| RN09 | O aluno só vê e cancela as próprias matrículas. |
| RN10 | Depois de cada matrícula ou cancelamento, o sistema de cobranças recebe a lista atual de disciplinas ativas do aluno no semestre, com o total de créditos. |
| RN11 | Só a secretaria encerra o período, uma única vez e a partir da data de início. Oferta com 3 ou mais matrículas ativas fica ativa e as matrículas dela são confirmadas; as outras são canceladas. Cada aluno que tinha matrícula ativa recebe uma notificação final de cobrança só com as disciplinas confirmadas, mesmo que a lista fique vazia. |
| RN12 | Depois do encerramento, o semestre fica só para leitura. |
| RN13 | O professor só vê as próprias ofertas e a lista de alunos delas. A secretaria vê de todas. A lista e a contagem de alunos incluem as matrículas ativas e, depois do encerramento, as confirmadas e as de disciplina cancelada; as canceladas pelo aluno não aparecem. |
| RN14 | Não dá para excluir curso com disciplinas ou alunos, disciplina que está em algum currículo ou tem matrículas, professor com ofertas nem aluno com matrículas. |

> [!NOTE]
> As escolhas feitas onde o enunciado deixa margem (como "1ª opção" = obrigatória e "alternativa" = optativa) estão em [Interpretações e Limitações](#-interpretações-e-limitações).

---

## 📋 Histórias de Usuário

| HU | História | Ator |
| --- | --- | --- |
| [HU01](#hu01--fazer-login-e-sair) | Fazer login e sair | Todos |
| [HU02](#hu02--gerenciar-cursos) | Gerenciar cursos | Secretaria |
| [HU03](#hu03--gerenciar-disciplinas) | Gerenciar disciplinas | Secretaria |
| [HU04](#hu04--gerenciar-professores) | Gerenciar professores | Secretaria |
| [HU05](#hu05--gerenciar-alunos) | Gerenciar alunos | Secretaria |
| [HU06](#hu06--gerar-o-currículo-do-semestre) | Gerar o currículo do semestre | Secretaria |
| [HU07](#hu07--definir-o-período-de-matrículas) | Definir o período de matrículas | Secretaria |
| [HU08](#hu08--consultar-o-currículo-do-semestre-com-as-vagas) | Consultar o currículo do semestre com as vagas | Aluno |
| [HU09](#hu09--matricular-se-em-disciplina-obrigatória-1ª-opção) | Matricular-se em disciplina obrigatória (1ª opção) | Aluno |
| [HU10](#hu10--matricular-se-em-disciplina-optativa-alternativa) | Matricular-se em disciplina optativa (alternativa) | Aluno |
| [HU11](#hu11--cancelar-matrícula) | Cancelar matrícula | Aluno |
| [HU12](#hu12--consultar-minhas-matrículas-e-o-resultado-do-semestre) | Consultar minhas matrículas e o resultado do semestre | Aluno |
| [HU13](#hu13--receber-a-lista-de-disciplinas-do-aluno-para-cobrança) | Receber a lista de disciplinas do aluno para cobrança | Sistema de Cobranças |
| [HU14](#hu14--encerrar-o-período-de-matrículas) | Encerrar o período de matrículas | Secretaria |
| [HU15](#hu15--consultar-os-alunos-matriculados-nas-minhas-disciplinas) | Consultar os alunos matriculados nas minhas disciplinas | Professor |
| [HU16](#hu16--consultar-as-notificações-enviadas-ao-sistema-de-cobranças) | Consultar as notificações enviadas ao sistema de cobranças | Secretaria |

### HU01 — Fazer login e sair

> **Como** aluno, professor ou secretaria, **quero** entrar com meu usuário e senha e sair quando terminar, **para** usar só as funções do meu perfil.

**Critérios de aceitação**
- Com usuário e senha corretos, entro na tela inicial do meu perfil.
- Com usuário ou senha errados, vejo "Usuário ou senha inválidos." e continuo na tela de login.
- Sem login, qualquer outra tela me leva para o login.
- Ao clicar em "Sair", a sessão termina e volto para o login.

**Regras:** RN01, RN02

### HU02 — Gerenciar cursos

> **Como** secretaria, **quero** cadastrar, editar e excluir cursos com nome e número de créditos, **para** organizar as disciplinas e os alunos de cada curso.

**Critérios de aceitação**
- O curso tem nome único e número de créditos maior que zero.
- Um nome repetido mostra o erro ao lado do campo.
- Um curso com disciplinas ou alunos não pode ser excluído.

**Regras:** RN03, RN14

### HU03 — Gerenciar disciplinas

> **Como** secretaria, **quero** cadastrar, editar e excluir as disciplinas de cada curso, **para** depois ofertá-las no currículo do semestre.

**Critérios de aceitação**
- A disciplina tem código único (salvo em maiúsculas, como `ES-201`), nome, créditos e curso.
- Posso filtrar a lista de disciplinas por curso.
- Uma disciplina que está em algum currículo ou tem matrículas não pode ser excluída.

**Regras:** RN03, RN14

### HU04 — Gerenciar professores

> **Como** secretaria, **quero** cadastrar, editar e excluir professores com usuário e senha inicial, **para** que eles possam acessar o sistema.

**Critérios de aceitação**
- O usuário é único entre todos os perfis e a senha tem no mínimo 8 caracteres.
- Na edição, deixar a senha em branco mantém a senha atual.
- Um professor com ofertas não pode ser excluído.

**Regras:** RN02, RN14

### HU05 — Gerenciar alunos

> **Como** secretaria, **quero** cadastrar, buscar, editar e excluir alunos, **para** que eles possam se matricular.

**Critérios de aceitação**
- O aluno tem usuário, senha inicial, nome, número de matrícula único e curso.
- Posso buscar alunos por nome ou número de matrícula.
- Na edição, deixar a senha em branco mantém a senha atual.
- Um aluno com matrículas não pode ser excluído.

**Regras:** RN02, RN03, RN14

### HU06 — Gerar o currículo do semestre

> **Como** secretaria, **quero** criar o currículo de um semestre e ofertar disciplinas, cada uma com um professor, **para** que os alunos saibam o que podem cursar.

**Critérios de aceitação**
- O semestre segue o formato `AAAA/1` ou `AAAA/2`, e cada semestre tem um único currículo.
- Cada oferta tem uma disciplina e um professor, e a mesma disciplina não aparece duas vezes.
- Posso remover uma oferta que ainda não tem matrícula ativa.
- Depois do encerramento, o currículo não pode mais ser alterado.

**Regras:** RN04, RN05, RN12

### HU07 — Definir o período de matrículas

> **Como** secretaria, **quero** definir as datas de início e de fim das matrículas do semestre, **para** controlar quando os alunos podem se matricular.

**Critérios de aceitação**
- A data de início é menor ou igual à data de fim.
- Posso mudar as datas enquanto o período não foi encerrado.
- O período aparece como "Aguardando início", "Aberto", "Prazo encerrado" ou "Encerrado".

**Regras:** RN04, RN05, RN06

### HU08 — Consultar o currículo do semestre com as vagas

> **Como** aluno, **quero** ver as disciplinas ofertadas no semestre com professor, créditos e vagas, **para** escolher em quais vou me matricular.

**Critérios de aceitação**
- Vejo o código, o nome, os créditos, o professor e as vagas restantes de cada oferta.
- Uma disciplina com 60 alunos aparece como "Lotada".
- Vejo se o período de matrículas está aberto.

**Regras:** RN06, RN08

### HU09 — Matricular-se em disciplina obrigatória (1ª opção)

> **Como** aluno, **quero** me matricular em até 4 disciplinas obrigatórias, **para** montar o meu semestre.

**Critérios de aceitação**
- Só consigo me matricular com o período aberto.
- Tenho no máximo 4 matrículas obrigatórias ativas no semestre; a 5ª é recusada.
- Não consigo me matricular duas vezes na mesma disciplina.
- Uma disciplina com 60 alunos recusa a matrícula com "Inscrições encerradas: a disciplina atingiu 60 alunos."

**Regras:** RN06, RN07, RN08, RN10

### HU10 — Matricular-se em disciplina optativa (alternativa)

> **Como** aluno, **quero** me matricular em até 2 disciplinas optativas, **para** completar o meu semestre com disciplinas alternativas.

**Critérios de aceitação**
- Só consigo me matricular com o período aberto.
- Tenho no máximo 2 matrículas optativas ativas no semestre; a 3ª é recusada.
- Valem as mesmas regras de vaga e de disciplina repetida das obrigatórias.

**Regras:** RN06, RN07, RN08, RN10

### HU11 — Cancelar matrícula

> **Como** aluno, **quero** cancelar uma matrícula, **para** trocar de disciplina enquanto o período está aberto.

**Critérios de aceitação**
- Só consigo cancelar com o período aberto.
- Só consigo cancelar as minhas matrículas.
- O cancelamento libera a vaga na disciplina e no meu limite de obrigatórias ou optativas.

**Regras:** RN06, RN08, RN09, RN10

### HU12 — Consultar minhas matrículas e o resultado do semestre

> **Como** aluno, **quero** ver as minhas matrículas de cada semestre e o resultado depois do encerramento, **para** saber quais disciplinas vou cursar.

**Critérios de aceitação**
- Vejo as minhas matrículas agrupadas por semestre, com tipo e status.
- Vejo os contadores "Obrigatórias x/4" e "Optativas x/2" e o total de créditos do semestre.
- Depois do encerramento, cada matrícula aparece como "Confirmada" ou "Disciplina cancelada".

**Regras:** RN07, RN09, RN11

### HU13 — Receber a lista de disciplinas do aluno para cobrança

> **Como** sistema de cobranças, **quero** receber a lista atual de disciplinas de cada aluno sempre que ela mudar, **para** cobrar o valor certo.

**Critérios de aceitação**
- A cada matrícula ou cancelamento, recebo a lista de disciplinas ativas do aluno no semestre e o total de créditos.
- No encerramento, recebo uma notificação final por aluno só com as disciplinas confirmadas, mesmo que a lista fique vazia.

**Regras:** RN10, RN11

### HU14 — Encerrar o período de matrículas

> **Como** secretaria, **quero** encerrar o período de matrículas do semestre, **para** confirmar quais disciplinas vão acontecer.

**Critérios de aceitação**
- Só consigo encerrar a partir da data de início, e uma única vez.
- Disciplina com 3 ou mais alunos fica ativa e as matrículas dela são confirmadas; as outras são canceladas.
- Vejo um resumo com quantas disciplinas ficaram ativas, quantas foram canceladas e quantos alunos foram notificados.
- Depois do encerramento, o semestre fica só para leitura.

**Regras:** RN11, RN12

### HU15 — Consultar os alunos matriculados nas minhas disciplinas

> **Como** professor, **quero** ver a lista de alunos matriculados em cada disciplina que ministro, **para** me preparar para as aulas.

**Critérios de aceitação**
- Vejo só as minhas ofertas, agrupadas por semestre, com o número de alunos de cada uma.
- A lista mostra nome, número de matrícula, curso, tipo e status de cada aluno, sem as matrículas canceladas pelo aluno. Depois do encerramento, os alunos de disciplina cancelada continuam na lista, com o status "Disciplina cancelada".
- Não consigo ver a lista de uma disciplina de outro professor.
- A secretaria consegue ver a lista de qualquer disciplina.

**Regras:** RN13

### HU16 — Consultar as notificações enviadas ao sistema de cobranças

> **Como** secretaria, **quero** ver as notificações enviadas ao sistema de cobranças, **para** conferir o que foi cobrado de cada aluno.

**Critérios de aceitação**
- Vejo a data, o aluno, o número de matrícula, o semestre, as disciplinas, os créditos e o motivo de cada notificação.
- A lista vai da mais nova para a mais antiga.
- O motivo aparece como "Matrícula alterada" ou "Fechamento do semestre".

**Regras:** RN10, RN11

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

* **Biblioteca:** React 19.3
* **Linguagem:** JavaScript (sem TypeScript)
* **Rotas:** React Router 7.18
* **Estado da sessão:** Context API (`AuthContext`)
* **Estilização:** CSS Modules com variáveis de tema em `styles/tokens.css`
* **Build Tool:** Vite 8.4
* **Lint:** oxlint

### 🖥️ Back-end

* **Linguagem:** Java 25
* **Framework:** Spring Boot 4.2.0 (Maven Wrapper)
* **Banco de Dados:** MongoDB Atlas (cluster gratuito M0)
* **Acesso a dados:** Spring Data MongoDB (`MongoRepository`)
* **Autenticação:** Spring Security + JWT (JJWT 0.13.0) e senhas com BCrypt
* **Validação:** Bean Validation (`@Valid`)
* **Documentação da API:** Swagger (springdoc-openapi 3.2.1)
* **Testes:** JUnit 5, Mockito e MockMvc

### ⚙️ Infraestrutura & Ferramentas

* **CI:** GitHub Actions (testes do back-end, lint e build do front-end a cada push)
* **Diagramas:** PlantUML
* **Execução local conjunta:** `concurrently` (script `npm run dev:all`)

---

## 🏗 Arquitetura

O sistema segue a arquitetura **MVC em camadas**, dividida em dois projetos no mesmo repositório: o front-end em React (a **View**) e o back-end em Spring Boot, que expõe uma API REST. Os dois conversam por HTTP com JSON, enviando o token JWT no cabeçalho `Authorization`, e só o back-end acessa o MongoDB Atlas.

### Diagrama de Pacotes

<img src="./docs/uml/v2/pacotes.png" alt="Diagrama de pacotes" width="800px">

Fonte em PlantUML: [`docs/uml/v2/pacotes.puml`](./docs/uml/v2/pacotes.puml).

**Back-end** (as dependências apontam do controller para o model):

| Camada | Pacotes | Papel |
| --- | --- | --- |
| Controller | `controller` | Recebe as requisições HTTP, valida os DTOs de entrada com `@Valid`, chama um service e devolve um DTO. Não acessa o banco. |
| Service | `service` | Regras de negócio, checagem de perfil e de dono, conversão de documento para DTO e notificação ao sistema de cobranças (`BillingNotifier`). |
| Model | `model`, `repository` | Documentos do MongoDB, com as regras de estado nos próprios métodos (`Curriculum.closeEnrollment`, `Offering.hasVacancy`, `Enrollment.cancel`...), e os repositórios que leem e gravam no banco. |
| Apoio | `dto`, `security`, `config`, `exception` | Objetos de entrada e saída da API, login com JWT, configurações (CORS, relógio, Swagger, carga inicial) e o tratamento de erros. |

**Front-end** (a View): as páginas (`pages`) usam componentes reutilizáveis (`components`) e nunca chamam a API direto: todas as requisições passam por `services`, que lê o endereço da API em `config`. A sessão do usuário fica em `contexts` e é lida pelos `hooks`.

### Diagrama de Classes

<img src="./docs/uml/v2/classes.png" alt="Diagrama de classes" width="800px">

Fonte em PlantUML: [`docs/uml/v2/classes.puml`](./docs/uml/v2/classes.puml).

### Modelagem no MongoDB: embutir × referenciar

| Decisão | Onde | Por quê |
| --- | --- | --- |
| **Embutir** | `EnrollmentPeriod` e `Offering` dentro do documento de `Curriculum` | São parte do semestre (composição no diagrama): só existem dentro dele, são poucos e são sempre lidos juntos. Fica um documento por semestre. |
| **Referenciar por id** | `Enrollment` em uma coleção própria, guardando `studentId`, `curriculumId` e `disciplineId` | Matrículas crescem sem limite e são consultadas por aluno e por disciplina. Embutir no currículo ou no aluno deixaria o documento enorme. |
| **Referenciar por id** | `Discipline.courseId`, `Student.courseId`, `Offering.professorId`, `BillingNotification.studentId` | O service busca explicitamente o que precisa; nada de consulta escondida (`@DBRef` não é usado). |
| **Uma coleção por perfil** | `students`, `professors` e `secretaries`, todos herdando de `User` | Espelha a herança do diagrama e cada repositório devolve só o seu tipo. O login procura o usuário nas três coleções. |

### Versões dos modelos

Os diagramas são versionados em [`docs/uml`](./docs/uml): a **v1** é o modelo inicial, feito antes do código, e a **v2** foi refeita a partir do código final. O que mudou de uma versão para outra, e por quê, está em [`docs/uml/README.md`](./docs/uml/README.md).

---

## 🔧 Instalação e Execução

### Pré-requisitos

* **Java JDK 25**
* **Node.js 24** (versão indicada em `frontend/.nvmrc`) e npm
* **Conta no MongoDB Atlas** com um cluster (o gratuito M0 basta)
* Maven não precisa ser instalado: o projeto usa o Maven Wrapper (`./mvnw`)

### 💾 MongoDB Atlas

1. Em **Database Access**, crie um usuário para a aplicação (por exemplo, `enrollment-app`) com uma senha sem caracteres especiais.
2. Em **Network Access**, clique em **Add Current IP Address**. Se o seu IP mudar, adicione o novo.
3. Em **Connect › Drivers › Java**, copie a connection string. O banco `enrollment` é criado sozinho no primeiro uso.

### 🔑 Variáveis de Ambiente

Copie `backend/.env.example` para `backend/.env` e preencha os valores. O Spring lê esse arquivo sozinho (`spring.config.import`).

| Variável | Descrição | Exemplo |
| :--- | :--- | :--- |
| `MONGODB_URI` | Connection string do Atlas. O `serverSelectionTimeoutMS` faz o back-end desistir em 5 s se o banco não responder. | `mongodb+srv://enrollment-app:SENHA@cluster0.xxxxx.mongodb.net/?serverSelectionTimeoutMS=5000` |
| `MONGODB_DATABASE` | Nome do banco (padrão `enrollment`). | `enrollment` |
| `JWT_SECRET` | Chave de assinatura dos tokens. Gere com `openssl rand -base64 32`. | — |
| `JWT_EXPIRATION_MINUTES` | Validade do token (padrão 120). | `120` |
| `CORS_ALLOWED_ORIGINS` | Origens do front-end, separadas por vírgula (padrão `http://localhost:5173`). | `http://localhost:5173` |
| `SEED_SECRETARY_PASSWORD` | Senha da conta `secretaria`, criada na primeira execução. | — |
| `SEED_DEMO_DATA` | `true` cria os dados de demonstração (padrão `false`). | `true` |
| `SEED_DEMO_PASSWORD` | Senha dos professores e alunos de demonstração. | — |

O front-end funciona sem `.env`. Para apontar para outra API, copie `frontend/.env.example` para `frontend/.env` e defina `VITE_API_URL` (padrão `http://localhost:8080`).

### 📦 Instalação de Dependências

```bash
git clone https://github.com/joaom-abreu/enrollment-system.git
cd enrollment-system/frontend
npm install
```

As dependências do back-end são baixadas pelo Maven Wrapper na primeira execução.

### ⚡ Como Executar a Aplicação

**Opção 1: tudo em um terminal**, com o `concurrently`:

```bash
cd frontend
npm run dev:all
```

**Opção 2: dois terminais.**

Terminal 1, back-end:

```bash
cd backend
./mvnw spring-boot:run
```

Terminal 2, front-end:

```bash
cd frontend
npm run dev
```

| Endereço | O que é |
| --- | --- |
| http://localhost:5173 | Aplicação web |
| http://localhost:8080/api/status | Status do back-end e do MongoDB |
| http://localhost:8080/swagger-ui.html | Documentação da API (Swagger) |

---

## 👥 Contas de Demonstração

Com `SEED_DEMO_DATA=true`, a primeira execução cria os dados abaixo (só o que ainda não existe). Todos os nomes são fictícios.

| Perfil | Usuários | Senha |
| --- | --- | --- |
| Secretaria | `secretaria` | valor de `SEED_SECRETARY_PASSWORD` |
| Professor | `prof.ana`, `prof.bruno`, `prof.carla` | valor de `SEED_DEMO_PASSWORD` |
| Aluno | `aluno.maria`, `aluno.pedro`, `aluno.julia`, `aluno.lucas`, `aluno.sofia` | valor de `SEED_DEMO_PASSWORD` |

Também são criados os cursos "Engenharia de Software" e "Ciência da Computação", 8 disciplinas de Engenharia de Software (`ES-101` a `ES-302`) e o currículo do próximo semestre, com o período de matrículas aberto de hoje até daqui a 14 dias e as 8 disciplinas ofertadas, divididas entre os 3 professores.

---

## 🚀 Deploy

O projeto não tem deploy: ele roda localmente, como descrito em [Instalação e Execução](#-instalação-e-execução), e acessa o banco no MongoDB Atlas.

---

## 📂 Estrutura de Pastas

```
.
├── .github/workflows/ci.yml       # CI: testes do back-end, lint e build do front-end
├── README.md
├── LICENSE
├── docs/
│   ├── assets/                    # logo e foto do autor
│   ├── screenshots/               # prints usados na seção Demonstração
│   └── uml/                       # diagramas por versão (v1, v2) e histórico de mudanças
├── backend/                       # API REST em Spring Boot
│   ├── .env.example               # variáveis de ambiente, sem valores reais
│   ├── pom.xml
│   └── src/
│       ├── main/java/dev/joaomario/enrollment/
│       │   ├── config/            # CORS, Clock, Swagger e carga inicial (DataSeeder)
│       │   ├── controller/        # endpoints REST
│       │   ├── dto/               # records de entrada e saída, por assunto
│       │   ├── exception/         # GlobalExceptionHandler, ErrorResponse e exceções
│       │   ├── model/             # documentos do MongoDB, classes embutidas e enums
│       │   ├── repository/        # interfaces MongoRepository
│       │   ├── security/          # Spring Security, JWT e usuário logado
│       │   └── service/           # regras de negócio e notificação de cobranças
│       ├── main/resources/application.properties
│       └── test/java/dev/joaomario/enrollment/   # testes sem banco
└── frontend/                      # aplicação React + Vite
    ├── .env.example
    ├── .nvmrc
    ├── package.json
    ├── vite.config.js
    └── src/
        ├── App.jsx                # tabela de rotas
        ├── main.jsx
        ├── components/            # Layout, ProtectedRoute, StatusBadge, formulários...
        ├── config/                # endereço da API
        ├── constants/             # rótulos de perfis e status
        ├── contexts/              # sessão do usuário (AuthContext)
        ├── hooks/                 # useAuth
        ├── pages/                 # uma página por tela
        ├── services/              # httpClient e um service por recurso da API
        ├── styles/                # tokens.css e global.css
        └── utils/                 # formatação de datas
```

---

## 🎥 Demonstração

| Login | Matrícula do aluno |
| :---: | :---: |
| <img src="./docs/screenshots/01-login.png" alt="Tela de login" width="400px"> | <img src="./docs/screenshots/02-matricula-aluno.png" alt="Tela de matrícula do aluno com contadores e botões" width="400px"> |
| **Minhas matrículas depois do encerramento** | **Currículo com ofertas** |
| <img src="./docs/screenshots/03-minhas-matriculas.png" alt="Matrículas confirmadas e canceladas depois do encerramento" width="400px"> | <img src="./docs/screenshots/04-curriculo-ofertas.png" alt="Currículo do semestre com período, ofertas e matriculados" width="400px"> |
| **Encerramento do período** | **Turma do professor** |
| <img src="./docs/screenshots/05-encerramento.png" alt="Resumo do encerramento com disciplinas ativas e canceladas" width="400px"> | <img src="./docs/screenshots/06-turma-professor.png" alt="Lista de alunos de uma turma do professor" width="400px"> |
| **Cobranças** | **Swagger** |
| <img src="./docs/screenshots/07-cobrancas.png" alt="Notificações enviadas ao sistema de cobranças" width="400px"> | <img src="./docs/screenshots/08-swagger.png" alt="Documentação da API no Swagger" width="400px"> |

---

## 🔌 Endpoints da API

Base: `http://localhost:8080`. Todos os erros saem no mesmo formato JSON (`status`, `error`, `message`, `path`, `timestamp` e `fieldErrors`).

| Método | Rota | Quem | O que faz |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | público | Login; devolve o token e o usuário |
| GET | `/api/auth/me` | logado | Usuário logado |
| GET | `/api/status` | público | Status do back-end e do MongoDB |
| GET | `/api/courses` | logado | Lista os cursos com o número de disciplinas |
| POST / PUT / DELETE | `/api/courses`, `/api/courses/{id}` | secretaria | Cria, edita e exclui curso |
| GET | `/api/disciplines?courseId=` | logado | Lista as disciplinas, com filtro opcional por curso |
| POST / PUT / DELETE | `/api/disciplines`, `/api/disciplines/{id}` | secretaria | Cria, edita e exclui disciplina |
| GET / POST | `/api/professors` | secretaria | Lista e cria professores |
| PUT / DELETE | `/api/professors/{id}` | secretaria | Edita e exclui professor |
| GET | `/api/professors/me/offerings` | professor | Turmas do professor logado |
| GET | `/api/students?search=` | secretaria | Lista alunos, com busca por nome ou número de matrícula |
| POST / PUT / DELETE | `/api/students`, `/api/students/{id}` | secretaria | Cria, edita e exclui aluno |
| GET | `/api/curricula` | logado | Lista os currículos, do semestre mais novo ao mais antigo |
| GET | `/api/curricula/current` | logado | Currículo com período aberto hoje (ou o mais novo) |
| GET | `/api/curricula/{id}` | logado | Currículo com período e ofertas |
| POST | `/api/curricula` | secretaria | Cria o currículo de um semestre |
| PUT | `/api/curricula/{id}/period` | secretaria | Muda as datas do período |
| POST | `/api/curricula/{id}/offerings` | secretaria | Adiciona uma oferta |
| DELETE | `/api/curricula/{id}/offerings/{disciplineId}` | secretaria | Remove uma oferta |
| POST | `/api/curricula/{id}/close` | secretaria | Encerra o período de matrículas |
| GET | `/api/curricula/{id}/offerings/{disciplineId}/students` | professor da oferta ou secretaria | Alunos matriculados na turma |
| POST | `/api/enrollments` | aluno | Matricula o aluno logado |
| GET | `/api/enrollments/me?curriculumId=` | aluno | Matrículas do aluno logado |
| PATCH | `/api/enrollments/{id}/cancel` | aluno dono | Cancela a matrícula |
| GET | `/api/billing-notifications` | secretaria | Notificações enviadas ao sistema de cobranças |

A documentação completa, com os formatos de entrada e saída, está no Swagger (`/swagger-ui.html`).

---

## 🧪 Testes

### Como rodar

```bash
cd backend
./mvnw test          # 143 testes do back-end

cd ../frontend
npm run lint
npm run build
```

Os testes não usam banco: os services são testados com **JUnit 5 + Mockito** e os controllers com **MockMvc em modo standalone**. A data de hoje vem de um `Clock` fixo, então as regras de período são testadas em qualquer dia. O GitHub Actions roda os mesmos comandos a cada push.

### O que cobrem

| Área | Classes de teste | Exemplos do que verificam |
| --- | --- | --- |
| Regras do modelo | `CurriculumTest`, `EnrollmentPeriodTest`, `OfferingTest`, `EnrollmentTest` | Status do período nas quatro situações (inclusive com o fuso de São Paulo), oferta repetida, semestre encerrado só leitura, regra dos 3 alunos, vaga até 60 |
| Matrículas | `EnrollmentServiceTest` | 5ª obrigatória e 3ª optativa recusadas, mesma disciplina duas vezes, 61º aluno, período fechado, cancelar matrícula de outro aluno (403), vaga liberada após cancelamento, lista de alunos por perfil |
| Currículo e encerramento | `CurriculumServiceTest` | Semestre repetido, currículo atual, oferta com matrícula ativa, encerramento antes do início e repetido, confirmação e cancelamento das matrículas, notificação final |
| Cobranças | `BillingNotifierTest` | Lista e créditos certos após matrícula, cancelamento e encerramento |
| Cadastros | `CourseServiceTest`, `DisciplineServiceTest`, `ProfessorServiceTest`, `StudentServiceTest` | Duplicados, código em maiúsculas, curso inexistente, exclusões bloqueadas, senha em branco mantendo a antiga, nenhuma resposta com senha |
| Segurança e login | `JwtServiceTest`, `AuthServiceTest`, `UserServiceTest` | Token válido, adulterado e expirado; senha certa, errada e usuário inexistente; busca nas três coleções |
| API e erros | `GlobalExceptionHandlerTest`, `CourseControllerTest`, `CurriculumControllerTest`, `StatusControllerTest` | Formato de erro para 400, 401, 403, 404, 409, 500 e 503; validação com `fieldErrors` |
| Carga inicial | `DataSeederTest` | Secretaria com senha em hash, dados de demonstração criados uma única vez |

---

## 💡 Interpretações e Limitações

### Interpretações do enunciado

- **"4 disciplinas como 1ª opção" e "2 alternativas"** viraram **obrigatórias** (até 4) e **optativas** (até 2). O aluno pode cursar as 6 ao mesmo tempo.
- **Encerramento do período:** é feito pela secretaria, com um botão, a partir da data de início. Encerrar antes da data de fim antecipa o fim. Foi escolhido em vez de um agendamento automático por ser mais fácil de demonstrar.
- **Sistema de cobranças:** é externo ao sistema e foi simulado. Cada notificação vira um documento na coleção `billing_notifications` e uma linha no log do back-end, e a secretaria consulta tudo na tela Cobranças.
- **Conteúdo da notificação:** leva sempre a lista atual de disciplinas ativas do aluno no semestre, com o total de créditos. No encerramento, cada aluno recebe uma notificação final só com as disciplinas confirmadas, mesmo que a lista fique vazia.

### Limitações conhecidas

- Dois alunos pegando a última vaga no mesmo instante podem passar de 60, porque a contagem e a gravação não acontecem numa operação só. A correção seria um contador na oferta com atualização condicional atômica ou uma transação do MongoDB, que ficaram fora do protótipo.
- O sistema de cobranças é simulado.
- Não há recuperação de senha: a secretaria redefine a senha na edição do aluno ou do professor.
- O back-end não sobe se o MongoDB Atlas estiver inacessível, porque cria os índices únicos na inicialização. Se o banco cair com o back-end já no ar, a tela de login mostra o aviso de banco indisponível.
- Não há exclusão de currículo: um semestre criado fica no histórico.

---

## 🔗 Documentações Utilizadas

* 📖 [Spring Boot](https://docs.spring.io/spring-boot/index.html)
* 📖 [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* 📖 [Spring Security](https://docs.spring.io/spring-security/reference/)
* 📖 [JJWT](https://github.com/jwtk/jjwt)
* 📖 [springdoc-openapi](https://springdoc.org/)
* 📖 [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
* 📖 [React](https://react.dev/reference/react)
* 📖 [React Router](https://reactrouter.com/)
* 📖 [Vite](https://vite.dev/config/)
* 📖 [PlantUML](https://plantuml.com/)
* 📖 [GitHub Actions](https://docs.github.com/actions)
* 📖 [Template de README do Prof. Dr. João Paulo Aramuni](https://github.com/joaopauloaramuni/desenvolvimento-e-integracao-de-aplicacoes-web/blob/main/TEMPLATES/template_README.md)

---

## 👤 Autor

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
| --- | :---: | :---: | :---: | :---: |
| João Mário Abreu | <img src="./docs/assets/photo.webp" alt="Foto de João Mário Abreu" width="70px"> | <a href="https://github.com/joaom-abreu"><img src="https://joaopauloaramuni.github.io/image/github6.png" alt="GitHub" width="50px" height="50px"></a> | <a href="https://www.linkedin.com/in/joao-mario-abreu"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" alt="LinkedIn" width="50px" height="50px"></a> | <a href="mailto:abreujoaomr@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" alt="Gmail" width="50px" height="50px"></a> |

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](./LICENSE)**.
