# Modelos UML

Os diagramas são escritos em PlantUML (`.puml`) e ficam ao lado da imagem gerada (`.png`). Cada versão do modelo é uma pasta (`v1`, `v2`...) com os três diagramas. Uma versão publicada não é editada: cada mudança vira uma pasta nova, registrada abaixo.

Para gerar as imagens de uma versão:

```bash
plantuml -tpng docs/uml/vN/*.puml   # troque vN pela versão, por exemplo v2
```

## Versões

| Versão | Data | O que contém |
| --- | --- | --- |
| [v1](./v1) | 02/12/2026 | Modelo inicial, feito antes do código: [casos de uso](./v1/casos-de-uso.png), [classes](./v1/classes.png) e [pacotes](./v1/pacotes.png). |
| [v2](./v2) | 02/12/2026 | Modelo alinhado ao código final do protótipo: [casos de uso](./v2/casos-de-uso.png), [classes](./v2/classes.png) e [pacotes](./v2/pacotes.png). |

## O que mudou e por quê

### v1 → v2

A v2 foi refeita a partir do código pronto, lendo as classes de `model/` e os `import` entre pacotes.

- **Casos de uso:** nenhuma mudança. Os 15 casos de uso da v1 foram implementados como foram modelados, inclusive o `<<include>>` de "Notificar sistema de cobranças" em matrícula, cancelamento e encerramento.
- **Classes:** nenhum atributo, método público, enum ou associação mudou. Todos os métodos de regra que nasceram como stub foram implementados com a mesma assinatura. A nota do diagrama agora diz tudo o que fica de fora (getters, setters, construtores, constantes de mensagem e os métodos privados `requireValidRange`, `requireActive` e `requireNotClosed`) e que as regras de estado lançam `BusinessRuleException` (409) ou `NotFoundException` (404).
- **Pacotes:** três dependências novas, que apareceram durante a implementação:
  - `model → exception`: as regras ficam nos métodos do próprio modelo (por exemplo, `Curriculum.addOffering` recusa disciplina repetida) e avisam o erro lançando a exceção de regra de negócio, que o `GlobalExceptionHandler` transforma em 409.
  - `security → model`: o `JwtService` gera o token a partir de um `User`, e o `CurrentUserProvider` devolve o `User` logado.
  - `contexts → constants` (front-end): o `AuthProvider` usa os perfis de `constants/roles.js` para saber se o usuário é aluno, professor ou secretaria.

## Casos de uso → histórias de usuário

As histórias completas estão na seção [Histórias de Usuário](../../README.md#-histórias-de-usuário) do README.

| Caso de uso | Ator | Histórias |
| --- | --- | --- |
| Fazer login | Usuário (Aluno, Professor e Secretaria) | HU01 |
| Gerenciar cursos | Secretaria | HU02 |
| Gerenciar disciplinas | Secretaria | HU03 |
| Gerenciar professores | Secretaria | HU04 |
| Gerenciar alunos | Secretaria | HU05 |
| Gerar currículo do semestre | Secretaria | HU06 |
| Definir período de matrículas | Secretaria | HU07 |
| Consultar currículo do semestre | Aluno | HU08 |
| Matricular-se em disciplina | Aluno | HU09, HU10 |
| Cancelar matrícula | Aluno | HU11 |
| Consultar minhas matrículas | Aluno | HU12 |
| Notificar sistema de cobranças | Sistema de Cobranças | HU13 |
| Encerrar período de matrículas | Secretaria | HU14 |
| Consultar alunos matriculados | Professor e Secretaria | HU15 |
| Consultar cobranças enviadas | Secretaria | HU16 |
