# 🎓 Sistema de Matrículas

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Sistema web de <b>matrículas de uma universidade</b>. A secretaria cadastra cursos, disciplinas, professores e alunos, gera o <i>currículo de cada semestre</i> e define o <i>período de matrículas</i>. Durante o período, o aluno se matricula em até <b>4 disciplinas obrigatórias</b> e <b>2 optativas</b> e pode cancelar matrículas; cada mudança é enviada ao <b>sistema de cobranças</b>. Ao fim do período, só as disciplinas com pelo menos 3 alunos continuam ativas. Back-end em <b>Spring Boot</b>, front-end em <b>React + Vite</b> e banco no <b>MongoDB Atlas</b>, seguindo a arquitetura <b>MVC</b>.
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

![Status](https://img.shields.io/badge/Status-em_construção-1F4E79) [![Licença](https://img.shields.io/github/license/joaom-abreu/enrollment-system)](#-licença)

Etapa atual: **Modelo de Análise** (diagrama de casos de uso e histórias de usuário).

---

## 📚 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Previstas](#-funcionalidades-previstas)
- [Diagrama de Casos de Uso](#-diagrama-de-casos-de-uso)
- [Regras de Negócio](#-regras-de-negócio)
- [Histórias de Usuário](#-histórias-de-usuário)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Instalação e Execução](#-instalação-e-execução)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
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

## ✨ Funcionalidades Previstas

- 🔐 **Login com usuário e senha** para alunos, professores e secretaria, com acesso de acordo com o perfil.
- 🗂️ **Cadastros da secretaria:** cursos, disciplinas, professores e alunos.
- 📅 **Currículo do semestre:** disciplinas ofertadas, cada uma com um professor, e o período de matrículas.
- 📝 **Matrícula do aluno:** até 4 disciplinas obrigatórias e 2 optativas, com no máximo 60 alunos por disciplina.
- ❌ **Cancelamento de matrícula** enquanto o período estiver aberto.
- ✅ **Encerramento do período:** disciplinas com 3 ou mais alunos ficam ativas; as outras são canceladas.
- 💳 **Notificação ao sistema de cobranças** a cada matrícula, cancelamento e encerramento.
- 👨‍🏫 **Turmas do professor:** lista de alunos matriculados em cada disciplina.

---

## 🎯 Diagrama de Casos de Uso

<img src="./docs/uml/v1/casos-de-uso.png" alt="Diagrama de casos de uso v1" width="800px">

Fonte em PlantUML: [`docs/uml/v1/casos-de-uso.puml`](./docs/uml/v1/casos-de-uso.puml).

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
| RN13 | O professor só vê as próprias ofertas e a lista de alunos delas. A secretaria vê de todas. |
| RN14 | Não dá para excluir curso com disciplinas ou alunos, disciplina que está em algum currículo, professor com ofertas nem aluno com matrículas. |

> [!NOTE]
> **Interpretação do enunciado:** as "4 disciplinas como 1ª opção" são tratadas como **obrigatórias** e as "2 alternativas" como **optativas**. O aluno pode cursar as 6 ao mesmo tempo.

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
- Uma disciplina que está em algum currículo não pode ser excluída.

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
- A lista mostra nome, número de matrícula, curso, tipo e status de cada aluno, sem as matrículas canceladas.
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

Tecnologias previstas para o projeto:

### 💻 Front-end

* **Biblioteca:** React 19
* **Linguagem:** JavaScript
* **Estilização:** CSS Modules
* **Rotas:** React Router 7
* **Gerenciamento de Estado:** Context API
* **Build Tool:** Vite 8

### 🖥️ Back-end

* **Linguagem:** Java 25
* **Framework:** Spring Boot 4.2.0 (Maven)
* **Banco de Dados:** MongoDB Atlas
* **Acesso a dados:** Spring Data MongoDB
* **Autenticação:** Spring Security + JWT
* **Documentação da API:** Swagger (springdoc-openapi)

### ⚙️ Infraestrutura & Ferramentas

* **CI:** GitHub Actions
* **Diagramas:** PlantUML

---

## 🏗 Arquitetura

O sistema segue a arquitetura **MVC em camadas**, dividida em dois projetos no mesmo repositório: o front-end em React (a **View**) e o back-end em Spring Boot, que expõe uma API REST. Os dois conversam por HTTP com JSON, e só o back-end acessa o MongoDB Atlas.

### Diagrama de Pacotes

<img src="./docs/uml/v1/pacotes.png" alt="Diagrama de pacotes v1" width="800px">

Fonte em PlantUML: [`docs/uml/v1/pacotes.puml`](./docs/uml/v1/pacotes.puml).

**Back-end** (as dependências apontam do controller para o model):

| Camada | Pacotes | Papel |
| --- | --- | --- |
| Controller | `controller` | Recebe as requisições HTTP, valida os DTOs de entrada, chama um service e devolve um DTO. Não acessa o banco. |
| Service | `service` | Regras de negócio, checagem de perfil e de dono e conversão de documento para DTO. |
| Model | `model`, `repository` | Documentos do MongoDB, com as regras de estado nos próprios métodos, e os repositórios que leem e gravam no banco. |
| Apoio | `dto`, `security`, `config`, `exception` | Objetos de entrada e saída da API, login com JWT, configurações (CORS, relógio, carga inicial) e o tratamento de erros. |

**Front-end** (a View): as páginas (`pages`) usam componentes reutilizáveis (`components`) e nunca chamam a API direto: todas as requisições passam por `services`, que lê o endereço da API em `config`. A sessão do usuário fica em `contexts` e é lida pelos `hooks`.

O **Sistema de Cobranças** é externo e simulado: cada notificação é gravada no banco e escrita no log do back-end.

O histórico das versões dos diagramas e a ligação entre casos de uso e histórias estão em [`docs/uml/README.md`](./docs/uml/README.md).

### Diagrama de Classes

<img src="./docs/uml/v1/classes.png" alt="Diagrama de classes v1" width="800px">

Fonte em PlantUML: [`docs/uml/v1/classes.puml`](./docs/uml/v1/classes.puml).

- Cada classe com estereótipo (`<<students>>`, `<<curricula>>`...) é um documento do MongoDB salvo na coleção com esse nome.
- `User` é abstrata: aluno, professor e secretaria herdam os dados de login, e cada perfil fica na sua própria coleção.
- `EnrollmentPeriod` e `Offering` ficam embutidos no `Curriculum` (composição), porque só existem dentro do semestre.
- As outras associações são guardadas como id do documento (por exemplo, `Enrollment.studentId`).
- As regras de estado ficam nos métodos das próprias classes, como `Offering.hasVacancy` e `Enrollment.cancel`.

---

## 🔧 Instalação e Execução

🚧 Em construção.

---

## 📂 Estrutura de Pastas

🚧 Em construção.

---

## 🎥 Demonstração

🚧 Em construção.

---

## 🧪 Testes

🚧 Em construção.

---

## 👤 Autor

| 👤 Nome | 🖼️ Foto | :octocat: GitHub | 💼 LinkedIn | 📤 Gmail |
| --- | :---: | :---: | :---: | :---: |
| João Mário Abreu | <img src="./docs/assets/photo.webp" alt="Foto de João Mário Abreu" width="70px"> | <a href="https://github.com/joaom-abreu"><img src="https://joaopauloaramuni.github.io/image/github6.png" alt="GitHub" width="50px" height="50px"></a> | <a href="https://www.linkedin.com/in/joao-mario-abreu"><img src="https://joaopauloaramuni.github.io/image/linkedin2.png" alt="LinkedIn" width="50px" height="50px"></a> | <a href="mailto:abreujoaomr@gmail.com"><img src="https://joaopauloaramuni.github.io/image/gmail3.png" alt="Gmail" width="50px" height="50px"></a> |

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](./LICENSE)**.
