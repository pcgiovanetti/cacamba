**English** | [Português](#português)

# Caçamba

**A free, unofficial, Minecraft-compatible client and launcher for Linux and Windows, written from scratch in Rust.**

> NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.

> **Made with AI.** The code, texts and animations were written with an artificial intelligence (Claude, by Anthropic), following the author's ideas, decisions and testing.

- **You need to own Minecraft: Java Edition.** Players sign in with their own Microsoft account. Offline or pirated accounts are not supported.
- **No Minecraft files are included.** Textures and sounds are read from the player's own copy of the game, or downloaded directly from Mojang's servers after the account is confirmed.
- **Your password is only typed on Microsoft's page.** Caçamba never sees it.
- Free.
- Joins servers from beta 1.7.3 to 26.4.1 ([full list](#server-versions)). Almost all of them natively, without a translator.
- Classic (1.8) or new (26.3) textures and sounds, your choice, on any server. The first download asks whether you want only the new ones or both.
- Creates local servers: Vanilla (1.2.5 to 26.4.1), Paper, Fabric, Horizon and Bedrock. Server programs are downloaded from their official sources.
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
| Bedrock (latest) | Through ViaProxy |

"Native" means Caçamba speaks that version by itself, with nothing in between. For versions it doesn't speak, the launcher runs ViaProxy, a separate translator, so small differences may appear. Until Mojang approves the direct sign-in, servers that require a Microsoft account are also reached through ViaProxy, which then carries the account (and translates, on versions older than 1.7).

The version is found automatically. Servers older than 1.4 don't report it: add the server to the list and pick the version under **Edit**. Most versions were tested on their original servers, in offline mode; beta 1.7.3 was tested only on a small test server.

### Install
Get the file for your system from [Releases](../../releases).

**Linux**
1. Extract the `.tar.gz` and run `./instalar.sh` (no sudo needed).
2. Open **Caçamba** from the applications menu.

**Windows**
1. Extract the `.zip` into a folder of yours, such as Documents.
2. Open `cacamba.exe`. The program is not signed, so Windows may show a warning the first time.

On Linux it needs 64-bit Linux with glibc 2.39 or newer (Debian 13, Ubuntu 24.04 or later), X11 or XWayland, and a graphics card with OpenGL 3. On Windows it needs 64-bit Windows 10 or 11 and OpenGL 3.

### Status
Early testing. Every version is tested on Linux; the Windows one is new and has only been tested through Wine so far. Expect bugs, and please report them in the [issues](../../issues).

### Microsoft sign-in
Caçamba is requesting access to the Minecraft Java services API, using the device code flow and the `XboxLive.signin` scope. It is used only to confirm that the player owns the game and to join online-mode servers. The launcher already has a **Sign in with Microsoft** button. Until access is approved, it says the service isn't available, and sign-in goes through ViaProxy.

### Third-party programs
- [ViaProxy](https://github.com/ViaVersion/ViaProxy), by the ViaVersion team, is free software under the GPLv3. Caçamba does not include it, modify it or copy its code: the launcher downloads the original program from its official page and runs it separately, for signing in and for joining versions Caçamba does not speak itself.
- [Geyser](https://geysermc.org), Paper, Fabric, Horizon and the Mojang servers are also separate programs, used only if you choose them when creating a server.
- Each one belongs to its authors and follows its own license. None of them is affiliated with or endorses Caçamba.
- The libraries built into Caçamba are listed in [LICENCAS-TERCEIROS.txt](LICENCAS-TERCEIROS.txt).

### Privacy
Caçamba has no server of its own and no analytics. Account data stays on the player's computer. The Ely.by skins option sends the names of players without a skin to that site, and can be turned off in More options.

### Contact
Please open an [issue](../../issues).

---

# Português

**Cliente e launcher gratuito e não oficial para Linux e Windows, compatível com Minecraft e escrito do zero em Rust.**

> NÃO É UM PRODUTO OFICIAL DO MINECRAFT. NÃO É APROVADO PELA MOJANG OU PELA MICROSOFT NEM TEM LIGAÇÃO COM ELAS.

> **Feito com IA.** O código, os textos e as animações foram escritos com uma inteligência artificial (Claude, da Anthropic), seguindo as ideias, as decisões e os testes do autor.

- **Precisa ter o Minecraft Java original.** Cada pessoa entra com a própria conta Microsoft. Não há modo offline nem pirata.
- **Não vem com arquivos do Minecraft.** Texturas e sons são lidos do seu jogo ou baixados direto da Mojang, depois de confirmar a conta.
- **A senha só é digitada na página da Microsoft.** O Caçamba nunca vê a senha.
- Gratuito.
- Entra em servidores da beta 1.7.3 à 26.4.1 ([lista completa](#versões-dos-servidores)). Quase todas são nativas, sem tradutor.
- Texturas e sons clássicos (1.8) ou novos (26.3), você escolhe, em qualquer servidor. O primeiro download pergunta se você quer só os novos ou os dois.
- Cria servidores locais: Vanilla (1.2.5 a 26.4.1), Paper, Fabric, Horizon e Bedrock. Os programas dos servidores são baixados das fontes oficiais.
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
| Bedrock (a mais nova) | Pelo ViaProxy |

"Nativa" quer dizer que o Caçamba fala essa versão sozinho, sem nada no meio. Nas que ele não fala, o launcher abre o ViaProxy, um tradutor à parte, e pode haver pequenas diferenças. Até a Mojang aprovar a entrada direta, os servidores que exigem conta Microsoft também passam pelo ViaProxy, que leva a conta (e traduz, nas versões antes da 1.7).

A versão é descoberta sozinha. Servidores antes da 1.4 não dizem qual é: adicione o servidor à lista e escolha a versão em **Editar**. A maioria das versões foi testada nos servidores originais, em modo offline; a beta 1.7.3 foi testada só num servidor pequeno de teste.

### Instalar
Baixe o arquivo do seu sistema em [Releases](../../releases).

**Linux**
1. Extraia o `.tar.gz` e rode `./instalar.sh` (não precisa de sudo).
2. Abra o **Caçamba** no menu de aplicativos.

**Windows**
1. Extraia o `.zip` numa pasta sua, como Documentos.
2. Abra o `cacamba.exe`. O programa não é assinado, então o Windows pode mostrar um aviso na primeira vez.

No Linux, precisa de Linux de 64 bits com glibc 2.39 ou mais nova (Debian 13, Ubuntu 24.04 ou mais novos), X11 ou XWayland e placa com OpenGL 3. No Windows, precisa do Windows 10 ou 11 de 64 bits e OpenGL 3.

### Situação
Versão de teste. Toda versão é testada no Linux; a de Windows é nova e até agora só foi testada pelo Wine. Pode ter erros: conte o que encontrar nas [issues](../../issues).

### Entrada com a conta Microsoft
O Caçamba está pedindo acesso à API de serviços do Minecraft Java, com o código de dispositivo e o escopo `XboxLive.signin`. Serve só para confirmar que a pessoa tem o jogo e para entrar em servidores originais. O launcher já tem o botão **Entrar com a Microsoft**. Até a aprovação, ele avisa que o serviço não está disponível, e a entrada é feita pelo ViaProxy.

### Programas de terceiros
- O [ViaProxy](https://github.com/ViaVersion/ViaProxy), da equipe do ViaVersion, é software livre sob a GPLv3. O Caçamba não inclui, não modifica e não copia o código dele: o launcher baixa o programa original da página oficial e roda separado, para entrar com a conta e nas versões que o Caçamba não fala sozinho.
- [Geyser](https://geysermc.org), Paper, Fabric, Horizon e os servidores da Mojang também são programas separados, usados só se você escolher ao criar um servidor.
- Cada um pertence aos seus autores e segue a própria licença. Nenhum deles tem ligação com o Caçamba nem o apoia.
- As bibliotecas que fazem parte do Caçamba estão em [LICENCAS-TERCEIROS.txt](LICENCAS-TERCEIROS.txt).

### Privacidade
O Caçamba não tem servidor próprio nem coleta dados de uso. Os dados da conta ficam no seu computador. A opção de skins do Ely.by envia a esse site os nomes de quem está sem skin, e pode ser desligada em Mais opções.

### Contato
Abra uma [issue](../../issues).
