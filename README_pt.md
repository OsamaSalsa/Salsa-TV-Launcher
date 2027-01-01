[English](README.md) | [Español](README_es.md) | **Português** | [Français](README_fr.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Deutsch (Österreich)](README_de_AT.md) | [Italiano](README_it.md) | [Türkçe](README_tr.md) | [Nederlands](README_nl.md) | [Nederlands (België)](README_nl_BE.md) | [Polski](README_pl.md) | [Русский](README_ru.md) | [Українська](README_uk.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [ไทย](README_th.md) | [Tiếng Việt](README_vi.md) | [မြန်မာ](README_my.md) | [עברית](README_he.md) | [Dansk](README_da.md) | [Suomi](README_fi.md) | [Norsk](README_nb.md) | [Bahasa Melayu](README_ms.md) | [Svenska](README_sv.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [中文](README_zh.md) | [Filipino](README_fil.md) | [ລາວ](README_lo.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# Salsa – Inicializador para TV (v6.15)

**Inicializador e tela inicial sem anúncios para Android TV com reprodutor IPTV integrado, central multimídia e suporte ao Google TV. Também funciona em celulares e tablets Android.**

Desenvolvido com Kotlin e Jetpack Compose. Compatível com Android 8.0+ (Android TV, Google TV, TV boxes e celulares/tablets Android).

![Tela inicial do Salsa TV Launcher na Android TV](docs/screenshots/home_pt.jpg)

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-6.15-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![APK Size](https://img.shields.io/badge/APK-8.17%20MB-0284C7.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

</div>

---

## Recursos

A maioria das telas iniciais de smart TV está repleta de banners promocionais, pré-visualizações automáticas de vídeo e linhas patrocinadas. O Salsa TV Launcher é um inicializador sem anúncios: não exibe propagandas próprias e não inclui SDKs de análise ou rastreamento. Ele reúne suas ferramentas diárias de TV e celular em um único hub leve.

1. **Reprodutor IPTV com favoritos**: Reprodutor com suporte a múltiplas listas M3U e guia XMLTV EPG, com favoritos em 1 clique na tela inicial, troca numérica de canais 0–9 e recuperação inteligente de falhas (Próximo canal mais repetição automática em 15 segundos). Pressionar OK três vezes no cartão vazio de IPTV desbloqueia um presente oculto.
2. **YouTube TV (TV e Celular)**: Experiência completa do YouTube TV Leanback nos modos TV e Celular, com estabilidade SurfaceView e H.264, camadas transparentes e títulos em 33 idiomas. No Modo Celular, um D-Pad e botão Voltar transparentes no canto inferior direito ocultam-se durante a reprodução, liberando os 15% inferiores para Pular Anúncio e controles.
3. **Gerenciador de downloads (Downloader)**: Rápido baixador de arquivos e APKs localizado em 33 idiomas (como Downloader e داونلودر), com instalação de APK em 1 clique e salvamento direto em Downloads.
4. **Loja ao vivo (Live Store)**: Catálogo de aplicativos on-line dinâmico sem listas embutidas estáticas. Inclui navegadores web, redes sociais, reprodutores e utilitários em 9 categorias.
5. **Quatro portais de jogos e favoritos da web**: Jogue games em HTML5 com suporte a mouse virtual no CrazyGames, Poki, Playhop e EasyGames (easy-games.io). Os favoritos da web incluem TechnoBaldy, YouTube Kids TV, Google e sites personalizados, com busca automática de ícones em alta resolução e abertura automática do teclado em campos de texto.
6. **Escudo AdGuard DNS**: Filtro DNS local via VPN com dois modos: Bloqueio de Anúncios e Rastreadores e Modo Família Protegido por PIN. (Sites externos, YouTube e portais de jogos ainda podem exibir seus próprios anúncios de terceiros).
7. **Busca por voz e busca inteligente aproximada**: Pesquisa simultaneamente em aplicativos instalados, canais de IPTV, catálogo da Loja e consultas na web ou YouTube em 33 idiomas com tolerância a erros de digitação.
8. **Central de Notificações, Lembretes e Google Calendar**: Abra pelo ícone de sino na barra superior para alternar entre **Mês completo**, **Dia completo (24h)** e **Próximos lembretes**. Crie ou edite eventos com **Alarme vinculado** (notificação exata e banner na tela) ou **Somente evento**, sincronize a conta Google Calendar de cada perfil (via calendário do dispositivo ou link `.ics`), adicione feriados religiosos e nacionais do Google por país e oculte itens sem apagar.

> Confira o histórico completo de versões da v3.1 à v6.15 no [CHANGELOG.md](CHANGELOG.md) e nos [Lançamentos do GitHub](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases).

### Novidades na v6.15

Última versão estável: **v6.15** (Build 90 • APK compacto de `8,17 MB` • SHA-256 verificado)

* **Reordenar dock móvel, papéis de parede no GitHub e Inputs (v6.15)**: Pressão longa e arraste direto dos ícones do dock inferior no Modo Móvel **sem abrir menu** (salvo por perfil, RTL/LTR); **202 papéis de parede** no GitHub com miniaturas e créditos de título/autor no slideshow; ícones móveis maiores com rótulos de 2 linhas e novo logo; **Inputs** em menu flutuante com o ícone padrão do Android TV e categoria cristã 4K.
* **Live UI e retorno imediato do controle remoto (v6.11)**: Corrigido o roteamento D-pad no Live UI Settings, removidos loops duplicados de aurora, impedido o fechamento acidental no Modo Infantil e liberado o foco na saída para que as setas funcionem imediatamente.
* **Recuperação de foco em todo o app (v6.09 e v6.11)**: Ao sair de Configurações, Clima, Economia, Esportes, Notícias, Alertas, Rede, IPTV, Busca, Perfis ou Live UI, o foco retorna ao ícone de origem, com tooltips integrados sem `PopupWindow`, transições mais rápidas e ordem de teclas corrigida no player IPTV e alarmes.
* **Rótulos curtos e fonte Cairo em tooltips árabes (v6.11)**: Nomes do menu superior mais curtos em **33 idiomas**, posicionados logo abaixo do ícone focado e com fonte **Cairo** para árabe.
* **Assistente de configuração inicial (v6.08–v6.11)**: Fundo dinâmico principal escurecido em **50%** com blocos translúcidos a **80% de visibilidade** (`alpha = 0.80f`), seletor de idioma compacto, Launcher Manager em paisagem sob demanda e favoritos IPTV em 2 colunas.
* **Slideshow 4K, gestor RSS e melhorias (v6.08–v6.10)**: Slideshow 4K a cada 15 min com transição crossfade suave e visibilidade padrão de **80%**, cards pretos sem borda (`0dp`, `50%`), **Gerenciador de fontes RSS/Atom**, velas `12H` em Economia, sincronização Google Calendar a cada 15 min, áudio inicial offline e proteção Play Protect.

---

## Tela inicial e personalização

* **Tela inicial limpa**: A grade inferior não possui botão de edição para não poluir o visual. Reorganize aplicativos segurando OK na TV ou arrastando no Modo Celular. O cursor da TV repousa de forma discreta e o relógio central se transforma em uma barra superior compacta ao rolar mais de 240dp.
* **Design visual plano**: Bordas planas e destaques de foco nítidos em todas as telas, cartões, caixas de diálogo e botões, sem sombras nem halos difusos.
* **Controles de layout, vidro e cores**: Escolha os ícones da barra superior (Central de Controle, Configurações Diretas ou Ambos) e mostre ou oculte os textos do menu superior (ocultos por padrão). Ajuste a posição inicial dos apps (6 níveis, padrão 450), de 3 a 7 ícones por linha e opacidade de 10% a 100%. Também disponível: cores dinâmicas Material You, 8 tons de destaque por perfil e painel HUD de configurações na tela inicial.
* **Relógio, data e saudações multilíngues**: Interface e tipografia completas em 33 idiomas, incluindo Cairo para árabe e Playpen Sans Arabic / Comic Relief para crianças. Relógio em formato 12h ou 24h com segundos opcionais e 3 tamanhos. Formatos de data internacionais ou americanos, além de saudações personalizadas ou poéticas que mudam a cada hora.
* **Modo Celular e dock de acesso rápido**: Desenvolvido para celulares e tablets Android além de TVs. Deslize uma barra vertical de acesso rápido em modo paisagem ou use um dock inferior fixo em modo retrato. Aplicativos paralelos e de telefone aparecem com ícones sem moldura, com suporte a reordenação por toque.
* **Barra de notícias inferior ao vivo (opcional)**: Desativada por padrão e oculta no Modo Infantil. Ative-a nas configurações de Live UI para exibir uma barra contínua de ponta a ponta na tela inicial. Ela alterna entre Notícias de última hora coloridas, Economia (índices de ações, 4 pares de câmbio e 4 criptos/metais com setas de tendência verdes e vermelhas, e eventos do calendário econômico com bandeiras de países), Esportes (manchetes de futebol e os 3 últimos jogos por liga com escudos de clubes) e Clima (boletim e previsão de 5 dias com mini-ícones). A navegação com D-pad e toque permanece desimpedida.

---

## Desempenho

* **Pré-carregamento paralelo veloz**: Pacotes de aplicativos, ícones e banners são decodificados simultaneamente em CPUs com vários núcleos durante a inicialização, mantendo a resposta instantânea.
* **Transições suaves a 60 fps**: Transições de foco por hardware via graphicsLayer levam apenas 110 ms, e gradientes radiais leves garantem uma rolagem suave mesmo em TV boxes de entrada.
* **Tamanho compacto (cerca de ~8.17 MB)**: A otimização de código com R8, banners em WebP e a ausência de recursos desnecessários mantêm o app muito leve. O aplicativo não executa serviços de análise ou rastreamento em segundo plano.

---

## Protetor de tela e modo de repouso ambiente

* **Transferência externa (desativado)**: Libera a trava FLAG_KEEP_SCREEN_ON para que o protetor de tela do sistema Android TV ou um aplicativo externo assuma o controle.
* **Repouso ambiente integrado (ativado)**: O tempo limite padrão é de 10 minutos, com opções de 2, 5, 10, 15 e 30 minutos e pré-visualização instantânea. Cinco modos estão disponíveis:
  * **Modo relógio (8 temas)**: Minimalista Clássico, Reflexo de Aurora Esmeralda (relógio e clima espelhados), Anéis de Atividade Tecnológica (RAM, armazenamento e CPU), Cronógrafo Ouro Real (ponteiros móveis, submostradores e marca d'água de coroa) e 4 temas infantis fofos combinando com os fundos do Modo Criança.
  * **Papel de parede 4K e informações**: Um gradiente de canto em 45 graus exibe paisagens naturais em 4K ou auroras (9 paletas de aurora) com relógio, data e saudação.
  * **Vídeo cinematográfico e reprodução USB local (m.youtube.com e Media3)**: 5 predefinições de vídeo ambiente, URLs ou IDs personalizados do YouTube, títulos oficiais em cache no idioma do app e arquivos de vídeo locais ou USB via Storage Access Framework (SAF).
  * **Apresentação de slides de fotos**: Reproduz pastas do armazenamento ou USB, imagens selecionadas ou pacotes 4K. Opções de movimento: Ken Burns, zoom suave e estático. 6 transições, 7 sobreposições de partículas (neve, vaga-lumes, chuva, folhas de outono, cerejeiras, estrelas, bokeh), música de fundo ou MP3 e escurecimento noturno.
  * **Painéis inteligentes e texto dinâmico (12 temas)**: Alterna automaticamente painéis de Clima, Notícias, Economia e Esportes, ou exibe 12 cenários animados com texto, leitor de voz TTS e trilhas musicais relaxantes.

---

## Perfis, Modo Infantil e controles de privacidade

* **Perfis multiusuário**: Cada usuário tem preferências próprias de cor de destaque, papel de parede, protetor de tela, idioma, listas e favoritos IPTV, cidade do clima e times esportivos. Cada perfil também define acesso aberto, bloqueado por PIN ou oculto para apps, jogos, web, IPTV, configurações e Live UI.
* **Modo Criança com PIN obrigatório**: Quatro temas disponíveis: Unicórnio do Arco-Íris, Jardim Mágico, Explorador Espacial e Selva de Dinossauros (temas 1920×1080 do GitHub). Proteção por duplo toque (2×) nos botões restritos, sons lúdicos e bloqueio automático do AdGuard DNS no modo de proteção familiar.
* **PINs e recuperação de administrador**: Não há PIN padrão (o antigo 1234 foi removido). A criação de PIN exige digitação dupla. As opções incluem bloqueio de entrada no perfil, backup e restauração criptografados em JSON (com senha ou exclusão de PIN) e PIN Mestre de Administrador no perfil principal para recuperação.
* **Gerenciador de armazenamento de apps e 10 atalhos do sistema**: Veja aplicativos classificados por tamanho do APK (MB), desinstale apps não utilizados e acesse Wi-Fi, Ethernet, Tela, Som, Data e Hora, Opções do Desenvolvedor, Configurações do Sistema, Informações do App, Gerenciador de Armazenamento e Launcher Manager via ADB local.

> **Aviso importante sobre o Modo Criança e Proteção Familiar**: Sair do modo de proteção familiar requer seu PIN de 4 dígitos. No entanto, um inicializador sozinho não pode impedir que uma criança saia através de outro app instalado ou do botão Início do sistema. Para evitar isso, defina o Salsa TV Launcher como o aplicativo de início padrão do dispositivo e bloqueie também as Configurações do Sistema com o PIN de bloqueio de apps.

---

## Painéis informativos ao vivo integrados

Abra-os pela barra superior ou pelo protetor de tela de painéis:

* **Clima ao vivo**: Apresentação em 4 etapas no modo paisagem iniciando com céu animado; deslize para cima para ver os cartões de previsão. Inclui modo retrato, previsão de 7 dias, dados hora a hora, busca direta de cidade e detecção de cidade por GPS, em °C ou °F.
* **Central de notícias ao vivo**: Layout editorial em cartões completos em 5 categorias sem duplicatas em 33 idiomas, com leitor de voz de notícias opcional (TTS).
* **Painel econômico**: Indicadores de mercado em tempo real, moedas e índices financeiros em um visual limpo feito para TV.
* **Hub esportivo com 9 modalidades (365Scores)**: Placares ao vivo, probabilidades de vitória, tabelas de classificação, artilheiros, manchetes e fundos dinâmicos de arena para futebol, basquete, tênis, handebol, vôlei, futebol americano, hóquei no gelo, beisebol e rugby.
* **Notificações e Google Calendar**: Planejador mensal, diário (24h) e de lembretes na barra superior, com alarmes vinculados, sincronização por perfil, feriados do Google e ocultação sem exclusão.

---

## Segurança e permissões

O Salsa TV Launcher não contém nenhum SDK de análise ou rastreamento e segue padrões rigorosos de privacidade local:

* **HTTPS por padrão** (`network_security_config.xml`): O tráfego HTTP em texto simples está desativado globalmente (cleartextTrafficPermitted="false"), com exceções estritas e limitadas apenas onde necessário para transmissões antigas.
* **Navegação segura em WebView**: O Google Safe Browsing está ativo nas WebViews integradas (EnableSafeBrowsing=true) com exclusão voluntária de métricas (MetricsOptOut=true).
* **Atualizações OTA verificadas**: O AppUpdateManager verifica version.json e lançamentos no GitHub. Antes de instalar uma atualização, ele valida o hash SHA-256, o nome do pacote e o certificado de assinatura do APK.
* **Sem permissões amplas de armazenamento ou mídia**: Não requer MANAGE_EXTERNAL_STORAGE nem READ_MEDIA_*. Papéis de parede, apresentações de fotos, vídeos e áudios utilizam o Photo Picker padrão do Android e o Storage Access Framework (SAF). Downloads são salvos em Downloads via MediaStore no Android 10+.

| Permissão | Por que é necessária |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Transmissão de canais IPTV, carregamento de clima, notícias, economia e esportes, catálogo da Loja e atualizações OTA do GitHub. |
| `ACCESS_COARSE_LOCATION` | Localização aproximada no nível da cidade para o widget e painel de clima local (opcional). Sem rastreamento GPS preciso. |
| `RECORD_AUDIO` | Opcional. Usado apenas ao ativar a busca por voz para pesquisar apps, canais IPTV ou consultas web. |
| `REQUEST_INSTALL_PACKAGES` | Usado apenas ao instalar explicitamente um APK pelo Gerenciador de downloads, pela Loja ou pelo atualizador OTA. |
| `REQUEST_DELETE_PACKAGES` | Usado apenas ao tocar explicitamente em Desinstalar no Gerenciador de Armazenamento ou Gestão de Apps. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Usado apenas ao ativar o escudo local AdGuard DNS / Proteção Familiar, que direciona consultas DNS para o AdGuard DNS sem servidores externos. |
| `RECEIVE_BOOT_COMPLETED` | Inicia o inicializador e restaura o escudo DNS opcional após reiniciar o dispositivo. |
| `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM`, `VIBRATE` | Opcional. Usado apenas ao vincular um alarme a um evento do calendário para alertar no horário. |
| `READ_CALENDAR` & `WRITE_CALENDAR` | Opcional. Usado apenas quando um perfil conecta sua conta do Google Calendar no dispositivo para sincronizar ou criar eventos. |

---

## Capturas de tela

<div align="center">

| Tela inicial e brilho ambiente | Papéis de parede 4K e fotos |
| :---: | :---: |
| ![Tela inicial do Salsa TV Launcher com brilho ambiente](docs/screenshots/home_screen.png) | ![Grade de papéis de parede 4K no Salsa TV Launcher](docs/screenshots/wallpaper_grid.png) |

| Reprodutor IPTV integrado | Loja de aplicativos |
| :---: | :---: |
| ![Reprodutor IPTV no Salsa TV Launcher](docs/screenshots/iptv_player.png) | ![Tela da Loja no Salsa TV Launcher](docs/screenshots/store_screen.png) |

| Portais de jogos | Baixador de arquivos (Downloader) |
| :---: | :---: |
| ![Portais de jogos da web no Salsa TV Launcher](docs/screenshots/gaming_portals.png) | ![Tela do Downloader no Salsa TV Launcher](docs/screenshots/mini_downloader.png) |

| Configurações e atalhos de TV | Protetores de tela ambientais |
| :---: | :---: |
| ![Tela de configurações e atalhos de TV](docs/screenshots/settings_screen.png) | ![Modos de protetor de tela ambiente](docs/screenshots/screensaver_modes.jpg) |

| Central de notícias | Hub esportivo ao vivo |
| :---: | :---: |
| ![Central de notícias ao vivo no Salsa TV Launcher](docs/screenshots/news_center.png) | ![Hub esportivo ao vivo na Android TV](docs/screenshots/sports_hub.png) |

| Painel econômico | Clima ao vivo |
| :---: | :---: |
| ![Painel econômico na Android TV](docs/screenshots/economic_dashboard.png) | ![Tela de clima ao vivo na Android TV](docs/screenshots/weather_screen.png) |

| Busca por voz e universal |
| :---: |
| ![Busca universal e por voz no Salsa TV Launcher](docs/screenshots/voice_search.png) |

| Barra de notícias inferior ao vivo |
| :---: |
| ![Barra de notícias ao vivo na parte inferior da tela inicial](docs/screenshots/home_news_ticker.png) |

| Configurações do Modo Celular | Inicializador no Modo Celular |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Configurações do Modo Celular no Salsa TV Launcher" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Salsa TV Launcher em execução no Modo Celular em um smartphone" /> |

</div>

---

## Instalação

> **Nota sobre a plataforma**: O Salsa TV Launcher roda nativamente em Android TV, Google TV e TV boxes com navegação por controle remoto D-pad. Ele também suporta celulares e tablets Android pelo Modo Celular, com reordenação por toque, orientações retrato, paisagem e automática, ícones sem moldura e dock inferior (retrato) ou barra lateral de acesso rápido deslizável (paisagem). Recursos exclusivos de TV, como o Launcher Manager via ADB local e atalhos de controle, são para televisores. Em celulares e tablets, configure o inicializador padrão nas configurações de Início do Android.

### Opção 1: Download direto do APK

Baixe o APK mais recente na sua Android TV ou dispositivo móvel:

👉 **[Baixar o APK mais recente do Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**

👉 **Link curto do Downloader (código AFTVnews 8829018)**: [https://aftv.news/8829018](https://aftv.news/8829018) *(encurtador de URL de terceiros do Downloader)*

**Checksum SHA-256 (`v6.15`)**: `e0de91b1187adab7609856cd7014814aad25f8245aea3a65dcc519fde1627293`

### Opção 2: Instalação via ADB

```bash
# Conecte-se ao endereço IP da sua Android TV
adb connect <YOUR_TV_IP_ADDRESS>:5555

# Instale o APK
adb install -r salsa-tv-launcher.apk
```

### Opção 3: Definir como inicializador padrão

Use a ferramenta integrada Launcher Manager via ADB local, sem precisar de um computador:

1. Abra Configurações > Sistema e atalhos de TV no Salsa TV Launcher e selecione Launcher Manager. No celular, use Definir/Alterar inicializador padrão nas configurações do Android.
2. Siga o assistente de 3 etapas da TV: ative as Opções do Desenvolvedor e a depuração USB/rede, toque em Conectar (marque «Sempre permitir» uma vez na TV) e selecione «Set as HOME».

O aplicativo exibe um aviso de segurança antes de desativar o inicializador padrão de fábrica. Você pode restaurar o inicializador original a qualquer momento com um único toque.

---

## Atalhos do controle remoto

| Tecla do controle | Ação |
| :--- | :--- |
| **Setas de direção (D-pad)** | Navegação rápida e dinâmica entre aplicativos, canais e configurações. |
| **OK / Centro do D-pad** | Abre o aplicativo selecionado ou reproduz um canal IPTV. |
| **Pressão longa em OK** | Abre o menu de gerenciamento de app e canal: reorganizar, bloquear por PIN, ocultar, mover para Jogos, dados do app e desinstalar. |
| **Teclas numéricas (0–9)** | Troca rápida de canais: vá direto para o número do canal IPTV na tela Inicial, na lista de canais ou no player. Pressione OK para confirmar ou Voltar para corrigir. |
| **Menu (☰)** | Contextual: abre Configurações na tela Inicial, Configurações de IPTV no reprodutor (onde INFO ou GUIDE ativam a interface do player) e Modo Mouse Virtual em portais web e jogos. |
| **Tecla de configurações (KEYCODE_SETTINGS)** | Abre a Central de Controle rápido ou vai direto para as Configurações, conforme sua preferência na barra superior. |
| **Voltar (Back)** | Retorna à tela anterior ou permanece na tela Inicial sem fechar para o sistema. |
| **Toque duplo (2×)** | Proteção do Modo Infantil: o primeiro clique em Configurações, Menu, Perfis, IPTV ou pressão longa em OK mostra um aviso de 2 segundos. O segundo clique em até 2 segundos abre a caixa de diálogo do PIN. |

---

## Tecnologias utilizadas

* **Linguagem**: [Kotlin](https://kotlinlang.org/)
* **Framework de interface**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arquitetura**: MVVM com Coroutines e StateFlow
* **Carregamento de imagens**: [Coil](https://coil-kt.github.io/coil/)
* **Reprodução de mídia**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## Suporte e contato

O Salsa TV Launcher é gratuito. Para suporte, dúvidas ou sugestões, envie um e-mail para: [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## Licença e direitos autorais

Projetado e desenvolvido por © Osama Salsa. Este repositório hospeda o APK oficial de lançamento, documentação multilíngue, changelog, capturas de tela e manifestos de atualização OTA verificados (version.json).

## Perguntas frequentes

### Qual é a versão mais recente do Salsa TV Launcher?
A versão mais recente é **v6.15** (Build 90, APK compacto de `8,17 MB`).

### Como instalar pelo app Downloader?
Use o código **`8829018`** (ou `https://aftv.news/8829018`) no Downloader para baixar e instalar a **v6.15**.

### É gratuito, sem anúncios e suporta IPTV?
Sim, é totalmente gratuito, sem anúncios próprios nem rastreadores, com M3U/XMLTV EPG e **33 idiomas**.

**Palavras-chave**: `android-tv-launcher`, `google-tv-launcher`, `ad-free-tv-launcher`, `iptv-player`, `m3u-player`, `xmltv-epg`, `downloader-8829018`, `4k-slideshow-wallpaper`, `salsa-tv-launcher`

*Launcher Android TV, Google TV e IPTV sem anúncios — Última versão: v6.15 (8,17 MB).*

---
<div align="center">
  <sub>Criado para proporcionar uma experiência de inicializador limpa, rápida e livre de anúncios no mundo todo.</sub>
</div>
