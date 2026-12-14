# U-Transit Covilhã

Plataforma móvel de mobilidade urbana e reportes comunitários para a Covilhã. Projeto coletivo da unidade curricular **Programação de Dispositivos Móveis** (Universidade da Beira Interior, 2026/27).

A aplicação Android tem duas áreas:

- **Frontoffice (passageiros):** mapa com linhas, paragens, posição estimada dos autocarros e reportes ativos; tempos de chegada; pesquisa de paragens; envio de reportes de ocorrências; carteira de U-Points com troca por recompensas; perfil.
- **Backoffice (Câmara Municipal):** indicadores por período, tendência de falhas e elogios, mapa de calor por paragem e hora do dia, e estatísticas de U-Points atribuídos e descontados.

| | |
|---|---|
| **Grupo** | Filipe Fernandes (55092) · Luíz Espinola (54029) · Rodrigo Pinheiro (53991) |
| **Docente** | Doutor Paulo André Pais Fazendeiro |
| **Versão** | 1.0 (`versionCode 1`) |
| **Relatório** | `RelatorioProjetoPdm.pdf` |

---

## Índice

1. [Requisitos](#1-requisitos)
2. [Dependências e versões](#2-dependências-e-versões)
3. [Instalação e execução](#3-instalação-e-execução)
4. [Configuração do backend (Supabase)](#4-configuração-do-backend-supabase)
5. [Acesso aos dados e contas de teste](#5-acesso-aos-dados-e-contas-de-teste)
6. [Testes](#6-testes)
7. [Estrutura do projeto](#7-estrutura-do-projeto)
8. [Limitações conhecidas](#8-limitações-conhecidas)
9. [Uso de ferramentas de IA e fontes externas](#9-uso-de-ferramentas-de-ia-e-fontes-externas)

---

## 1. Requisitos

| Ferramenta | Versão |
|---|---|
| Android Studio | versão recente com suporte para AGP 9.4 |
| JDK | o do Android Studio (JetBrains Runtime); o *daemon* do Gradle usa a *toolchain* Java 25, descarregada automaticamente |
| Android SDK | **compileSdk 37**, **targetSdk 37**, **minSdk 29** (Android 10) |
| Dispositivo | emulador ou telemóvel com **Android 10 ou superior** |
| Internet | **necessária**: autenticação, reportes, carteira, Backoffice e o mapa base vêm de serviços online (linhas, paragens e horários ficam em cache depois da primeira abertura) |

O projeto foi testado no emulador **Medium Phone** do Android Studio (6,4", 1080 × 2400, API 36).

## 2. Dependências e versões

Todas as dependências são descarregadas pelo Gradle na primeira sincronização. Não é preciso instalar nada à mão.

| Componente | Versão | Uso |
|---|---|---|
| Gradle (*wrapper*) | 9.6.0 | build |
| Android Gradle Plugin | 9.4.1 | build |
| Java (código-fonte) | 11 | `sourceCompatibility` / `targetCompatibility` |
| AndroidX AppCompat | 1.8.0 | compatibilidade entre versões |
| Material Components | 1.14.0 | componentes de interface (Material 3) |
| AndroidX Activity KTX | 1.13.0 | *edge-to-edge* e Activities |
| ConstraintLayout | 2.2.2 | layouts |
| Retrofit + converter-gson | 2.11.0 | API REST e funções RPC do Supabase |
| OkHttp + logging-interceptor | 4.12.0 | HTTP, token de sessão nos pedidos |
| MapLibre Android SDK | 11.8.0 | mapa interativo (estilo OpenFreeMap) |
| AndroidX Security Crypto | 1.1.0-alpha06 | `EncryptedSharedPreferences` (AES-256, Android Keystore) para a sessão |
| JUnit / AndroidX Test / Espresso | 4.13.2 / 1.3.0 / 3.7.0 | testes |

As versões estão em `gradle/libs.versions.toml` e `app/build.gradle.kts`.

## 3. Instalação e execução

### Opção A: Android Studio (recomendado)

1. Clonar o repositório:
   ```bash
   git clone https://github.com/FilipeFernandes0/ProjetoGrupoPDM.git
   ```
2. No Android Studio: **File → Open** e escolher a pasta `ProjetoGrupoPDM`.
3. Esperar pelo **Gradle Sync**. O ficheiro `local.properties` é criado automaticamente com o caminho do SDK.
4. Se faltar o SDK 37: **Tools → SDK Manager** e instalar a plataforma Android correspondente.
5. Criar ou escolher um emulador com Android 10+ em **Device Manager**, ou ligar um telemóvel com a depuração USB ativa.
6. Carregar em **Run ▶** (configuração `app`).

### Opção B: linha de comandos

```bash
# Windows
gradlew.bat assembleDebug
# Linux / macOS
./gradlew assembleDebug
```

O APK fica em `app/build/outputs/apk/debug/app-debug.apk` e pode ser instalado com:

```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

### Primeira utilização

1. No ecrã de login, carregar em **Criar conta**.
2. Preencher o nome (3 a 50 letras), o email e uma palavra-passe com pelo menos 8 caracteres, uma letra e um número.
3. Iniciar sessão. As contas de passageiro abrem o **Frontoffice**, que mostra **Mapa**, **Paragens**, **Carteira** e **Perfil**.
4. As contas com o papel `camara` abrem o **Backoffice**, com **Resumo**, **Mapa de calor** e **Tokens** (ver secção 5).

## 4. Configuração do backend (Supabase)

A aplicação já vem configurada para o projeto Supabase do grupo, por isso não é preciso configurar nada para a avaliar. O endereço e a chave pública estão em:

```
app/src/main/java/pt/ubi/di/pdm/projetogrupopdm/common/Constants.java
```

```java
public static final String SUPABASE_URL = "https://<projeto>.supabase.co/";
public static final String SUPABASE_KEY = "<chave publishable / anon>";
```

> A chave incluída é a **chave pública** (*publishable/anon*), feita para estar no cliente. O acesso aos dados é controlado no servidor por **Row Level Security (RLS)**. A chave `service_role` **não** está no repositório.

### Usar um projeto Supabase próprio (opcional)

Para correr a aplicação noutro projeto Supabase:

1. Criar um projeto em <https://supabase.com> e copiar o **Project URL** e a **publishable/anon key** para `Constants.java`.
2. Criar as tabelas do esquema `public` descritas na secção 3.3 do relatório:
   - **Rede:** `linhas`, `paragens`, `linha_paragens`, `horarios`
   - **Utilizadores e reportes:** `profiles` (com `nome`, `email`, `role`, `u_points`, `created_at`, `partilhar_localizacao`), `tipos_reporte`, `reportes`
   - **Carteira:** `recompensas`, `resgates`
   - **Reservadas para evolução futura:** `inqueritos`, `respostas_inquerito`, `confirmacoes`, `autocarros_ativos`

   O diagrama completo está na Figura 4 do relatório.
3. Ativar **RLS** em todas as tabelas:
   - leitura (`SELECT`) para os dados da rede e do catálogo;
   - escrita limitada ao utilizador autenticado: `UPDATE` de `nome` e `partilhar_localizacao` no próprio perfil, e `INSERT` em `resgates` e `reportes`.
4. Criar as funções RPC usadas pelo Backoffice: `get_backoffice_summary(p_days)`, `get_backoffice_heatmap(p_days, p_tipo_filter, p_paragem_id)` e `get_backoffice_tokens(p_days)`. O código completo está nos Listings 1 a 3 do relatório.
5. Garantir que cada novo utilizador em `auth.users` tem uma linha em `profiles` com `role = 'cidadao'` e `u_points = 0`.

### Origem dos dados da rede

Não existe um *feed* GTFS público para a Covilhã. Por isso:

- **Paragens:** extraídas do OpenStreetMap com o Overpass Turbo (<https://overpass-turbo.eu/>):
  ```
  [out:csv(::id, "ref", "name", ::lat, ::lon; true; ";")][timeout:25];
  area["name"="Covilhã"]["admin_level"="7"]->.searchArea;
  (
    node["highway"="bus_stop"](area.searchArea);
    node["public_transport"="platform"]["bus"="yes"](area.searchArea);
  );
  out body;
  ```
- **Linhas, percursos e horários:** transcritos à mão a partir da informação pública da Covilhã Mobilidade (<https://covilhamobilidade.pt/Schedule>).
- **Posição dos autocarros:** **não é GPS real**. É estimada a cada 2 segundos por interpolação entre paragens, a partir da hora atual e dos horários (`MapFragment.atualizarPosicaoAutocarrosPelosHorarios`).

## 5. Acesso aos dados e contas de teste

| Perfil | Como obter acesso |
|---|---|
| **Passageiro** | Criar conta na própria aplicação. As contas novas começam com 0 U-Points. |
| **Câmara (Backoffice)** | Usar a conta de teste com `role = 'camara'`, cujas credenciais são enviadas ao docente **em separado** (não ficam no repositório), ou pedir ao grupo que promova uma conta existente. |

Para promover uma conta a gestor, um membro do grupo com acesso ao projeto Supabase corre no **SQL Editor**:

```sql
update profiles set role = 'camara' where email = '<email da conta>';
```

A base de dados do grupo já tem dados de exemplo: linhas, paragens, horários, tipos de reporte e recompensas. Os indicadores do Backoffice dependem dos reportes e resgates que existirem no período escolhido.

## 6. Testes

### Testes manuais (principal forma de validação)

A aplicação foi validada com **23 casos de teste funcionais** no emulador. A lista completa está nas Tabelas 1 e 2 do relatório. Para repetir os principais:

| ID | Como testar | Resultado esperado |
|---|---|---|
| T-01/T-02 | Registar com dados válidos e depois com email inválido ou palavra-passe fraca | Conta criada / erro no campo respetivo |
| T-04/T-17 | Login com conta de passageiro e com conta `camara` | Abre o Frontoffice / o Backoffice |
| T-06/T-07 | Abrir o Mapa e escolher uma linha no filtro | Traçado, paragens e autocarros em movimento |
| T-08 | Tocar numa paragem ou em **Tempos** | Lista de chegadas estimadas |
| T-09 | Reporte rápido: escolher tipo, escrever nota e **Enviar** | Reporte gravado em `reportes` e mostrado no mapa |
| T-10 | Separador **Paragens**: pesquisar com e sem acentos | Lista filtrada |
| T-12/T-13 | **Carteira**: trocar uma recompensa com e sem saldo | Cupão gerado / «Não tens U-Points suficientes» |
| T-14 | **Perfil**: ligar ou desligar «Partilhar localização» e reabrir | Preferência mantida |
| T-16 | Ativar o modo de avião com a aplicação aberta | Não termina; linhas e paragens vêm da cache; ações online mostram erro de ligação |
| T-18 a T-22 | **Backoffice**: mudar o período (7/30 dias, semestre), filtrar o mapa de calor, rodar o ecrã | Dados recalculados; filtros mantidos |

### Testes automáticos

Só existem os testes de exemplo gerados pelo Android Studio:

```bash
./gradlew test                  # testes unitários (JVM)
./gradlew connectedAndroidTest  # testes instrumentados (precisa de emulador/dispositivo ligado)
```

## 7. Estrutura do projeto

```
app/src/main/java/pt/ubi/di/pdm/projetogrupopdm/
├── MainActivity.java          # arranque: encaminha por sessão/papel
├── api/                       # Retrofit: SupabaseClient, AuthInterceptor, *Api, dto/
├── common/                    # sessão encriptada (SessionManager), Constants, auth/ (Login, Registo), modelos partilhados
├── frontoffice/               # área do passageiro (repositórios + callbacks)
│   ├── FrontofficeActivity    # barra inferior: Mapa · Paragens · Carteira · Perfil
│   ├── map/                   # MapFragment, chegadas, reporte rápido
│   ├── stops/                 # lista e pesquisa de paragens
│   ├── wallet/                # carteira, recompensas, cupões, movimentos
│   ├── profile/               # perfil e preferências
│   ├── model/                 # Linha, Paragens, Horario, Recompensas, ...
│   └── repository/            # MapRepository (com cache em memória + SharedPreferences), WalletRepository, Net
└── backoffice/                # área da Câmara (MVVM)
    ├── BackofficeActivity
    ├── viewModel/             # BackofficeViewModel (período partilhado)
    ├── repository/            # BackofficeRepository (funções RPC)
    ├── summary/ heatmap/ tokens/  # inclui TrendChartView e LinesHeatmapView
    └── model/
```

Os recursos do Frontoffice usam o prefixo `fo_` (`bg_fo_*`, `ic_fo_*`, `strings_frontoffice.xml`).

## 8. Limitações conhecidas

- **Confirmação de reportes:** os reportes são enviados e aparecem no mapa, e ao tocar num deles abre-se o detalhe, mas os botões «Confirmo» e «Já não existe» ainda não estão ligados à base de dados.
- **Inquérito Flash:** as tabelas existem, mas o ecrã não faz parte desta versão.
- **Dependência de rede:** sem Internet só ficam disponíveis os dados em cache (linhas, paragens, horários); o mapa base (OpenFreeMap), os reportes, a carteira e o Backoffice precisam de ligação.
- **Posição dos autocarros:** é estimada pelos horários e não é GPS real.
- **Horários:** foram transcritos à mão e têm de ser atualizados se a rede mudar.
- **Testes automáticos:** não existem; a validação foi manual.

Os detalhes e o trabalho futuro estão nas secções 6.4 e 7.3 do relatório.

## 9. Uso de ferramentas de IA e fontes externas

Como pede o enunciado, indicamos onde foram usadas ferramentas de IA e conteúdos externos:

- **Claude (Anthropic):** geração dos *wireframes* e protótipos de interface (mockups) e apoio na criação dos layouts XML e ecrãs Java do Frontoffice.
- **Gemini (Google):** apoio ao desenvolvimento e à estruturação da documentação.
- **OpenStreetMap / Overpass Turbo:** coordenadas das paragens (dados © colaboradores do OpenStreetMap, licença ODbL).
- **OpenFreeMap:** estilo e *tiles* do mapa.
- **Covilhã Mobilidade:** fonte pública das linhas e horários.

Todo o código gerado com apoio de IA foi revisto, adaptado e integrado pelos membros do grupo.
