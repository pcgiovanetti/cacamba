**English** | [Português](#português)

# Bucket Launcher

**Every version in one bucket.** Formerly called Caçamba.

**A free, unofficial, Minecraft-compatible client and launcher for Linux, Windows and Android, written from scratch in Rust.**

> NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.

> **Made with AI.** The code, texts and animations were written with an artificial intelligence (Claude, by Anthropic), following the author's ideas, decisions and testing.

> **Signing in with Microsoft works.** Mojang has given Bucket Launcher access to its sign-in service, so you can sign in directly in the launcher.
> - **Android:** the direct sign-in was tested on a computer, not yet on a phone.
> - **Linux and Windows:** signing in through ViaProxy is still there as a second option.

- **You need to own Minecraft: Java Edition.** Players sign in with their own Microsoft account. Offline or pirated accounts are not supported.
- **No Minecraft files are included.** Textures and sounds are read from the player's own copy of the game, or downloaded directly from Mojang's servers after the account is confirmed.
- **Your password is only typed on Microsoft's page.** Bucket Launcher never sees it.
- Free.
- Joins servers from beta 1.7.3 to 26.4.1 ([full list](#server-versions)). Almost all of them natively, without a translator.
- Classic (1.8) or new (26.4) textures and sounds, your choice, on any server. The first download asks whether you want only the new ones or both.
- Creates local servers: Vanilla (1.2.5 to 26.4.1), Paper, Fabric, Horizon and Bedrock. Server programs are downloaded from their official sources. Horizon (26.4.1 or 26.3) no longer needs its own launcher installed. Bedrock players can join 26.4.1 and 26.3 servers (crossplay). Creating servers only works on a computer, not on a phone.
- In English or Portuguese: the button is in the bottom left corner of the launcher.

### Server versions
| Version | How it joins |
|---|---|
| 26.1 to 26.4.1 | Native |
| 1.8 to 1.21.11 (every release) | Native |
| 1.7.2 to 1.7.10 | Native |
| 1.6.1 to 1.6.4 | Native |
| 1.5 to 1.5.2 | Native |
| 1.4.6 and 1.4.7 | Native |
| Beta 1.7 to 1.7.3 | Native |
| 1.0 to 1.4.5 | Through ViaProxy |
| Beta 1.6 to 1.6.6, beta 1.8 and 1.8.1 | Through ViaProxy |
| Bedrock (latest) | Through ViaProxy, **incomplete** (see below) |

"Native" means Bucket Launcher speaks that version by itself, with nothing in between. For versions it doesn't speak, the launcher runs ViaProxy, a separate translator, so small differences may appear. If you sign in through ViaProxy instead of directly, servers that require a Microsoft account are also reached through it.

**Bedrock is not fully playable yet.** Missing: enchanting, anvil, villager trades, grindstone, smithing table, stonecutter, loom, cartography table, beacon, horse inventory, steering boats and horses, XP orbs, maps, writing books, and crafting fireworks or dyed leather.

The version is found automatically. Servers older than 1.4 don't report it: add the server to the list and pick the version under **Edit**. Most versions were tested on their original servers, in offline mode; beta 1.7.3 was tested only on a small test server.

### Install
Get the file for your system from [Releases](../../releases).

**Linux**
1. Extract the `.tar.gz` and run `./instalar.sh` (no sudo needed).
2. Open **Bucket Launcher** from the applications menu.

**Windows**
1. Extract the `.zip` into a folder of yours, such as Documents.
2. Open `bucket-launcher.exe`. The program is not signed, so Windows may show a warning the first time.

**Android**

> The direct sign-in has not been tested on a phone yet. If it fails, please open an issue with the message shown.

1. Check the phone: 64-bit, with Android 8 or newer and OpenGL ES 3.
2. On the phone, open [Releases](../../releases) and download the file that ends in `android-arm64.apk`.
3. Open the downloaded file. Android asks for permission to install apps from outside the store: allow it for your browser or file manager, go back and tap **Install**. The app is not from the Play Store, so Play Protect may show a warning.
4. Open **Bucket Launcher**. The language button is in the top right corner. Under **Direct**, tap **Sign in with Microsoft** and type the code on Microsoft's page.
5. Choose the textures. They are downloaded straight from Mojang, so Wi-Fi is a good idea.
6. Tap **Play**, then **Multiplayer**, and add the server's address.

**Touch controls:** the left side of the screen walks and the right side looks around. Tap to place or use, and hold to break. The buttons on the screen jump, sneak and open the inventory and the chat.

**On phones** there is no ViaProxy: only the versions marked "Native" can be joined, and local servers can't be created.

On Linux it needs 64-bit Linux with glibc 2.39 or newer (Debian 13, Ubuntu 24.04 or later), X11 or XWayland, and a graphics card with OpenGL 3. On Windows it needs 64-bit Windows 10 or 11 and OpenGL 3.

### Status
Early testing. Every version is tested on Linux; the Windows one is new and has only been tested through Wine so far. The Android one was only opened on one real phone, up to the first screens: playing with it was only tested on a computer. Expect bugs, and please report them in the [issues](../../issues).

### Microsoft sign-in
Bucket Launcher uses the Minecraft Java services API, with the device code flow and the `XboxLive.signin` scope. It is used only to confirm that the player owns the game and to join online-mode servers. Use the **Sign in with Microsoft** button in the launcher. On computers, signing in through ViaProxy is also possible.

### Third-party programs
- [ViaProxy](https://github.com/ViaVersion/ViaProxy), by the ViaVersion team, is free software under the GPLv3. Bucket Launcher does not include it, modify it or copy its code: the launcher downloads the original program from its official page and runs it separately, for signing in and for joining versions Bucket Launcher does not speak itself.
- For Bedrock inventories, Bucket Launcher installs its own small ViaProxy plugin, which runs inside ViaProxy and is GPLv3: [source code and license](plugin-bedrock).
- [Geyser](https://geysermc.org), Paper, Fabric, Horizon and the Mojang servers are also separate programs, used only if you choose them when creating a server.
- Each one belongs to its authors and follows its own license. None of them is affiliated with or endorses Bucket Launcher.
- The libraries built into Bucket Launcher are listed in [LICENCAS-TERCEIROS.txt](LICENCAS-TERCEIROS.txt).

### Privacy
Bucket Launcher has no server of its own and no analytics. Account data stays on the player's computer. The Ely.by skins option sends the names of players without a skin to that site, and can be turned off in More options.

### Contact
Please open an [issue](../../issues).

### Credits
Things made by other people that Bucket Launcher uses. Thank you!
- Font: Pixel Operator, by Jayvee Enaguas (CC0).
- Optional "Mo' Bends" player animations: data from [Mo' Bends](https://github.com/mobends/MoBends), by Iwo Plaza (MIT).
- Logo lettering: [Bungee](https://github.com/djrrb/Bungee), by The Bungee Project Authors (OFL 1.1).
- [playit.gg](https://playit.gg) and Cloudflare Tunnel are optional, separate programs, downloaded from their official sources only if you choose to open your server to the internet.
- Version tables: [minecraft-data](https://github.com/PrismarineJS/minecraft-data), by PrismarineJS (MIT).
- Connection documentation: [azalea](https://github.com/azalea-rs/azalea), by mat (MIT).
- Rust libraries and full license texts: [LICENCAS-TERCEIROS.txt](LICENCAS-TERCEIROS.txt).

---

# Português

**Todas as versões num balde só.** Antes se chamava Caçamba.

**Cliente e launcher gratuito e não oficial para Linux, Windows e Android, compatível com Minecraft e escrito do zero em Rust.**

> NÃO É UM PRODUTO OFICIAL DO MINECRAFT. NÃO É APROVADO PELA MOJANG OU PELA MICROSOFT NEM TEM LIGAÇÃO COM ELAS.

> **Feito com IA.** O código, os textos e as animações foram escritos com uma inteligência artificial (Claude, da Anthropic), seguindo as ideias, as decisões e os testes do autor.

> **A entrada com a Microsoft funciona.** A Mojang liberou para o Bucket Launcher o serviço de entrada dela, então dá para entrar com a conta direto no launcher.
> - **Android:** a entrada direta foi testada no computador, ainda não num celular.
> - **Linux e Windows:** a entrada pelo ViaProxy continua lá como segunda opção.

- **Precisa ter o Minecraft Java original.** Cada pessoa entra com a própria conta Microsoft. Não há modo offline nem pirata.
- **Não vem com arquivos do Minecraft.** Texturas e sons são lidos do seu jogo ou baixados direto da Mojang, depois de confirmar a conta.
- **A senha só é digitada na página da Microsoft.** O Bucket Launcher nunca vê a senha.
- Gratuito.
- Entra em servidores da beta 1.7.3 à 26.4.1 ([lista completa](#versões-dos-servidores)). Quase todas são nativas, sem tradutor.
- Texturas e sons clássicos (1.8) ou novos (26.4), você escolhe, em qualquer servidor. O primeiro download pergunta se você quer só os novos ou os dois.
- Cria servidores locais: Vanilla (1.2.5 a 26.4.1), Paper, Fabric, Horizon e Bedrock. Os programas dos servidores são baixados das fontes oficiais. O Horizon (26.4.1 ou 26.3) não precisa mais do launcher dele instalado. Quem joga Bedrock pode entrar nos servidores 26.4.1 e 26.3 (crossplay). Criar servidor só funciona no computador, não no celular.
- Em inglês ou português: o botão fica no canto de baixo, à esquerda, do launcher.

### Versões dos servidores
| Versão | Como entra |
|---|---|
| 26.1 a 26.4.1 | Nativa |
| 1.8 a 1.21.11 (todas) | Nativa |
| 1.7.2 a 1.7.10 | Nativa |
| 1.6.1 a 1.6.4 | Nativa |
| 1.5 a 1.5.2 | Nativa |
| 1.4.6 e 1.4.7 | Nativa |
| Beta 1.7 a 1.7.3 | Nativa |
| 1.0 a 1.4.5 | Pelo ViaProxy |
| Beta 1.6 a 1.6.6, beta 1.8 e 1.8.1 | Pelo ViaProxy |
| Bedrock (a mais nova) | Pelo ViaProxy, **incompleta** (veja abaixo) |

"Nativa" quer dizer que o Bucket Launcher fala essa versão sozinho, sem nada no meio. Nas que ele não fala, o launcher abre o ViaProxy, um tradutor à parte, e pode haver pequenas diferenças. Se você entrar pelo ViaProxy em vez da entrada direta, os servidores que exigem conta Microsoft também passam por ele.

**O Bedrock ainda não está completo.** Falta: encantar, bigorna, troca com aldeões, rebolo, mesa de ferraria, cortador de pedra, tear, mesa de cartografia, sinalizador, inventário do cavalo, dirigir barco e cavalo, orbes de XP, mapas, escrever livros e fabricar fogos ou couro tingido.

A versão é descoberta sozinha. Servidores antes da 1.4 não dizem qual é: adicione o servidor à lista e escolha a versão em **Editar**. A maioria das versões foi testada nos servidores originais, em modo offline; a beta 1.7.3 foi testada só num servidor pequeno de teste.

### Instalar
Baixe o arquivo do seu sistema em [Releases](../../releases).

**Linux**
1. Extraia o `.tar.gz` e rode `./instalar.sh` (não precisa de sudo).
2. Abra o **Bucket Launcher** no menu de aplicativos.

**Windows**
1. Extraia o `.zip` numa pasta sua, como Documentos.
2. Abra o `bucket-launcher.exe`. O programa não é assinado, então o Windows pode mostrar um aviso na primeira vez.

**Android**

> A entrada direta ainda não foi testada num celular. Se falhar, abra uma issue com a mensagem que aparecer.

1. Confira o celular: 64 bits, com Android 8 ou mais novo e OpenGL ES 3.
2. No celular, abra [Releases](../../releases) e baixe o arquivo que termina em `android-arm64.apk`.
3. Abra o arquivo baixado. O Android pede permissão para instalar aplicativos de fora da loja: permita para o seu navegador ou gerenciador de arquivos, volte e toque em **Instalar**. O aplicativo não é da Play Store, então o Play Protect pode mostrar um aviso.
4. Abra o **Bucket Launcher**. O botão de idioma fica no canto de cima, à direita. Em **Direto**, toque em **Entrar com a Microsoft** e digite o código na página da Microsoft.
5. Escolha as texturas. Elas são baixadas direto da Mojang, então prefira o Wi-Fi.
6. Toque em **Jogar**, depois em **Multiplayer**, e adicione o endereço do servidor.

**Controles de toque:** o lado esquerdo da tela anda e o direito olha em volta. Toque para colocar ou usar, e segure para quebrar. Os botões na tela pulam, agacham e abrem o inventário e o chat.

**No celular** não há ViaProxy: só dá para entrar nas versões marcadas como "Nativa", e não dá para criar servidores nele.

No Linux, precisa de Linux de 64 bits com glibc 2.39 ou mais nova (Debian 13, Ubuntu 24.04 ou mais novos), X11 ou XWayland e placa com OpenGL 3. No Windows, precisa do Windows 10 ou 11 de 64 bits e OpenGL 3.

### Situação
Versão de teste. Toda versão é testada no Linux; a de Windows é nova e até agora só foi testada pelo Wine. A de Android só foi aberta em um celular de verdade, até as primeiras telas: jogar com ela só foi testado num computador. Pode ter erros: conte o que encontrar nas [issues](../../issues).

### Entrada com a conta Microsoft
O Bucket Launcher usa a API de serviços do Minecraft Java, com o código de dispositivo e o escopo `XboxLive.signin`. Serve só para confirmar que a pessoa tem o jogo e para entrar em servidores originais. Use o botão **Entrar com a Microsoft** do launcher. No computador, também dá para entrar pelo ViaProxy.

### Programas de terceiros
- O [ViaProxy](https://github.com/ViaVersion/ViaProxy), da equipe do ViaVersion, é software livre sob a GPLv3. O Bucket Launcher não inclui, não modifica e não copia o código dele: o launcher baixa o programa original da página oficial e roda separado, para entrar com a conta e nas versões que o Bucket Launcher não fala sozinho.
- Para os inventários do Bedrock, o Bucket Launcher instala um plugin próprio do ViaProxy, que roda dentro dele e é GPLv3: [código e licença](plugin-bedrock).
- [Geyser](https://geysermc.org), Paper, Fabric, Horizon e os servidores da Mojang também são programas separados, usados só se você escolher ao criar um servidor.
- Cada um pertence aos seus autores e segue a própria licença. Nenhum deles tem ligação com o Bucket Launcher nem o apoia.
- As bibliotecas que fazem parte do Bucket Launcher estão em [LICENCAS-TERCEIROS.txt](LICENCAS-TERCEIROS.txt).

### Privacidade
O Bucket Launcher não tem servidor próprio nem coleta dados de uso. Os dados da conta ficam no seu computador. A opção de skins do Ely.by envia a esse site os nomes de quem está sem skin, e pode ser desligada em Mais opções.

### Contato
Abra uma [issue](../../issues).

### Créditos
Coisas feitas por outras pessoas que o Bucket Launcher usa. Obrigado!
- Letra: Pixel Operator, de Jayvee Enaguas (CC0).
- Animações opcionais "Mo' Bends": dados do [Mo' Bends](https://github.com/mobends/MoBends), de Iwo Plaza (MIT).
- Letreiro do logo: [Bungee](https://github.com/djrrb/Bungee), de The Bungee Project Authors (OFL 1.1).
- [playit.gg](https://playit.gg) e Cloudflare Tunnel são programas separados e opcionais, baixados das fontes oficiais só se você quiser abrir o seu servidor para a internet.
- Tabelas das versões: [minecraft-data](https://github.com/PrismarineJS/minecraft-data), do PrismarineJS (MIT).
- Documentação da conexão: [azalea](https://github.com/azalea-rs/azalea), de mat (MIT).
- Bibliotecas em Rust e textos completos das licenças: [LICENCAS-TERCEIROS.txt](LICENCAS-TERCEIROS.txt).
