# cacamba-bedrock

ViaProxy plugin that translates inventory and container clicks for Bedrock servers. It runs inside ViaProxy, separately from Bucket Launcher, and uses ViaBedrock's classes. License: GPL-3.0-or-later (see [LICENSE](LICENSE)).

Plugin do ViaProxy que traduz os cliques no inventário e nos baús para servidores Bedrock. Roda dentro do ViaProxy, separado do Bucket Launcher, e usa as classes do ViaBedrock. Licença: GPL-3.0-or-later.

Build / compilar (JDK 17+, ViaProxy 3.5.1):

```sh
mkdir -p out
javac --release 17 -proc:none -cp ViaProxy-3.5.1.jar -d out src/cacamba/bedrock/*.java
cp viaproxy.yml out/
jar --create --file cacamba-bedrock.jar -C out .
```
