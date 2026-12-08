[English](README.md) | [العربية](README_ar.md) | [Deutsch](README_de.md) | [Français](README_fr.md) | [Italiano](README_it.md) | [Русский](README_ru.md) | [Español](README_es.md) | **Português** | [Türkçe](README_tr.md) | [Polski](README_pl.md) | [Nederlands](README_nl.md) | [Ελληνικά](README_el.md) | [Bahasa Indonesia](README_id.md) | [Tiếng Việt](README_vi.md) | [ไทย](README_th.md) | [中文](README_zh.md) | [日本語](README_ja.md) | [한국어](README_ko.md) | [हिन्दी](README_hi.md) | [اردو](README_ur.md) | [فارسی](README_fa.md)

<div align="center">

# 📺 Salsa TV Launcher v5.18

**Experimente o futuro do entretenimento doméstico com uma interface de TV moderna, ultrarrápida e cinematográfica.**

[![Android](https://img.shields.io/badge/Platform-Android%20TV-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/tv)
[![Version](https://img.shields.io/badge/Version-5.18-0EA5E9.svg?style=for-the-badge)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Ad-Free](https://img.shields.io/badge/Experience-100%25%20Ad--Free-10B981.svg?style=for-the-badge&logo=adguard)](https://github.com/OsamaSalsa/Salsa-TV-Launcher)
[![Download APK](https://img.shields.io/badge/Download-APK%20Release-FF0055?style=for-the-badge&logo=github)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

### 📥 [Clique aqui para baixar a versão mais recente do APK (Pronto para instalar)](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk)

<br>

<img src="docs/screenshots/home.png" alt="Salsa TV Launcher Main Preview" width="800"/>

</div>

---

## ✨ Visão Geral

O **Salsa TV Launcher** não é apenas mais uma tela inicial; é um ecossistema completo de entretenimento criado do zero para **Android TV e Smart Boxes**. Construído 100% com **Kotlin** e **Jetpack Compose**, o Salsa combina uma estética fluida e cinematográfica em estilo "Glassmorphism" com ferramentas poderosas integradas, como um reprodutor **IPTV / TV ao Vivo** nativo, um **Hub de Jogos na Nuvem**, a **Loja de Aplicativos Salsa** e um **Baixador (Downloader)** para instalação direta de pacotes APK.

Projetado especificamente para controles remotos de TV (navegação D-Pad), cada animação, estado de foco e transição é ajustado para oferecer uma experiência suave a 60 FPS sem travamentos.

---

## 🚀 Principais Recursos

### 🆕 Novidades da Versão 5.18
* **📺 Análise de IPTV M3U mais confiável e erros localizados**: Segue manualmente até 5 redirecionamentos HTTP/HTTPS e relativos, remove o BOM UTF-8, preserva vírgulas em nomes de canais, suporta `#EXTGRP:` e `#EXTVLCOPT` e exibe erros claros nos 21 idiomas.
* **🧭 Estabilidade de ciclo de vida e troca de idioma contínua**: ViewModels vinculados à Activity com limpeza adequada, preservação da tela atual e seção de Configurações ao trocar o idioma, verificação única de atualização por processo e reordenação D-Pad verificada.
* **📦 Versão 5.18 atualizável via GitHub Releases**: Distribuição OTA limpa via **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)** sem manter APK na raiz do repositório.

### 🆕 Novidades da Versão 5.13
* **🌍 Nomes e Blocos Dinâmicos em 21 Idiomas (YouTube, Baixador, TechnoBaldy)**: O `Baixador (Downloader)` passou a chamar-se oficialmente **Baixador (Downloader)** e adapta-se dinamicamente junto com **YouTube**, **TechnoBaldy** e os portais integrados nos 21 idiomas.
* **🧠 Pesquisa Inteligente Multilíngue com Tolerância a Erros e Palavras Semelhantes**: Pesquisa nos 21 idiomas ao mesmo tempo, corrige erros de digitação (`yutube`, `downloder`) e encontra termos semelhantes em Apps, Voz, Loja Salsa e IPTV.
* **📦 Distribuição Limpa via GitHub Releases**: Transferências de APK e atualizações OTA ocorrem diretamente pelo **GitHub Releases (`releases/latest/download/salsa-tv-launcher.apk`)**.

### 🆕 Novidades da Versão 5.10
* **🏠 Solicitação limpa de Launcher Padrão na inicialização (ADB apenas nas Configurações)**: Ao iniciar, o aplicativo solicita apenas a definição como **Launcher Padrão** pelas janelas padrão do Android — sem diálogo ADB na inicialização. O **Gerenciador do Launcher (ADB local)** fica exclusivamente em **Configurações > Sistema e atalhos da TV**.
* **🧸 Proteção por Toque Duplo (`Double-tap`) no Modo Infantil e Guia do Controle**: No Modo Infantil, um toque único em Configurações, Menu (`☰`), Troca de conta, IPTV ou toque longo em `OK` exibe um aviso calmo de **2 segundos**; pressionar duas vezes (`Double-tap`) em 2 segundos abre o PIN — agora documentado no **Guia do Controle Remoto** em todos os 21 idiomas.
* **📁 Permissões de arquivos e armazenamento, papéis de parede e downloads**: Gerencie **Permissões de arquivos e armazenamento** e escolha um **Papel de parede personalizado** dos arquivos do dispositivo tanto nas **Configurações** quanto no **Centro de Controle Rápido**, com salvamento de arquivos gerais em `Downloads` pelo **Baixador (Downloader)**.

### 🆕 Novidades na Versão 3.4
* **🎨 Novo ícone móvel luminoso SalsaTV e banner HD TV / tela inicial**: Visual renovado com ícone adaptativo brilhante do SalsaTV para celulares e banner HD 16:9 nítido para Android TV e tela de inicialização.
* **🧸 Fonte árabe completa no Modo Infantil (`Playpen Sans Arabic`) e posição inicial ajustável**: Tipografia árabe infantil atualizada para a fonte variável completa **Playpen Sans Arabic**, espaçamento inicial padrão alinhado ao Modo Padrão (`450dp`) com redução suave da barra superior ao rolar e controle ao vivo da **Posição inicial dos apps** no Kids Live UI.
* **🎛️ Centro de Controle Rápido compacto**: Removidos subpainéis longos de cores e temas para manter a tela curta, limpa e instantânea, preservando a alternância em um clique de papel de parede e protetor de tela.
* **🏆 Hub Esportivo ao vivo focado em 9 esportes**: Concentrado em **9 esportes principais** (Futebol, Basquete, Tênis, Handebol, Vôlei, Futebol Americano, Hóquei no Gelo, Beisebol e Rugby).
* **⚡ APK mais leve (~5,4 MB), motor 60fps mais fluido e segurança reforçada**: APK reduzido para **~5,4 MB** com compressão WebP de alta qualidade e remoção de mais de 2.100 strings e códigos sem uso; animações de busca por voz na fase de desenho, WebViews protegidas, validação segura de backup (sem PINs, limite de 5 MB) e compatibilidade total para TV e celular.

### 📦 Destaques da Versão 3.2
* **🕒 Proteção de Tela de Relógio Unificada com 8 Temas (Incluindo 4 Temas Kawaii Infantis)**: Todos os relógios reunidos no modo **Relógio**: **Clássico Minimalista**, **Aurora Esmeralda com Reflexo** (com **reflexo espelhado vertical real ao vivo dos dígitos de hora e segundos** alinhado sob a base dos números, atualizando em tempo real e desaparecendo suavemente para baixo), **Anéis de Atividade Tech** (medidores de RAM/Armazenamento/CPU ao vivo), **Cronógrafo Real Dourado** (ponteiros fluidos, mostradores TEMP/RAM/DISK ao vivo e o **emblema dourado com coroa Salsa TV** no mostrador atrás dos ponteiros e como marca d'água translúcida de 15% em tela cheia) e **4 Temas de Despertador Kawaii Infantil** combinados automaticamente com o Modo Infantil.
* **🔐 Permissões Granulares por Perfil para Configurações e Aparência ao Vivo (`Live UI`)**: Configure separadamente por perfil **Configurações e Central de Controle** (Menu, barra superior e Central de Controle) e **Configurações de Aparência ao Vivo** como **Aberto**, **Bloqueado por PIN** ou **Oculto**.
* **🎛️ Central de Controle em Tela Cheia e Aurora Dinâmica Padrão**: **Aurora dinâmica animada** e os dois ícones (**Configurações + Central de Controle**) ativos por padrão, com **seletor de entradas de TV (HDMI / Sintonizador / AV)**, **Bluetooth e dispositivos pareados** e **Configurações essenciais** 100% traduzidos em 21 idiomas.
* **👤 Isolamento Completo por Perfil**: Cada perfil mantém seu próprio **Protetor de Tela**, **cidade manual e unidade °C/°F do Clima** e **ligas e clubes esportivos favoritos**.
* **⚡ Motor 60fps Sem Travamentos, WebViews Reforçados e `m.youtube.com` Fluido**: Recomposições eliminadas mantendo a qualidade máxima dos fundos dinâmicos, reprodução suave no `m.youtube.com`, prevenção de loops infinitos de recarregamento offline, validação rigorosa de domínios YouTube, 100% dos 21 idiomas concluídos e APK mais leve (~5,6 MB).

### 📦 Destaques da Versão 3.15
* **🏆 Central Esportiva Multiesportes ao Vivo (10 Esportes — 365Scores)**: A tela de Futebol evoluiu para uma **Central Completa com 10 Esportes**: **Futebol** (página principal padrão), **Basquete** (NBA, EuroLeague), **Tênis** (ATP/WTA), **Handebol**, **Vôlei**, **Futebol Americano** (NFL), **Hóquei no Gelo** (NHL), **Beisebol** (MLB), **Rugby** e **Críquete** — com placares ao vivo, probabilidades, filtros de campeonatos, classificações, líderes, notícias, **fundos animados dinâmicos dedicados a cada esporte** e suporte ao **Protetor de Tela Esportivo**.
* **🌌 Fundos Dinâmicos Animados & 9 Paletas Aurora**: Fundos **Dynamic Aurora Live** acelerados por GPU com **9 paletas de cores** e fundos animados dedicados na **Tela Inicial**, **Modo Infantil**, **Notícias**, **Central Esportiva**, **Economia** e **Texto em Transmissão**.
* **🧸 Ajustes no Modo Infantil (`Kids Mode`), Cartões Pastel & IPTV Compacto**: Mantém o **ícone circular de Perfil** visível na barra superior ao rolar, dá aos canais favoritos **tons pastel claros e nítidos** combinando com a borda, simplifica as **Configurações Live UI Infantis** e usa **setas compactas de canal anterior/próximo** no player IPTV infantil.
* **📊 Barra de Informações Técnicas ao Vivo & Resumo Superior ao Rolar**: Painel em tempo real (**Dispositivo, Rede, RAM, Armazenamento, CPU, Temperatura, Tempo ativo, Bluetooth, Energia**) com **resumo compacto de 3–4 métricas dinâmicas** exibido na barra superior ao rolar.
* **🌤️ Clima Progressivo em 3 Estágios & Busca Limpa de Cidades**: Transição fluida em 3 etapas (clima atual, previsão de 7 dias, detalhes por hora) com busca direta e GPS sem cidades sugeridas.
* **📰 Cartões de Notícias Expandidos & Leitor de Voz no Protetor**: Remoção do bloco sobreposto «Próxima notícia» e do rodapé de atualização para ampliar fotos e manchetes com navegação D-Pad; o **Leitor de Voz (TTS)** segue integrado às Notícias e ao Protetor de Tela.
* **🎬 Títulos Oficiais Localizados do YouTube & 5 Vídeos Ambientais**: **5 streams pré-definidos** via `m.youtube.com` (além de vídeos locais USB/`Media3`) armazenando **títulos originais** e **traduções oficiais do YouTube** no idioma do app — sem IA e sem chaves API no APK.
* **🌐 Novos Atalhos Web (`TechnoBaldy`, `YouTube Kids TV`) & Segurança Zero-Key**: Adicionados **TechnoBaldy** e **YouTube Kids TV**, removendo qualquer `API_KEY` / `GEMINI_API_KEY` do `BuildConfig`.

### 📦 Destaques da Versão 3.1
* **🧸 Modo Infantil (`Kids Mode`) e 4 Temas Infantis Hospedados no GitHub (`Unicórnio Arco-Íris`, `Jardim Mágico`, `Explorador Espacial`, `Selva dos Dinos`)**: Crie perfis infantis protegidos com um **PIN obrigatório de 4 dígitos** (definido na criação) para abrir as Configurações ou menus de edição. Exibe uma barra superior com **apenas Configurações** (Relógio, Clima, Data e botão Configurações), fontes **Playpen Sans Arabic** / **Comic Relief**, ícones originais e banners de TV intactos, **Proteção Familiar DNS** ativada automaticamente e **4 temas infantis** com papéis de parede `1920×1080` baixados diretamente do GitHub (`/kids_themes/`).
* **🛒 Salsa Store 100% Ao Vivo (Sem Nomes de Apps Armazenados Localmente)**: Removemos todos os catálogos armazenados dentro do aplicativo — a **Salsa Store** busca nomes, ícones, descrições e links de download ao vivo online toda vez que é aberta, mantendo o layout nativo por categorias de TV com **Navegadores de Internet** em primeiro lugar, seguidos por **Redes Sociais** e depois as demais categorias.
* **⌨️ Teclado Virtual Automático em Campos de Pesquisa e Texto na Web (Exceto YouTube)**: Ao clicar em qualquer campo de texto ou busca (`<input>`, `<textarea>`, `contenteditable` ou caixa de pesquisa) dentro de sites e aplicativos web, o navegador abre automaticamente a barra nativa de digitação e o teclado padrão do Android TV, enviando o texto diretamente para a página (com exceção do **YouTube**, que utiliza seu próprio teclado integrado).
* **🔐 Sistema de PIN por Perfil, Confirmação Dupla Oculta, Bloqueio de Entrada e `Master PIN` Admin**: Removido qualquer PIN padrão (`1234` não existe mais). Antes de bloquear aplicativos, seções ou categorias IPTV, é necessário criar um PIN de 4 dígitos **digitando-o duas vezes para confirmar**. O PIN fica sempre oculto (`••••`), alterar ou remover exige o PIN atual, cada perfil possui **Bloqueio de entrada com PIN**, e o perfil **`Main` é o Administrador (`Admin`)** (não pode ser excluído), cujo PIN funciona como **`Master PIN Code`** para acessar ou editar qualquer perfil caso o código seja esquecido.
* **🎙️ Maior Confiabilidade na Pesquisa por Voz no Android TV**: Conexão direta ao serviço de voz do Android TV (`katniss`) com maior tolerância para microfones de controle Bluetooth e nova tentativa automática.
* **🏠 `Launcher Manager` Integrado (HOME Padrão via ADB Local — Sem PC ou Celular Externo)**: Defina o Salsa TV Launcher como seu launcher HOME padrão permanente diretamente de dentro do aplicativo via ADB local (`127.0.0.1:5555`) com autenticação de chave RSA persistente, assistente em 3 passos (`cmd package set-home-activity` com fallback `pm`), verificação imediata, restauração do launcher original em 1 clique e seletor do sistema como alternativa (**Configurações > Sistema e Atalhos da TV > Launcher Manager**).
* **👤 Perfis Multiusuário, Cor de Destaque Dinâmica por Usuário e Isolamento (`Profiles / Users`)**: Crie vários perfis independentes para a família — cada um com sua própria **Cor de Destaque Dinâmica do Tema** (8 tons de alto contraste calibrados para TV que substituem dinamicamente a cor amarela/dourada na saudação, ícones da Tela Inicial [Apps, Jogos, Web, IPTV], Configurações, IPTV e bordas de foco), sua própria **Aparência e Papel de Parede**, **Protetor de Tela**, **Idioma**, **Favoritos e Ordem de Canais IPTV**, **Ordem de Apps / Web / Jogos**, **PIN opcional de 4 dígitos** e **controle por seção** (Mostrar, Bloquear com PIN ou Ocultar **IPTV**, **Apps**, **Web** ou **Jogos**).
* **🔢 Troca Rápida de Canal por Números (`0–9`) e Emblemas de Alto Contraste**: Digite o número de qualquer canal no controle remoto a partir da Tela Inicial, lista IPTV ou player ao vivo para saltar instantaneamente — com emblemas numéricos nítidos de alto contraste (dígitos pretos sobre fundo branco translúcido).
* **🎞️ Protetor de Tela de Vídeo Local do Dispositivo / USB (`Media3 / ExoPlayer`)**: Além das transmissões limpas em tela cheia via `m.youtube.com` sem sobreposições, selecione qualquer arquivo de vídeo local na TV ou pendrive USB via seletor seguro sem permissões (`SAF`) para reprodução contínua em tela cheia.
* **📡 Protetor de Tela de Texto Broadcast (12 Temas Animados, Fundos Escuros Dinâmicos e Leitor de Voz)**: 12 temas estilo estúdio — 6 clássicos mais 6 novos temas criativos (**Aurora Silk**, **Synthwave 80s**, **Cosmic Orbit**, **Royal Arabesque**, **Audio Studio Equalizer**, **Crystal Prism Hologram**) — com animações, layouts e **fundos escuros dinâmicos exclusivos para cada tema** com sombras coloridas contrastantes + pré-visualizações ao vivo nas Configurações, linhas editáveis (`3–15s`), **Leitor de Voz (TTS)** que aguarda o fim da narração antes de avançar e música ambiente ou MP3 local opcional.
* **📺 Recuperação Inteligente de Erro IPTV (`Próximo Canal` + 15s) e Presente Secreto 3× OK**: Quando um canal IPTV falha, exibe um aviso limpo com apenas uma opção focada (**Próximo Canal**) e uma **contagem regressiva de 15 segundos** que tenta novamente o mesmo canal. Além disso, pressionar `OK` 3 vezes no cartão IPTV vazio desbloqueia listas integradas com uma animação comemorativa de presente.
* **🛒 Categorias Topo na Salsa Store e Vídeo Limpo `m.youtube.com`**: A **Salsa Store** prioriza **Navegadores Web** e **Redes Sociais** no topo do catálogo de 9 categorias de utilitários e players verificados para Android TV (com fallback offline); o protetor de tela em vídeo reproduz sempre em tela cheia via `m.youtube.com` sem textos ou sobreposições na tela.
* **🎨 Ajustes Visuais ao Vivo (`Live UI Settings`) — Formato de Hora Direto**: Barra flutuante na Tela Inicial agora com seletor direto de **Formato de Hora** (**`24h • 22:00`** vs **`12h • AM/PM`**) ao lado do tamanho do relógio e formato da data, além de prévia em tempo real de papéis de parede 4K, brilho, altura dos apps, grade, transparência, saudações, clima, filtro noturno, Material You e modo leve.
* **🖥️ Protetor de Tela com Painéis, Leitor de Voz e Música Unificada Cristalina**: Exiba **Clima**, **Notícias**, **Economia**, **Esportes** ou **Alternar Tudo**; o modo Notícias conta com **Leitor de Voz (TTS)** que conclui a leitura dos 6 itens antes de trocar de tela, e todos os painéis compartilham as mesmas faixas musicais nítidas (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**, ambientes e MP3) com redução automática durante a fala.
* **🌙 Tempo Padrão do Protetor de Tela de 10 Minutos**: Tempo padrão de inatividade atualizado para **10 minutos** (ajustável: 2, 5, 10, 15, 30 min ou Desativado).
* **🖱️ Mouse Virtual de Borda a Borda, Botão Menu Contextual (`☰`) e Versão na Tela Inicial**: O cursor virtual em portais web e jogos HTML5 alcança perfeitamente as bordas superior e inferior; o botão **Menu (`☰` Três Linhas)** abre **Configurações** na Tela Inicial, **Configurações IPTV** no IPTV e alterna o **Mouse Virtual** em portais web/jogos; toque longo confiável no `OK`; novo ícone compacto da **Salsa Store**; indicador `v3.0` e **atualizações OTA via GitHub**.
* **🌐 Central com 4 Painéis ao Vivo, Portais Web & Motor v3.0 em 21 Idiomas**: Acesso direto a **Clima**, **Notícias** (21 idiomas, 5 seções), **Economia e Mercados** e **Central Multiesportes 10 Esportes (365Scores)**, portais padrão (**TechnoBaldy**, **YouTube TV**, **YouTube Kids TV**, **Google**, **CrazyGames**, **Poki**, **Playhop**, **EasyGames**), barra superior responsiva e motor v3.0 a 60 FPS.

### 🖥️ 1. Tela Inicial Cinematográfica e Dinâmica
* **Foco Inteligente com Zoom:** Os cartões ganham vida ao receber foco com bordas iluminadas, elevação suave e escalonamento dinâmico.
* **Cabeçalho Contextual e Clima ao Vivo:** Exibe saudações poéticas de acordo com o horário do dia, relógio em tempo real (12h/24h), status de rede (Wi-Fi / Ethernet) e condições meteorológicas locais ao vivo.
* **Favoritos e Fixação Rápida:** Fixe seus aplicativos favoritos na barra de acesso rápido ou reorganize-os instantaneamente.
* **Suporte a 21 Idiomas (LTR e RTL):** Totalmente localizado em **21 idiomas**, incluindo Português, Inglês, Árabe, Alemão, Francês, Italiano, Russo, Espanhol, Turco, Polonês, Holandês, Grego, Indonésio, Vietnamita, Tailandês, Chinês, Japonês, Coreano, Hindi, Urdu e Persa.

<div align="center">
  <img src="docs/screenshots/home_screen.png" alt="Home Screen" width="48%"/>
  <img src="docs/screenshots/wallpaper_grid.png" alt="Wallpaper and Grid" width="48%"/>
</div>

---

### 📺 2. Reprodutor IPTV e TV ao Vivo Integrado
* **Suporte a Listas M3U / M3U8:** Adicione suas próprias listas de reprodução ou explore os canais globais pré-carregados.
* **Reprodução Nativa com ExoPlayer (Media3):** Troca rápida de canais com suporte a streams HLS e DASH.
* **Filtro por Categorias e Busca:** Filtre canais por Esportes, Notícias, Filmes, Infantil ou pesquise instantaneamente.
* **Favoritos de Canais:** Salve seus canais mais assistidos para acesso com um único clique na tela inicial.

<div align="center">
  <img src="docs/screenshots/iptv_player.png" alt="IPTV Player" width="750"/>
</div>

---

### 🛍️ 3. Salsa Store (Loja de Aplicativos para TV)
* **Catálogo Curado para Android TV:** Baixe e instale os melhores aplicativos de streaming, players de mídia, navegadores e utilitários otimizados para TV sem precisar de uma conta do Google.
* **Download e Instalação Direta:** Barras de progresso em tempo real com acionamento automático do instalador de pacotes do sistema.

<div align="center">
  <img src="docs/screenshots/aura_store.png" alt="Salsa Store" width="750"/>
</div>

---

### 🎮 4. Portais de Jogos na Nuvem e Web Apps
* **Jogue Sem Console:** Acesso direto com um clique ao **Xbox Cloud Gaming**, **NVIDIA GeForce NOW**, **Amazon Luna** e portais de jogos retrô/web.
* **Otimizado para Gamepads:** Conecte seu controle Bluetooth e transforme sua TV em uma central de jogos completa.

<div align="center">
  <img src="docs/screenshots/gaming_portals.png" alt="Gaming Portals" width="750"/>
</div>

---

### 📥 5. Baixador (Downloader) e Sideloader por Código/URL
* **Download por URL ou Código Curto:** Digite qualquer link direto de arquivo `.apk` ou código numérico curto usando o teclado na tela amigável ao controle remoto.
* **Histórico de Downloads:** Gerencie, reinstale ou exclua arquivos APK baixados anteriormente com facilidade.

<div align="center">
  <img src="docs/screenshots/mini_downloader.png" alt="Baixador (Downloader)" width="750"/>
</div>

---

### 🎨 6. Personalização Profunda e Controle Parental
* **Papéis de Parede 4K e Temas:** Escolha entre dezenas de papéis de parede de alta definição (Natureza, Espaço, Abstrato, Cyberpunk, Minimalista) ou defina uma imagem personalizada da memória interna/USB.
* **Modo do Ícone da Barra Superior:** Escolha exibir o ícone da **Central de Controle Rápido**, pular a Central de Controle e mostrar o ícone de **Configurações Diretas**, ou **Mostrar Ambos Juntos** na Tela Inicial.
* **Formatos de Data dos EUA e Internacionais:** Suporte para formato americano (`MM/dd/yyyy`, `MMMM d, yyyy`, `EEEE, MMMM d, yyyy`, `EEE, MMM d`), Internacional (`dd/MM/yyyy`), ISO (`yyyy-MM-dd`), Europeu (`dd.MM.yyyy`) ou oculto.
* **Escala de Interface, Cores Dinâmicas (Material You) e Apps Sideloaded:** Ajuste o número de colunas, transparência dos cartões (10%–100%), ative **Cores Dinâmicas Material You**, e alterne entre mostrar apenas apps de TV ou **todos os apps Android instalados (incluindo APKs de celular)**.
* **Protetor de Tela Cinematográfico (`m.youtube.com`), Vídeos Personalizados e Apresentação de Fotos (`Slideshow`):** Reproduz vídeos em tela cheia de forma limpa via `m.youtube.com` sem texto ou sobreposições, permite adicionar vídeos do YouTube com **pré-visualização imediata**, ou exibir fotos de uma pasta (Memória/USB) ou galerias 4K com tempo ajustável (`5s`–`5m`), movimento **Ken Burns / Zoom Suave / Estático**, 6 transições, 7 efeitos de partículas (**Neve ❄️**, **Vaga-lumes ✨**, **Chuva 🌧️**, **Folhas de Outono 🍂**, **Sakura 🌸**, **Estrelas ⭐**, **Bokeh 🔮**), relógio de canto e faixas musicais nítidas (**Bossa Nova**, **Smooth Jazz**, **Calm Ocean Waves**, **Classic Chillout**) ou MP3 personalizado.
* **Gerenciador de Armazenamento de Apps e 10 Atalhos do Sistema (com `Launcher Manager`):** Visualize todos os aplicativos instalados ordenados pelo tamanho (`MB`), abra informações do sistema ou **desinstale aplicativos diretamente** para liberar espaço, além de 10 atalhos rápidos (**Launcher Manager**, **Opções do Desenvolvedor**, Wi-Fi, Ethernet, Tela, Som, Data/Hora, Configurações, Info do App e Armazenamento).
* **Escudo DNS de Modo Duplo (AdBlock + Proteção Familiar com PIN) e Bloqueio por PIN:** Escolha entre bloqueio de anúncios/rastreadores ou **Modo Família** (**sair do Modo Família exige estritamente o PIN de 4 dígitos**) e proteja aplicativos ou categorias IPTV com PIN.
* **Pesquisa por Voz Universal (`🎤`), Favoritos Web Inteligentes e Multi-Lista IPTV:** Busca por voz integrada, **múltiplas listas M3U** com barra de informações IPTV interativa (`OK` com carrossel de canais `◀ / ▶` e EPG), favoritos web com ícones HD automáticos e **YouTube TV Leanback**, fila de apps recentes e atualizador OTA verificado via GitHub.

> ⚠️ **Nota Importante sobre o Modo Infantil / Proteção Familiar:** A saída dentro do launcher é protegida por PIN. Contudo, **um launcher sozinho não pode impedir que uma criança saia por outro app ou pelo botão `Home`**, a menos que você defina o **Salsa TV Launcher** como **Launcher Padrão** e também bloqueie as **Configurações do Sistema** com PIN.

---

## 📱 Capturas de Tela

<div align="center">

| Configurações e Atalhos da TV | Modos de Protetor de Tela |
| :---: | :---: |
| *![Configurações e Atalhos da TV](docs/screenshots/settings_screen.png)* | *![Modos de Protetor de Tela](docs/screenshots/screensaver_modes.jpg)* |

| Centro de Notícias | Hub Esportivo ao Vivo |
| :---: | :---: |
| *![Centro de Notícias](docs/screenshots/news_center.png)* | *![Hub Esportivo ao Vivo](docs/screenshots/sports_hub.png)* |

| Painel Econômico | Clima ao Vivo |
| :---: | :---: |
| *![Painel Econômico](docs/screenshots/economic_dashboard.png)* | *![Clima ao Vivo](docs/screenshots/weather_screen.png)* |

| Busca Universal e por Voz |
| :---: |
| *![Busca Universal e por Voz](docs/screenshots/voice_search.png)* |

</div>

---

## 🛡️ Segurança e Transparência de Permissões

* **HTTPS por Padrão (`network_security_config.xml`)**: O tráfego HTTP sem criptografia é desativado globalmente (`cleartextTrafficPermitted="false"`), com exceções restritas apenas onde necessário.
* **Navegação Segura WebView Ativa**: Google Safe Browsing ativado (`EnableSafeBrowsing=true`) sem coleta de telemetria (`MetricsOptOut=true`).
* **Atualizações OTA Verificadas**: Antes de instalar qualquer atualização do GitHub, o `AppUpdateManager` valida o hash **SHA-256** (`version.json`), o **nome do pacote** e o **certificado de assinatura do APK**.
* **Sem permissão ampla de todos os arquivos (`Sem MANAGE_EXTERNAL_STORAGE`)**: Nunca solicita `MANAGE_EXTERNAL_STORAGE`; usa seletores **SAF** junto com permissões opcionais de mídia/armazenamento (`READ_MEDIA_IMAGES` / `VIDEO` / `AUDIO`, `READ_EXTERNAL_STORAGE` ≤ API 32, `WRITE_EXTERNAL_STORAGE` ≤ API 29) gerenciáveis nas **Configurações** e no **Centro de Controle** para papéis de parede personalizados e downloads.
* **Motivo de Cada Permissão**: `INTERNET`/`ACCESS_NETWORK_STATE` (IPTV, painéis, loja, OTA), `ACCESS_COARSE_LOCATION` opcional (clima aproximado da cidade), `RECORD_AUDIO` opcional (somente na Busca por Voz `🎤`), `REQUEST_INSTALL_PACKAGES`/`REQUEST_DELETE_PACKAGES` (somente por ação direta do usuário), `BIND_VPN_SERVICE` (escudo local AdGuard DNS) e `RECEIVE_BOOT_COMPLETED`.

---

## 🎮 Guia de Atalhos do Controle Remoto

O Salsa TV Launcher foi projetado para ser controlado sem esforço com qualquer controle remoto padrão de Android TV:

| Botão no Controle | Onde Usar | Ação Executada |
| :--- | :--- | :--- |
| **Botão OK / Selecionar (Toque Curto)** | Qualquer aplicativo ou cartão | Abre o aplicativo, canal ou portal selecionado. |
| **Botão OK / Selecionar (Pressão Longa)** | Sobre um aplicativo ou canal | Abre o **Menu de Opções Rápidas** (Mover, Ocultar, Bloquear com PIN, Categoria de Jogos, Info do App, Desinstalar). |
| **Teclas Numéricas (`0–9`)** | Tela Inicial • Lista IPTV • Player | **Troca Rápida de Canal**: digite o número do canal para ir diretamente a ele (`OK` confirma, `Voltar` corrige). |
| **Botão Menu (☰ Três Linhas)** | Conforme a tela atual | Na **Tela Inicial** abre **Configurações**, no **IPTV** (lista e player) abre **Configurações de IPTV** (`INFO`/`GUIDE` alterna a barra do canal) e em **Portais Web / Jogos** alterna o **Mouse Virtual**. |
| **Botão de Voz / Google Assistant (🎤)** | Em qualquer lugar do Launcher | Abre a **Busca Universal por Voz** do Salsa para pesquisar aplicativos, canais IPTV ou executar comandos de voz. |
| **Botões Direcionais (D-Pad)** | Em todo o aplicativo | Navega suavemente entre categorias, aplicativos, canais e controles de reprodução. |
| **Botão Voltar (Back)** | Dentro de janelas/players | Fecha menus abertos, sai do player em tela cheia ou retorna ao topo da tela inicial. |
| **Toque duplo (`Double-tap • 2×`)** | Modo Infantil • Configurações • Perfis • Menus | O 1º toque exibe um aviso calmo de 2 segundos; pressione duas vezes (`Double-tap`) em até 2s para abrir o PIN de proteção. |

> 💡 **Dica:** Você também pode consultar este guia completo de botões diretamente dentro do aplicativo em **Configurações > Guia do Controle Remoto**.

---

## 🛠️ Arquitetura e Tecnologias

* **Linguagem:** 100% [Kotlin](https://kotlinlang.org/) com Coroutines e StateFlow.
* **Interface (UI):** 100% [Jetpack Compose](https://developer.android.com/jetpack/compose) + Material Design 3 adaptativo para TV.
* **Arquitetura:** MVVM (Model-View-ViewModel) com separação limpa de estado (`UiState`).
* **Reprodução de Mídia:** [AndroidX Media3 / ExoPlayer](https://developer.android.com/guide/topics/media/media3) para streams HLS/M3U8.
* **Carregamento de Imagens:** [Coil](https://coil-kt.github.io/coil/) com cache em disco e memória otimizado.
* **Rede e Clima:** OkHttp + API Open-Meteo para dados meteorológicos precisos sem necessidade de chave de API.

---

## 📦 Instalação

> ℹ️ **Nota de Plataforma**: O Salsa TV Launcher foi projetado principalmente para **Android TV, Google TV e TV Boxes** controlados por controle remoto (`D-Pad`). *(O suporte para telas pequenas móveis/toque está atualmente em fase **experimental / em desenvolvimento**).*

### Método 1: Download Direto do APK (Recomendado)
1. Baixe o arquivo [`salsa-tv-launcher.apk`](https://github.com/OsamaSalsa/Salsa-TV-Launcher/releases/latest/download/salsa-tv-launcher.apk).
   👉 **[Código Curto Downloader / Link Direto: aftv.news/8829018](http://aftv.news/8829018)**
2. Transfira para sua Android TV via pendrive USB, aplicativo *Send Files to TV* ou *Downloader*.
3. Instale o APK e conceda as permissões solicitadas.
4. Pressione o botão **Home** no seu controle remoto e selecione **Salsa TV Launcher** como seu aplicativo inicial padrão (**"Sempre"**).

### Método 2: Instalação via ADB
```bash
adb connect <IP_DA_SUA_TV>:5555
adb install -r salsa-tv-launcher.apk
```

---

## 📄 Licença e Direitos Autorais

Projetado e desenvolvido por **© Osama Salsa**.  
Este repositório hospeda o APK oficial compilado, documentação multilíngue, capturas de tela e manifestos de atualização OTA verificados (`version.json`).
