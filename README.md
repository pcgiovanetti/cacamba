# Caçamba

**A free, unofficial, Minecraft-compatible client and launcher for Linux, written from scratch in Rust.**

> NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.

- **You need to own Minecraft: Java Edition.** Players sign in with their own Microsoft account. Offline or pirated accounts are not supported.
- **No Minecraft files are included.** Textures and sounds are read from the player's own copy of the game, or downloaded directly from Mojang's servers after the account is confirmed.
- **Your password is only typed on Microsoft's page.** Caçamba never sees it.
- Free and non-commercial.
- Joins servers running 1.8, 1.9, 1.12, 1.20 and 26.x.

### Status
Early testing, Linux only for now. Known issues in 0.8.3: on 1.9+ servers attacks deal minimum damage, and on some servers blocks look like stone.

### Microsoft sign-in
Caçamba is requesting access to the Minecraft Java services API, using the device code flow and the `XboxLive.signin` scope. It is used only to confirm that the player owns the game and to join online-mode servers. Until it is approved, sign-in goes through [ViaProxy](https://github.com/ViaVersion/ViaProxy), a separate open source program that the launcher downloads.

### Privacy
Caçamba has no server of its own and no analytics. Account data stays on the player's computer.

### Contact
Please open an [issue](../../issues).

---

## Em português

Cliente e launcher gratuito para Linux, compatível com Minecraft e escrito do zero em Rust. **Não é oficial** e não tem ligação com a Mojang nem com a Microsoft.

- **Precisa ter o Minecraft Java original.** Não há modo pirata.
- **Não vem com arquivos do Minecraft:** texturas e sons são lidos do seu jogo ou baixados direto da Mojang, depois de confirmar a conta.
- **A senha só é digitada na página da Microsoft.**

### Instalar
1. Baixe o `.tar.gz` em [Releases](../../releases) e extraia.
2. Rode `./instalar.sh` (não precisa de sudo).
3. Abra o **Caçamba** no menu de aplicativos.

Precisa de Linux de 64 bits com glibc 2.39 ou mais nova (Debian 13, Ubuntu 24.04 ou mais novos), X11 ou XWayland e placa com OpenGL 3.

**Problemas conhecidos da 0.8.3:** em servidores 1.9 ou mais novos, o golpe sai com o dano mínimo, e em alguns deles os blocos aparecem como pedra.

É uma versão de teste: pode ter erros. Conte o que encontrar nas [issues](../../issues).
