[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | **Português** | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher

![Tela Inicial](docs/screenshots/home_pt.jpg)

![Escolha seu Modo de Experiência - TV ou Celular](docs/screenshots/mode_selection.png)

**Um launcher e central de mídia moderno, personalizável, rápido e sem anúncios para Android TV e Mobile feito com Jetpack Compose.**  
*A solução completa para TV e Mobile que reúne aplicativos, IPTV ao vivo, portais web e painéis informativos.*

✅ **Compatível com Android 8.0+ (Android TV, Google TV, TV Boxes e Celulares/Tablets)**

[![Android](https://img.shields.io/badge/Platform-Android%20TV%20%26%20Mobile-green.svg?style=for-the-badge&logo=android)](https://developer.android.com/tv)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84.svg?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.31-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/OsamaSalsa/Salsa-TV-Launcher/total?style=for-the-badge&logo=github&label=Downloads&color=FF0055)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)
[![Clean & Fast](https://img.shields.io/badge/Performance-Fast%20%26%20Lightweight-FFD700.svg?style=for-the-badge&logo=speedtest)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Ad-Free](https://img.shields.io/badge/Launcher-Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-purple.svg?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4.svg?style=for-the-badge&logo=jetpackcompose)](https://developer.android.com/jetpack/compose)

---

</div>

## 🚀 Módulos Integrados

A maioria das interfaces de Smart TV está lotada de banners promocionais, pré-visualizações automáticas e recomendações patrocinadas. O **Salsa TV Launcher** é um launcher sem anúncios (sem anúncios do próprio launcher e sem SDKs de análise ou rastreamento) que reúne tudo em uma central leve:

1. **📺 IPTV Integrado e Linha de Favoritos**: Reprodutor multi-listas M3U / `XMLTV EPG` com favoritos em 1 clique na tela inicial, troca numérica `0–9`, recuperação inteligente (`Próximo Canal` + 15s) e desbloqueio surpresa **3× `OK`** no cartão IPTV vazio.
2. **🎥 YouTube TV Localizado**: Experiência Leanback completa (`YouTube TV`) no Modo TV e no Modo Mobile com estabilidade H.264 / `SurfaceView`, controle flutuante transparente **D-Pad + Voltar** no celular (oculta-se durante a reprodução e mantém os 15% inferiores livres para Pular Anúncio) e nomes traduzidos nos 21 idiomas.
3. **📥 Downloader**: Gerenciador de downloads rápido para APKs e arquivos em 21 idiomas com instalação em 1 clique e salvamento em `Downloads`.
4. **🛒 Loja ao Vivo (`Store`)**: Catálogo online dinâmico (sem listas fixas no APK) com **Navegadores Web**, **Redes Sociais**, players e utilitários em 9 categorias.
5. **🕹️ 4 Portais de Jogos Instantâneos**: Jogos HTML5 com mouse virtual em **CrazyGames**, **Poki**, **Playhop** e **EasyGames** (`easy-games.io`), além de favoritos web (**TechnoBaldy**, **YouTube Kids TV**, **Google**, sites personalizados) com ícones HD automáticos e teclado IME automático em caixas de entrada.
6. **🛡️ Escudo AdGuard DNS no Sistema**: Filtro DNS VPN local para **Bloqueio de Anúncios e Rastreadores** ou **Modo Família com PIN** *(sites externos, YouTube ou portais de jogos podem exibir anúncios próprios de terceiros)*.
7. **🎙️ Busca por Voz Universal (`🎤`)**: Pesquisa simultaneamente aplicativos, canais IPTV, Store e buscas web/YouTube nos 21 idiomas com tolerância a erros de digitação.

---

## 🆕 Novidades (Últimas Versões)

### Versão 5.30
* 🎥 **YouTube TV no Modo Mobile e D-Pad flutuante inteligente**: O YouTube agora abre a interface **YouTube TV** também no Modo Mobile, com um controle flutuante transparente **D-Pad + Voltar** no canto inferior direito que se oculta automaticamente ao iniciar um vídeo ou anúncio, reaparece por 10 segundos ao tocar na parte superior e deixa os 15% inferiores livres para tocar em **Pular anúncio (Skip Ad)** sem bloqueios.
* 🛡️ **Seletor de Fotos sem permissões e APK Compacto (5,19 MB)**: Permissões amplas `READ_MEDIA_*` removidas e substituídas pelo **Photo Picker** e **SAF** do Android sem permissões, setas RTL corrigidas e compilação compacta limpa de 5,19 MB.

### Versão 5.27
* 📱 **Ícones móveis uniformes e Cartões Info 2×2 em retrato**: No Modo Mobile todos os ícones aparecem no formato quadrado móvel sem banners retangulares de TV, enquanto os cartões de informação em retrato exibem os 4 primeiros cartões em 2 linhas sem sobreposição e ocultam o resumo superior após reduzir o relógio.
* 🎛️ **Janela única no Live UI em retrato e Central de Controle ajustada**: Em retrato, abrir uma janela secundária nas configurações Live oculta automaticamente a janela principal, além de alinhar verticalmente o painel Bluetooth e destacar corretamente a aba ativa nas Configurações.

### Versão 5.26
* 📱 **Dock Inferior Fixo em Retrato no Celular**: Na orientação retrato, a Dock de Acesso Rápido vira uma barra horizontal fixa na base acima dos controles do sistema, com reordenação por toque longo e arrasto.
* 📐 **Telas Verticais Adaptativas e Ajustes Móveis**: Layouts em retrato completos em **Configurações** (barra inferior), **Clima**, **Economia**, **Esportes** e **Notícias**; **Apps por linha** movido para **Ajustes Móveis**.

> 📜 Veja o histórico completo da **v3.1 à v5.30** em **[CHANGELOG.md](CHANGELOG.md)** e no **[GitHub Releases](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases)**.

---

## 🏠 Tela Inicial, Personalização e Modo Mobile

* **Tela Inicial Limpa (Clean Home Screen)**: Inicia com grade inferior limpa sem botão Editar incômodo (reordene com **Toque Longo `OK`** na TV ou **arrastando** no Modo Mobile), cursor discreto e relógio inteligente que encolhe ao rolar `240dp`.
* **Visual 100% Plano sem Sombras**: Bordas e destaques de foco nítidos em todas as telas, cartões, diálogos e botões.
* **Layout, Vidro e Cores**: Personalize ícones superiores (**Central de Controle**, **Ajustes Diretos** ou **Ambos**), rótulos do topo (ocultos por padrão), **Posição inicial dos apps** (6 níveis, padrão `450`), **3–7 ícones por linha**, transparência (10%–100%), **Material You**, **8 cores de destaque por perfil** e **HUD Live UI**.
* **Relógio, Data e Saudações em 21 Idiomas**: Tipografia completa (**Cairo**, **Playpen Sans Arabic** / **Comic Relief**), formatos `12h/24h` com segundos e 3 tamanhos, 9 formatos de data e saudações personalizadas.
* **Modo Mobile e Dock de Acesso Rápido**: Ideal também para celulares e tablets Android — dock lateral em paisagem (barra inferior fixa em retrato), apps de celular sem borda e arrasto tátil.

---

## ⚡ Desempenho e Engenharia Leve

* **Pré-carregamento Paralelo de Ícones**: Pacotes, ícones e banners são decodificados simultaneamente em múltiplos núcleos de CPU na inicialização.
* **Transições GPU a 60fps**: Animações `graphicsLayer` de 110ms e gradientes radiais leves mantêm a navegação fluida até em TV Boxes básicos.
* **APK Compacto (~5,2 MB)**: Otimização R8 e banners WebP sem SDKs de anúncios ou telemetria.

---

## 🌙 Protetor de Tela Inteligente e Modo Ambiente

* **Entrega ao Sistema (`Desativado`)**: Libera `FLAG_KEEP_SCREEN_ON` permitindo que o protetor nativo da Android TV assuma normalmente.
* **Modo Ambiente Integrado (`Ativado`)**: Tempo padrão de **10 minutos** (`2`, `5`, `10`, `15`, `30` min) com **Prévia ao Vivo** e 5 modos:
  * **Relógio (8 Temas)**: Clássico Minimalista, **Aurora Esmeralda com Reflexo** (reflexo vertical em tempo real + clima), **Anéis Tech** (RAM/Armazenamento/CPU), **Cronógrafo Ouro Real** (ponteiros fluidos, mostradores live e marca d'água coroa) mais **4 relógios Kawaii Infantis**.
  * **Papéis de Parede 4K e Info**: Gradiente angular de 45° com fundos 4K ou Aurora dinâmica (9 paletas), relógio, data e saudação.
  * **Vídeo Cinemático e USB Local (`m.youtube.com` / `Media3`)**: 5 cenas integradas, URLs/IDs do YouTube com títulos traduzidos ou vídeos locais/USB via SAF.
  * **Apresentação de Fotos (`Slideshow`)**: Pastas locais/USB, fotos selecionadas ou pacotes 4K com **Ken Burns / Zoom Suave / Estático**, 6 transições, 7 partículas atmosféricas (Neve, Vaga-lumes, Chuva, Folhas de outono, Sakura, Estrelas, Bokeh), música/MP3 e escurecimento noturno.
  * **Painéis Inteligentes e Texto Broadcast (12 Temas)**: Alternância automática Clima / Notícias / Economia / Esportes, ou 12 temas de texto animados com **Leitura por Voz (TTS)** e música calma.

---

## 🔒 Perfis, Modo Infantil, Privacidade e Sistema

* **Perfis Multiusuário Isolados**: Preferências separadas por usuário (cor de destaque, papel de parede, protetor, idioma, listas/favoritos IPTV, cidade/unidade de clima, favoritos esportivos e permissões **Aberto / Bloqueado por PIN / Oculto** para **Apps, Jogos, Web, IPTV, Configurações e Live UI**).
* **Modo Infantil com PIN Obrigatório (`4 Temas`)**: **Unicórnio Arco-Íris**, **Jardim Mágico**, **Explorador Espacial** e **Selva dos Dinos** (`1920×1080` via GitHub), proteção **Toque Duplo (`2×`)**, efeitos sonoros e **DNS Proteção Familiar** bloqueado.
* **PINs Criptografados e `Master PIN` Admin**: Sem PIN padrão (`1234` removido); confirmação dupla na criação, bloqueio opcional de entrada no perfil, backup JSON criptografado e **`Master PIN` do perfil `Main`**.
* **Gerenciador de Armazenamento e 10 Atalhos Rápidos**: Apps ordenados por tamanho (`MB`) com desinstalação direta, além de Wi-Fi, Ethernet, Tela, Som, Data/Hora, Opções do Desenvolvedor, Ajustes do Sistema, Info do App e **Launcher Manager (ADB local)**.

> ⚠️ **Nota importante sobre Modo Infantil / Proteção Familiar**: Sair do modo Proteção Familiar dentro do launcher exige seu PIN de 4 dígitos. Porém, **um launcher sozinho não impede que uma criança saia por outro aplicativo instalado ou pelo botão `Home` do sistema**, a menos que o **Salsa TV Launcher** esteja definido como **App de Início Padrão** e você também bloqueie as **Configurações do Sistema** (e outros launchers/navegadores) com o PIN.

---

## 🌐 4 Painéis ao Vivo Integrados

Acessíveis pela Barra Superior ou pelo Protetor de Painéis:
* **🌤️ Clima ao Vivo**: Tela progressiva em 3 etapas (cenas animadas, previsão de 7 dias, detalhes por hora), busca de cidades e detecção GPS (`°C` / `°F`).
* **📰 Central de Notícias**: Cartões editoriais em tela cheia em 5 seções e 21 idiomas com **Leitura por Voz (TTS)**.
* **💹 Painel Econômico**: Índices financeiros, moedas e indicadores de mercado ao vivo.
* **🏆 Hub Esportivo 9 Esportes (365Scores)**: Placares em tempo real, probabilidades, tabelas, líderes, notícias e fundos animados para **9 esportes principais**: **Futebol**, **Basquete**, **Tênis**, **Handebol**, **Vôlei**, **Futebol Americano**, **Hóquei no Gelo**, **Beisebol** e **Rugby**.

---

## 🛡️ Segurança e Transparência de Permissões

O Salsa TV Launcher **não possui SDKs de análise ou rastreamento** e adota rigorosa privacidade local:
* **HTTPS por Padrão (`network_security_config.xml`)**: Tráfego HTTP sem criptografia desativado globalmente (`cleartextTrafficPermitted="false"`), com exceções pontuais apenas quando necessário.
* **WebView Safe Browsing**: Google Safe Browsing ativado (`EnableSafeBrowsing=true`, `MetricsOptOut=true`).
* **Atualizações OTA Verificadas**: `AppUpdateManager` confere **hash SHA-256** (`version.json`), **nome do pacote** e **certificado de assinatura APK** antes de instalar.
* **Sem permissões amplas de armazenamento/mídia (`Sem MANAGE_EXTERNAL_STORAGE`, `Sem READ_MEDIA_*`)**: Usa o **Photo Picker** e os seletores **SAF** do Android sem permissões, junto com downloads isolados do app (espelhados em `Downloads` via `MediaStore` no Android 10+).

| Permissão | Finalidade |
| :--- | :--- |
| `INTERNET` & `ACCESS_NETWORK_STATE` | Streaming IPTV, painéis Clima/Notícias/Economia/Esportes, catálogo Store e atualizações GitHub OTA. |
| `ACCESS_COARSE_LOCATION` | Localização aproximada opcional (nível de cidade, sem GPS preciso) para o clima local. |
| `RECORD_AUDIO` | Opcional; usado exclusivamente ao acionar a **Busca por Voz (`🎤`)**. |
| `REQUEST_INSTALL_PACKAGES` | Usado apenas quando você instala um APK via **Downloader**, **Store** ou **Atualizador OTA**. |
| `REQUEST_DELETE_PACKAGES` | Usado apenas quando você toca em **Desinstalar** no **Gerenciador de Armazenamento**. |
| `FOREGROUND_SERVICE` & `BIND_VPN_SERVICE` | Usado apenas quando você ativa o **Escudo AdGuard DNS / Proteção Familiar** localmente. |
| `RECEIVE_BOOT_COMPLETED` | Inicia o launcher e restaura o escudo DNS opcional ao ligar o dispositivo. |

---

## 📱 Capturas de Tela

<div align="center">

| Tela Inicial e Brilho Ambiente | Papéis de Parede 4K e Fotos |
| :---: | :---: |
| ![Tela Inicial](docs/screenshots/home_screen.png) | ![Papéis de Parede](docs/screenshots/wallpaper_grid.png) |

| Player IPTV Integrado | Loja (`Store`) |
| :---: | :---: |
| ![Player IPTV](docs/screenshots/iptv_player.png) | ![Loja](docs/screenshots/store_screen.png) |

| Portais de Jogos | Downloader |
| :---: | :---: |
| ![Portais de Jogos](docs/screenshots/gaming_portals.png) | ![Downloader](docs/screenshots/mini_downloader.png) |

| Configurações e Atalhos TV | Protetores de Tela |
| :---: | :---: |
| ![Configurações e Atalhos TV](docs/screenshots/settings_screen.png) | ![Protetores de Tela](docs/screenshots/screensaver_modes.jpg) |

| Central de Notícias | Hub Esportivo |
| :---: | :---: |
| ![Central de Notícias](docs/screenshots/news_center.png) | ![Hub Esportivo](docs/screenshots/sports_hub.png) |

| Painel Econômico | Clima ao Vivo |
| :---: | :---: |
| ![Painel Econômico](docs/screenshots/economic_dashboard.png) | ![Clima ao Vivo](docs/screenshots/weather_screen.png) |

| Busca Universal e por Voz |
| :---: |
| ![Busca Universal e por Voz](docs/screenshots/voice_search.png) |

| Escolha seu Modo de Experiência (TV / Celular) |
| :---: |
| ![Escolha seu Modo de Experiência (TV / Celular)](docs/screenshots/mode_selection.png) |

| Configurações Modo Mobile | Launcher no Modo Mobile |
| :---: | :---: |
| <img src="docs/screenshots/mobile_settings.png" width="280" alt="Configurações Modo Mobile" /> | <img src="docs/screenshots/mobile_home.png" width="280" alt="Launcher no Modo Mobile" /> |

</div>

---

## 📥 Download e Instalação do APK

> ℹ️ **Nota sobre a Plataforma**: O Salsa TV Launcher funciona nativamente em **Android TV, Google TV e TV Boxes** (controle remoto D-Pad) e oferece suporte a **smartphones e tablets Android** com seu **Modo Mobile** integrado (reordenação por toque e arrasto, orientação Retrato/Paisagem/Auto, ícones móveis sem borda e Dock inferior fixa em retrato ou lateral em paisagem). Ferramentas de TV como `Launcher Manager` via ADB local e atalhos de controle remoto são voltadas para TVs; em celulares, defina o launcher pelas configurações padrão de Início do Android.

### Opção 1: Download Direto do APK
Baixe o APK compilado mais recente diretamente na sua Android TV ou celular:

👉 **[Baixar Último APK do Salsa TV Launcher](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)**  
👉 **Link curto externo Downloader (Código AFTVnews `8829018`)**: **[https://aftv.news/8829018](https://aftv.news/8829018)** *(encurtador externo de terceiros)*

### Opção 2: Instalação via ADB
```bash
# Conecte ao IP da sua Android TV
adb connect <ENDERECO_IP_TV>:5555

# Instale o APK
adb install -r salsa-tv-launcher.apk
```

### Opção 3: Definir como Launcher Padrão (`Launcher Manager` via ADB local)
1. Abra **Configurações > Sistema e Atalhos TV** e selecione **Launcher Manager** (ou use as configurações de Início do Android no celular).
2. Siga o assistente de 3 passos: ative **Opções do Desenvolvedor e Depuração de Rede**, toque em **Conectar** e **Definir como HOME**, com aviso de segurança e restauração em 1 clique.

---

## 🎮 Atalhos do Controle Remoto

| Tecla | Ação |
| :--- | :--- |
| **Setas (D-Pad)** | Navegação rápida entre apps, canais e configurações. |
| **OK / Centro** | Abre o app ou reproduz o canal IPTV selecionado. |
| **Toque Longo OK** | Menu de gerenciamento (Reordenar, PIN, Ocultar, Jogos, Info/Desinstalar). |
| **Teclas Numéricas (`0–9`)** | **Troca Rápida**: digite o número do canal na Home, Lista IPTV ou Player (`OK` confirma, `Voltar` edita). |
| **Menu (`☰` Três Linhas)** | Contextual: abre **Configurações** na Home, **Ajustes IPTV** no IPTV (`INFO`/`GUIDE` exibe OSD) e **Mouse Virtual** na Web e Jogos. |
| **Voz / Assistente (`🎤`)** | Abre a Busca por Voz universal. |
| **Botão Configurações** | Abre a Central de Controle ou as Configurações conforme sua preferência. |
| **Botão Voltar** | Retorna à tela anterior ou permanece na Home sem sair ao sistema. |
| **Toque Duplo (`Double-tap • 2×`)** | **Proteção Modo Infantil**: o 1º toque em Configurações, Menu (`☰`), Perfis, IPTV ou `OK` longo mostra aviso de 2s; o 2º abre o PIN. |

---

## 🛠️ Stack Tecnológico

* **Linguagem**: [Kotlin](https://kotlinlang.org/)
* **Framework UI**: [Jetpack Compose (Material 3)](https://developer.android.com/jetpack/compose)
* **Arquitetura**: MVVM + Coroutines & StateFlow
* **Imagens**: [Coil](https://coil-kt.github.io/coil/)
* **Mídia**: [Media3 / ExoPlayer](https://developer.android.com/media/media3)

---

## 📬 Suporte e Contato

O Salsa TV Launcher é uma ferramenta gratuita e útil. Para suporte, dúvidas ou sugestões, entre em contato pelo e-mail 📧 [osamasalsaps@gmail.com](mailto:osamasalsaps@gmail.com).

---

## 📄 Licença e Direitos Autorais

Projetado e desenvolvido por **© Osama Salsa**.  
Este repositório hospeda o APK oficial compilado, documentação multilíngue, registro de alterações, capturas de tela e manifestos OTA verificados (`version.json`).

<div align="center">
  <sub>Feito com ❤️ para uma experiência de launcher limpa, rápida e sem anúncios em todo o mundo.</sub>
</div>
