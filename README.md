# Instagram Analyser

Aplicação desktop em Java que analisa arquivos exportados do Instagram (`.json` ou `.html`) e identifica quem você segue mas não te segue de volta. Também guarda um histórico local em SQLite e mostra o que mudou desde a última análise.

## Funcionalidades

- Aceita os arquivos diretamente na janela por drag-and-drop; seletor de arquivos como alternativa.
- Lê `following.json`/`following.html` e `followers_1.json`/`followers.html` linha a linha com `BufferedReader`.
- Extrai usernames com regex e compilação única dos padrões.
- Preserva a ordem original do export com `LinkedHashSet`.
- Compara com a última análise salva e mostra:
  - novos seguidores;
  - quem deixou de seguir você;
  - quem você passou a seguir;
  - quem você deixou de seguir;
  - quem passou a seguir você de volta;
  - quem deixou de retribuir;
  - quem ainda não retribui.
- Busca por username e exportação da visão atual em `.csv` ou `.txt`.
- Histórico SQLite local com retenção de 50 snapshots.

## Como baixar seus dados do Instagram

1. Acesse **Configurações e privacidade**.
2. Vá em **Central de Contas > Suas informações e permissões**.
3. Clique em **Baixar suas informações**.
4. Solicite os dados de **Seguidores** e **Seguindo** em formato JSON ou HTML.

## Como executar

> Execute sempre de dentro da pasta `InstagramAnalyzer/`. O antigo protótipo da raiz, que abria uma janela vazia, foi removido.

Pré-requisito: JDK 17 ou superior. O projeto foi testado com JDK 21. O driver SQLite já está em `lib/`.

Forma mais simples:

```bash
cd ~/ProjetoInstagram/InstagramAnalyzer
./run.sh
```

O script compila o projeto e abre `InstagramAnalyzerMain`.

Se preferir fazer manualmente:

```bash
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java src/modelo/*.java src/modelo/historico/*.java src/ui/*.java
java -cp "bin:lib/*" InstagramAnalyzerMain
```

No Windows, use `;` no classpath:

```bat
java -cp "bin;lib/*" InstagramAnalyzerMain
```

No VS Code, abra a pasta `InstagramAnalyzer` e use o botão **Run** em `src/InstagramAnalyzerMain.java`; `.vscode/settings.json` já aponta `src`, `bin` e `lib/**/*.jar`.

## Como usar

1. Arraste os dois arquivos para qualquer ponto da janela, ou use os botões **Escolher...**.
2. A aplicação reconhece `following` e `followers` pelo nome do arquivo. Se não reconhecer, escolhe manualmente.
3. A análise acontece automaticamente quando os dois arquivos estão prontos.
4. Use as abas para ver cada categoria de mudança e o campo de busca para filtrar.
5. Clique em **Exportar visíveis** para salvar a lista filtrada em CSV ou TXT.

## Histórico

- Banco local: `~/.instagram-analyzer/history.db` (pasta criada automaticamente).
- São guardados apenas usernames normalizados, grafia original, data/hora e nomes dos arquivos; nunca o conteúdo bruto do export.
- A comparação é sempre feita com a última análise salva.
- Se nada mudou, nenhum snapshot novo é criado: apenas a data da última checagem é atualizada.
- Apenas os 50 snapshots mais recentes são mantidos.
- **Limpar histórico** apaga todos os snapshots após confirmação.

## Testes

O self-test usa arquivos temporários sintéticos e não depende de nenhuma biblioteca de teste:

```bash
javac -encoding UTF-8 -cp "lib/*" -d bin src/*.java src/modelo/*.java src/modelo/historico/*.java src/ui/*.java src/test/modelo/*.java src/test/ui/*.java
java -cp "bin:lib/*" modelo.AnalyserCheck
java -cp "bin:lib/*" ui.FileAssignmentCheck
```

## Estrutura

```text
src/modelo/              leitura, regex, análise, exportação
src/modelo/historico/    SQLite, snapshots e diff
src/ui/                  interface Swing, drag-and-drop e tabelas
src/test/modelo/         self-tests de modelo e histórico
src/test/ui/             self-tests de atribuição de arquivos
lib/                     driver SQLite JDBC
```
