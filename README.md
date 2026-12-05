# TechLaudo — Sistema de Gestão de Assistência Técnica de Informática

## 📌 Status do Projeto
🚧 **Em desenvolvimento**

---

## 🎯 Objetivo do Software
O **TechLaudo** é uma aplicação desktop desenvolvida para informatizar e agilizar a rotina operacional de assistências técnicas de informática. O sistema centraliza o cadastro de clientes, o mapeamento técnico dos equipamentos de hardware (notebooks, desktops e servidores) e o controle completo do ciclo de vida das Ordens de Serviço (OS), desde a entrada na recepção até a conclusão do atendimento na bancada.

---

## 🛠️ Tecnologias Aplicadas
* **Linguagem de Programação:** Java (JDK)
* **Interface Gráfica (GUI):** Java Swing
* **Banco de Dados Relacional:** MySQL & MySQL Workbench
* **Persistência de Dados:** JDBC (`mysql-connector-j`) com padrão DAO
* **Ambiente de Desenvolvimento (IDE):** Apache NetBeans
* **Prototipação e UX/UI:** Figma
* **Versionamento de Código:** Git e GitHub

---

## ⚙️ Funcionalidades do Sistema (Requisitos)

### Requisitos Funcionais
* **RF01 — Painel de Controle (Dashboard):** Exibição consolidada de indicadores em tempo real (total de clientes cadastrados, OS em análise e OS concluídas), atalhos rápidos e listagem das últimas Ordens de Serviço.
* **RF02 — Gerenciamento de Clientes:** Cadastro, consulta com filtro por nome ou telefone, edição e exclusão de clientes (com bloqueio de exclusão caso existam equipamentos vinculados).
* **RF03 — Gerenciamento de Equipamentos:** Cadastro, busca, atualização e exclusão de equipamentos de hardware (tipo, processador, placa-mãe e memória RAM) vinculados a um cliente proprietário.
* **RF04 — Gestão de Ordens de Serviço (OS):** Abertura de atendimentos vinculados ao equipamento/cliente, atualização de status (*Em Análise*, *Em Andamento* e *Concluído*), filtragem rápida por situação e emissão de resumo técnico da OS.
* **RF05 — Persistência em Banco de Dados:** Armazenamento e recuperação definitiva dos registros via integração Java + MySQL.

### Requisitos Não Funcionais
* **RNF01 — Usabilidade e Consistência Visual:** Interface desktop (`1280x720 px`) com menu lateral fixo e padrão uniforme entre formulários e tabelas.
* **RNF02 — Acessibilidade (WCAG):** Alto contraste entre texto e fundo, etiquetas de status com redundância entre cor e texto, rótulos fixos nos campos e navegação via teclado (`Tab`, `Enter` e `Esc`).

---

## 👩‍💻 Time de Desenvolvedores
* **Soneli Verônica Martins de Freitas** — Análise, Prototipação UX/UI, Banco de Dados e Desenvolvimento Java