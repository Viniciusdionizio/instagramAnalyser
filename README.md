  # Instagram Analyser 📊

Aplicação desktop desenvolvida em Java para analisar arquivos de dados exportados do Instagram (`.json` ou `.html`) e identificar rapidamente quais contas você segue, mas não te seguem de volta.

---

## 🚀 Funcionalidades

* **Identificação de Não-Seguidores:** Compara as listas e gera a relação de quem não retribui o follow.
* **Processamento Eficiente:** Leitura otimizada linha por linha com `BufferedReader` e filtragem via Expressões Regulares (Regex).
* **Preservação de Ordem:** Utilização de `LinkedHashSet` para manter a ordenação cronológica original dos dados do Instagram.
* **Interface Gráfica:** Seleção simples de arquivos e visualização por meio da biblioteca **Java Swing**.

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Descrição |
| :--- | :--- |
| **Java** | Linguagem principal do projeto |
| **Java Swing** | Construção da interface gráfica (GUI) |
| **Java Regex** | Extração de usernames através de `Pattern` e `Matcher` |
| **Java Collections** | Manipulação e comparação de conjuntos com `LinkedHashSet` |

---

## 📋 Como Baixar seus Dados do Instagram

1. Acesse **Configurações e Privacidade** no Instagram.
2. Vá até a **Central de Contas** > **Suas informações e permissões**.
3. Clique em **Baixar suas informações**.
4. Solicite o download dos dados de **Seguidores e Seguindo** no formato **JSON** ou **HTML**.

---

## 💻 Como Executar o Projeto

### Pré-requisitos
* **JDK (Java Development Kit)** instalado (versão 17 ou superior recomendada).

### Passo a Passo

1. **Clone o repositório:**
   ```bash
   git clone [https://github.com/seu-usuario/InstagramAnalyzer.git](https://github.com/seu-usuario/InstagramAnalyzer.git)
