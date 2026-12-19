# Liftoff

[![CI](https://github.com/MCristoni/liftoff/actions/workflows/ci.yml/badge.svg)](https://github.com/MCristoni/liftoff/actions/workflows/ci.yml)

*Read in [English](README.md).*

O Liftoff é um app Android pequeno para acompanhar notícias sobre voos espaciais. Ele usa a [Spaceflight News API](https://api.spaceflightnewsapi.net/v4/docs/), que é gratuita, guarda o que já foi carregado para leitura offline e deixa salvar notícias para ler depois.

Fiz o projeto para mostrar como costumo montar um app Android quando a decisão é minha: build modularizado, camada de dados offline first, Compose do começo ao fim e testes suficientes para o build recusar passar com menos de 85% de cobertura. O app é pequeno de propósito, para o código caber numa leitura só.

<p>
  <img src="docs/screenshots/feed_dark.png" width="200" alt="Feed no tema escuro">
  <img src="docs/screenshots/article_dark.png" width="200" alt="Tela da notícia">
  <img src="docs/screenshots/saved_dark.png" width="200" alt="Notícias salvas">
  <img src="docs/screenshots/feed_light.png" width="200" alt="Feed no tema claro">
</p>

Os prints são gerados por um teste (`ReadmeScreenshotTest`) com Roborazzi. As manchetes são inventadas e as imagens são desenhadas pelo próprio teste, assim o repositório não carrega foto de ninguém.

## O que o app faz

O feed mostra as notícias mais recentes, atualiza puxando a lista para baixo e carrega as mais antigas conforme você rola. Ao abrir uma notícia aparecem o resumo, os autores e a data, com botões para compartilhar ou ler a matéria completa numa Custom Tab. Dá para salvar qualquer notícia pelo feed ou pela tela de detalhe, e a aba Salvos funciona sem internet. A interface está em inglês e português e segue o tema claro ou escuro do sistema.

## Como rodar

Precisa de JDK 17 ou mais novo e do Android SDK com a plataforma 37.1 (o Android Studio baixa no primeiro sync).

```
./gradlew installDebug             # compila e instala no aparelho ou emulador
./gradlew testDebugUnitTest        # todos os testes unitários e de UI, sem emulador
./gradlew koverVerifyMerged        # relatório de cobertura unificado, falha abaixo de 85%
./gradlew detekt ktlintCheck :app:lintDebug
./gradlew :app:recordRoborazziDebug   # gera de novo os prints do README
```

## Arquitetura

```
:app                     MainActivity, NavHost, Application do Hilt
:feature:feed            últimas notícias
:feature:article         detalhe da notícia
:feature:bookmarks       notícias salvas
:core:data               repositórios (a única coisa que as features enxergam)
:core:network            API do Retrofit e DTOs
:core:database           banco Room, entidades e DAOs
:core:designsystem       tema e composables compartilhados
:core:model              modelo em Kotlin puro, sem dependência de Android
:core:testing            fakes, dados de exemplo e regras de teste
build-logic              convention plugins usados por todos os módulos
```

As features só conhecem as interfaces dos repositórios em `:core:data` e nunca dependem umas das outras. O módulo `:app` é o único que conhece todas as telas, então é ele que monta o grafo de navegação. Cada feature expõe uma rota tipada (`@Serializable`) e uma extensão de `NavGraphBuilder`, e a ligação em `LiftoffApp` fica em poucas linhas.

Toda tela tem dois composables. O público pega o ViewModel pelo Hilt e coleta o estado com `collectAsStateWithLifecycle`. O interno recebe só estado e callbacks, e é ele que os testes e previews usam, sem precisar de Hilt nem de ViewModel de verdade.

### Offline first

O Room é a fonte única da verdade. As telas observam flows do banco e o repositório só grava no banco o que vem da rede, então uma requisição que falha nunca esvazia a tela. Se a atualização falha e já existem notícias em cache, aparece um snackbar e a pessoa continua lendo. Sem nada em cache, a tela mostra o erro com um botão para tentar de novo.

Os favoritos ficam numa tabela própria e a consulta do feed faz join com ela. A atualização troca o feed dentro de uma transação só (`ArticleDao.replaceFeed`), então a lista nunca pisca vazia. Cada notícia tem uma flag `in_feed`, o que permite que uma notícia salva continue existindo depois de sair das últimas. As que não estão no feed nem salvas são apagadas na atualização seguinte.

### Paginação por data em vez de offset

Notícia nova chega o tempo todo no topo do feed. Com paginação por offset, cada notícia nova desloca as páginas e aparecem itens repetidos ou buracos. O repositório pede as notícias mais antigas que a última que ele já tem (`published_at_lt`), e as páginas ficam estáveis não importa o que foi publicado nesse meio tempo.

Não usei Paging 3 aqui. O feed é curto, e um "carregar mais" manual deixa o repositório simples de ler e de testar. Numa tela com milhares de linhas eu passaria para o Paging com `RemoteMediator`.

### Decisões menores

- O `ArticleViewModel` recebe o id da notícia por assisted injection em vez de ler o `SavedStateHandle`. Assim ele não sabe nada de navegação e nos testes é criado com um construtor comum.
- Um `java.time.Clock` é injetado e chega ao Compose pelo `LocalClock`. Datas relativas como "25 minutos atrás" ficam determinísticas nos testes e nos prints.
- O Coil usa o mesmo `OkHttpClient` do Retrofit, então imagens e chamadas da API dividem o pool de conexões.
- Os ícones são vector drawables tirados do Material Symbols em vez do artefato `material-icons-extended`, que é grande e deixa o build mais lento.
- A configuração comum do build fica em convention plugins dentro de `build-logic`, e todas as versões vêm de `gradle/libs.versions.toml`.

## Testes

São uns 65 testes e todos rodam na JVM, então o CI não precisa de emulador.

- Os ViewModels são testados com MockK e Turbine, incluindo estados de carregamento e novas tentativas.
- Os DAOs e o repositório rodam contra um Room em memória no Robolectric, com a fonte de dados de rede mockada.
- A camada do Retrofit é testada com MockWebServer e um JSON no mesmo formato da API real, com os campos extras.
- Cada tela tem testes de UI em Compose para os seus estados (carregando, conteúdo, vazio, erro, rodapé da paginação) e para os callbacks.
- O `LiftoffAppTest` abre a `MainActivity` de verdade com Hilt, troca a camada de dados via `@TestInstallIn` e navega pelo app abrindo notícias, salvando e trocando de aba.

O Kover junta a cobertura de todos os módulos num relatório só, e o `koverVerifyMerged` derruba o build abaixo de 85% das linhas. Código gerado por Hilt, Room e Compose, além dos módulos do Hilt, fica de fora. Hoje a cobertura de linhas está perto de 98%.

## Qualidade e CI

O Detekt roda no repositório inteiro com uma configuração que só lista onde eu fujo do padrão. O ktlint usa o estilo do Android Studio e o Android Lint verifica o app junto com os módulos. O workflow do GitHub Actions roda análise estática, testes e a verificação de cobertura a cada push e pull request, escreve os números de cobertura no resumo do job e publica um APK de debug.

## Stack

Kotlin 2.4, Jetpack Compose com Material 3, Navigation Compose, Hilt, Coroutines e Flow, Retrofit, OkHttp, kotlinx.serialization, Room, Coil 3, JUnit 4, MockK, Turbine, Robolectric, Roborazzi, Kover, Detekt e ktlint. Build com AGP 9.5 e Gradle 9.9.

## Licença

MIT. O conteúdo das notícias pertence aos veículos originais e é fornecido pela Spaceflight News API.
