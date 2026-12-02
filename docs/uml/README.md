# Modelos UML

Os diagramas são escritos em PlantUML (`.puml`) e ficam ao lado da imagem gerada (`.png`). Cada versão do modelo é uma pasta (`v1`, `v2`...) com os três diagramas. Uma versão publicada não é editada: cada mudança vira uma pasta nova, registrada abaixo.

Para gerar as imagens de uma versão:

```bash
plantuml -tpng docs/uml/v1/*.puml
```

## Versões

| Versão | Data | O que contém |
| --- | --- | --- |
| [v1](./v1) | 02/12/2026 | Modelo inicial, feito antes do código: [casos de uso](./v1/casos-de-uso.png), [classes](./v1/classes.png) e [pacotes](./v1/pacotes.png). |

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
