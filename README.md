**English** | [Português](#português)

# Caçamba

**A free, unofficial, Minecraft-compatible client and launcher for Linux, written from scratch in Rust.**

> NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.

> **Made with AI.** The code, texts and animations were written with an artificial intelligence (Claude, by Anthropic), following the author's ideas, decisions and testing.

- **You need to own Minecraft: Java Edition.** Players sign in with their own Microsoft account. Offline or pirated accounts are not supported.
- **No Minecraft files are included.** Textures and sounds are read from the player's own copy of the game, or downloaded directly from Mojang's servers after the account is confirmed.
- **Your password is only typed on Microsoft's page.** Caçamba never sees it.
- Free.
- Joins servers running 1.8, 1.9, 1.12, 1.20 and 26.x. It looks and sounds like the latest version; files from older versions are downloaded only the first time you join one of those servers.
- Creates local servers: Vanilla (1.2.5 to 26.4.1), Paper, Fabric, Horizon and Bedrock. Server programs are downloaded from their official sources.
- In English or Portuguese: the button is in the bottom left corner of the launcher.

### Install
1. Download the `.tar.gz` from [Releases](../../releases) and extract it.
2. Run `./instalar.sh` (no sudo needed).
3. Open **Caçamba** from the applications menu.

It needs 64-bit Linux with glibc 2.39 or newer (Debian 13, Ubuntu 24.04 or later), X11 or XWayland, and a graphics card with OpenGL 3.

### Status
Early testing, Linux only for now. Expect bugs, and please report them in the [issues](../../issues).

### Microsoft sign-in
Caçamba is requesting access to the Minecraft Java services API, using the device code flow and the `XboxLive.signin` scope. It is used only to confirm that the player owns the game and to join online-mode servers. Until it is approved, sign-in goes through ViaProxy.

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

**Cliente e launcher gratuito e não oficial para Linux, compatível com Minecraft e escrito do zero em Rust.**

> NÃO É UM PRODUTO OFICIAL DO MINECRAFT. NÃO É APROVADO PELA MOJANG OU PELA MICROSOFT NEM TEM LIGAÇÃO COM ELAS.

> **Feito com IA.** O código, os textos e as animações foram escritos com uma inteligência artificial (Claude, da Anthropic), seguindo as ideias, as decisões e os testes do autor.

- **Precisa ter o Minecraft Java original.** Cada pessoa entra com a própria conta Microsoft. Não há modo offline nem pirata.
- **Não vem com arquivos do Minecraft.** Texturas e sons são lidos do seu jogo ou baixados direto da Mojang, depois de confirmar a conta.
- **A senha só é digitada na página da Microsoft.** O Caçamba nunca vê a senha.
- Gratuito.
- Entra em servidores 1.8, 1.9, 1.12, 1.20 e 26.x. O visual e os sons são os da versão mais nova; os arquivos das antigas só são baixados na primeira entrada num servidor delas.
- Cria servidores locais: Vanilla (1.2.5 a 26.4.1), Paper, Fabric, Horizon e Bedrock. Os programas dos servidores são baixados das fontes oficiais.
- Em inglês ou português: o botão fica no canto de baixo, à esquerda, do launcher.

### Instalar
1. Baixe o `.tar.gz` em [Releases](../../releases) e extraia.
2. Rode `./instalar.sh` (não precisa de sudo).
3. Abra o **Caçamba** no menu de aplicativos.

Precisa de Linux de 64 bits com glibc 2.39 ou mais nova (Debian 13, Ubuntu 24.04 ou mais novos), X11 ou XWayland e placa com OpenGL 3.

### Situação
Versão de teste, por enquanto só para Linux. Pode ter erros: conte o que encontrar nas [issues](../../issues).

### Entrada com a conta Microsoft
O Caçamba está pedindo acesso à API de serviços do Minecraft Java, com o código de dispositivo e o escopo `XboxLive.signin`. Serve só para confirmar que a pessoa tem o jogo e para entrar em servidores originais. Até a aprovação, a entrada é feita pelo ViaProxy.

### Programas de terceiros
- O [ViaProxy](https://github.com/ViaVersion/ViaProxy), da equipe do ViaVersion, é software livre sob a GPLv3. O Caçamba não inclui, não modifica e não copia o código dele: o launcher baixa o programa original da página oficial e roda separado, para entrar com a conta e nas versões que o Caçamba não fala sozinho.
- [Geyser](https://geysermc.org), Paper, Fabric, Horizon e os servidores da Mojang também são programas separados, usados só se você escolher ao criar um servidor.
- Cada um pertence aos seus autores e segue a própria licença. Nenhum deles tem ligação com o Caçamba nem o apoia.
- As bibliotecas que fazem parte do Caçamba estão em [LICENCAS-TERCEIROS.txt](LICENCAS-TERCEIROS.txt).

### Privacidade
O Caçamba não tem servidor próprio nem coleta dados de uso. Os dados da conta ficam no seu computador. A opção de skins do Ely.by envia a esse site os nomes de quem está sem skin, e pode ser desligada em Mais opções.

### Contato
Abra uma [issue](../../issues).
