# 🥊 MyatoMusic — Anime Edition

<p align="center">
  <img src="assets/app-icons/myatomusic-the-boxer.png" width="128" height="128" alt="MyatoMusic Logo" />
</p>

<p align="center">
  <strong>Aplicativo profissional de reprodução de música offline para Android com estética inspirada em <em>The Boxer</em> e sistema completo de 20 temas de animes.</strong>
</p>

<p align="center">
  <a href="https://github.com/myatodev/myatomusic/actions/workflows/android-release.yml"><img src="https://img.shields.io/github/actions/workflow/status/myatodev/myatomusic/android-release.yml?branch=main&label=Build%20Status&style=for-the-badge" alt="Build Status" /></a>
  <a href="https://github.com/myatodev/myatomusic/releases/latest"><img src="https://img.shields.io/github/v/release/myatodev/myatomusic?label=Vers%C3%A3o%20Atual&color=E50914&style=for-the-badge" alt="Versão Atual" /></a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%2B)-00C853?style=for-the-badge&logo=android" alt="Android" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4D7CFF?style=for-the-badge" alt="Compose" />
  <img src="https://img.shields.io/badge/Licen%C3%A7a-MIT-blue?style=for-the-badge" alt="Licença" />
</p>

---

<p align="center">
  <a href="https://github.com/myatodev/myatomusic/releases/latest/download/MyatoMusic-release.apk">
    <img src="https://img.shields.io/badge/📥%20BAIXAR%20MYATOMUSIC%20APK-E50914?style=for-the-badge&logo=android&logoColor=white" alt="Baixar APK" />
  </a>
  &nbsp;&nbsp;&nbsp;&nbsp;
  <a href="https://github.com/myatodev/myatomusic/releases">
    <img src="https://img.shields.io/badge/📋%20VER%20TODAS%20AS%20VERSÕES-1A1A22?style=for-the-badge" alt="Ver Todas as Versões" />
  </a>
</p>

---

## 🌟 Destaques do MyatoMusic

### 1. 🥊 Identidade Visual — *The Boxer* (Yu)
- **Tema padrão inspirado no manhwa/anime *The Boxer*:** Estética sombria, agressiva e minimalista em preto, vermelho, cinza e branco.
- **Arte do personagem Yu** com olhos e luvas vermelhas brilhantes como destaque da tela inicial e do player full screen.
- Efeitos visuais inspirados em páginas de mangá e iluminação carmesim premium.

### 2. 🎭 Sistema de 20 Temas de Anime & Ícones Dinâmicos
Mude completamente a aparência do app com um único toque! Cada tema altera:
- Paleta de cores completa da interface (Material Design 3 dinâmico).
- **Ícone real do aplicativo na tela inicial do Android** via `Activity-Alias` nativo!
- Papel de parede, brilhos e elementos visuais próprios.

#### Catálogo de Animes:
1. **The Boxer** — Yu *(Tema Padrão)*
2. **Solo Leveling** — Sung Jin-Woo
3. **Jujutsu Kaisen** — Gojo & Sukuna
4. **Demon Slayer** — Tanjiro & Nezuko
5. **Attack on Titan** — Eren Yeager
6. **Naruto** — Naruto & Sasuke
7. **One Piece** — Monkey D. Luffy
8. **Bleach** — Ichigo Kurosaki
9. **Chainsaw Man** — Denji
10. **Dragon Ball** — Goku
11. **Death Note** — Light & L
12. **Hunter x Hunter** — Gon & Killua
13. **Frieren** — Frieren
14. **My Hero Academia** — Deku
15. **Tokyo Ghoul** — Kaneki
16. **One Punch Man** — Saitama
17. **Blue Lock** — Isagi
18. **Black Clover** — Asta
19. **Ranma ½** — Ranma
20. **The Apothecary Diaries** — Maomao

---

### 3. 🎚️ Equalizador Profissional & Reverb Effects (DSP Real)
- **Equalizador de 5 bandas:** 60 Hz, 230 Hz, 910 Hz, 3.6 kHz e 14 kHz.
- **Presets de Estúdio:** Normal, Rock, Pop, Hip-Hop, Eletrônica, Clássico, Jazz, Vocal, Bass Boost e Personalizado.
- **Bass Boost & Som 3D:** Reforço dinâmico de graves e virtualizador espacial.
- **Reverb Effects com 9 Modos Acústicos:**
  - *Room, Studio, Hall, Cathedral, Plate, Arena, Vocal Reverb, Ambient e Custom.*
- **Comparação A/B em Tempo Real:** Botão de bypass para alternar instantaneamente entre o áudio original e o áudio processado.
- **Espectro de Frequências Animado:** Barras que reagem ao ritmo da música em tempo real.

---

### 4. 🎵 Reprodução 100% Offline
- **Sem login e sem necessidade de conexão com a internet.**
- **Formatos suportados:** MP3, WAV, FLAC, AAC, M4A e OGG.
- **Importador de áudio do sistema:** Selecione múltiplos arquivos diretamente da memória do celular.
- **Playlists ilimitadas:** Criação, edição, duplicação e playlist automática de *Músicas Curtidas*.
- **Medidor de armazenamento:** Acompanhe o espaço utilizado pelas suas músicas offline.

---

### 5. ⚙️ Configurações Avançadas & Atualizações
- **Personalização de Ícone:** Escolha livremente entre o ícone do tema ativo ou o ícone padrão MyatoMusic.
- **Temporizador de Desligamento (Sleep Timer):** 15 min, 30 min, 45 min, 60 min com fade out suave de volume.
- **Feedback Tátil & Sonoro:** Vibração e efeitos sonoros opcionais para toques e favoritos.
- **Intensidade das Animações:** Três modos configuráveis (*Econômica, Normal e Cinematográfica*).
- **Verificação de Atualizações Integrada:** O aplicativo consulta as releases do GitHub e notifica quando uma nova versão estiver disponível para download direto.

---

## 🛠️ Tecnologias Utilizadas

- **Linguagem:** Kotlin 100%
- **Interface:** Jetpack Compose (Material Design 3)
- **Persistência de Dados:** Room Database (SQLite) com Flow reativo
- **Processamento de Áudio:** Android `MediaPlayer`, `Equalizer`, `BassBoost`, `Virtualizer` e `PresetReverb`
- **Carregamento de Imagens:** Coil Compose
- **Ícones do Sistema:** Android `activity-alias` e `PackageManager`
- **CI/CD:** GitHub Actions (`.github/workflows/android-release.yml`)

---

## 🚀 Como Compilar e Distribuir pelo GitHub

### 1. Clonar o Repositório
```bash
git clone https://github.com/myatodev/myatomusic.git
cd myatomusic
```

### 2. Compilar Localmente (Debug ou Release)
```bash
# Compilar APK de desenvolvimento:
./gradlew :app:assembleDebug

# Compilar APK de release:
./gradlew :app:assembleRelease
```
O APK compilado estará localizado em:
`app/build/outputs/apk/release/app-release.apk` ou `app/build/outputs/apk/debug/app-debug.apk`.

### 3. Configurar Assinatura no GitHub Actions
Para que o GitHub Actions gere releases oficiais assinadas automaticamente, adicione as seguintes **Repository Secrets** em `Settings > Secrets and variables > Actions`:

| Secret | Descrição |
| :--- | :--- |
| `MYATOMUSIC_KEYSTORE_BASE64` | Conteúdo do arquivo `.jks` codificado em Base64 |
| `MYATOMUSIC_KEYSTORE_PASSWORD` | Senha da Keystore |
| `MYATOMUSIC_KEY_ALIAS` | Alias da chave de assinatura |
| `MYATOMUSIC_KEY_PASSWORD` | Senha do Alias da chave |

> **Nota:** O workflow nunca gera APKs sem assinatura:
> - **APK de Teste (`MyatoMusic-debug.apk`):** Sempre compilado e assinado automaticamente para testes instaláveis via artefato do GitHub Actions.
> - **APK Oficial (`MyatoMusic-release.apk`):** Compilado, assinado com sua Keystore permanente e publicado no GitHub Releases assim que os 4 Secrets acima estiverem configurados.
>
> Caso ainda não possua uma keystore permanente de produção, gere-a **apenas uma vez** localmente (nunca envie o `.jks` para o repositório):
> ```bash
> keytool -genkey -v -keystore myatomusic-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
> base64 -w 0 myatomusic-release.jks
> ```

### 4. Publicar uma Nova Versão
Crie uma nova tag git e envie para o repositório:
```bash
git tag v1.0.1
git push origin v1.0.1
```
O workflow do GitHub Actions será disparado, compilará o aplicativo, validará assinatura e certificado com `apksigner`, gerará o checksum SHA-256 e publicará o arquivo `MyatoMusic-release.apk` automaticamente no GitHub Releases!

---

## 📱 Instalação no Dispositivo Android

1. Baixe o arquivo [`MyatoMusic-release.apk`](https://github.com/myatodev/myatomusic/releases/latest/download/MyatoMusic-release.apk) diretamente da [versão mais recente no GitHub Releases](https://github.com/myatodev/myatomusic/releases/latest).
2. Abra o arquivo `.apk` baixado no gerenciador de arquivos do celular.
3. Se solicitado, autorize a instalação de fontes desconhecidas para o navegador ou gerenciador de arquivos.
4. Toque em **Instalar** e aproveite sua experiência musical com os melhores temas de anime!

---

## 📋 Histórico de Atualizações

As novas versões são publicadas e versionadas automaticamente pelo GitHub Actions, preservando o histórico completo na [página de Releases](https://github.com/myatodev/myatomusic/releases).

- **v1.0.x (Releases Automáticas):**
  - Pipeline CI/CD corrigido com configuração nativa do Android SDK 36, Gradle 9.3.1, testes unitários automáticos e verificação de assinatura via `apksigner`.
  - Geração de APK Universal Release (`MyatoMusic.apk`) com hash de verificação `SHA-256` e publicação automática no GitHub Releases.
- **v1.0.0 (Lançamento Inicial):**
  - Identidade visual principal *The Boxer (Yu)*, catálogo com 20 temas de anime e troca automática do ícone do aplicativo no Android.
  - Player 100% offline com equalizador de 5 bandas, reverb DSP com 9 presets, playlists ilimitadas, músicas curtidas e persistência local via Room Database.

---

<p align="center">
  Desenvolvido com paixão para fãs de anime e música de alta fidelidade.
  <br>
  <strong>MyatoMusic — Champion's Rhythm</strong>
</p>
