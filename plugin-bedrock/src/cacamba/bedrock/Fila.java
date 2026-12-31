// Licenca: GPL-3.0-or-later
package cacamba.bedrock;

import com.viaversion.nbt.tag.IntTag;
import com.viaversion.viaversion.api.connection.StoredObject;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v26_3to26_4.packet.ClientboundPackets26_4;
import net.raphimc.viabedrock.api.chunk.BedrockBlockEntity;
import net.raphimc.viabedrock.api.model.container.player.InventoryContainer;
import net.raphimc.viabedrock.api.util.TextUtil;
import net.raphimc.viabedrock.protocol.rewriter.ItemRewriter;
import net.raphimc.viabedrock.protocol.storage.ResourcePackStorage;
import com.viaversion.nbt.tag.StringTag;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.type.types.version.VersionedTypes;
import com.viaversion.viaversion.libs.mcstructs.text.TextComponent;
import com.viaversion.viaversion.libs.mcstructs.text.components.TranslationComponent;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.raphimc.viabedrock.api.model.container.Container;
import net.raphimc.viabedrock.api.util.PacketFactory;
import net.raphimc.viabedrock.protocol.BedrockProtocol;
import net.raphimc.viabedrock.protocol.ServerboundBedrockPackets;
import net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.ContainerType;
import net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.InteractPacketPayload_Action;
import net.raphimc.viabedrock.protocol.model.BedrockItem;
import net.raphimc.viabedrock.protocol.model.FullContainerName;
import net.raphimc.viabedrock.protocol.rewriter.BlockStateRewriter;
import net.raphimc.viabedrock.protocol.storage.ChunkTracker;
import net.raphimc.viabedrock.protocol.storage.EntityTracker;
import net.raphimc.viabedrock.protocol.storage.GameSessionStorage;
import net.raphimc.viabedrock.protocol.storage.InventoryTracker;
import net.raphimc.viabedrock.protocol.types.BedrockTypes;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/** Os cliques de um jogador, um de cada vez: cada um so sai depois da resposta do anterior. */
final class Fila extends StoredObject {

    private static final long ESPERA = 3000;
    /** generic_9x6; os outros tipos o tradutor sabe. */
    private static final int BAU_DUPLO = 5;

    record Clique(int janela, int vaga, int botao, int acao, List<Integer> vagas, Item item) {
        Clique(final int janela, final int vaga, final int botao, final int acao, final List<Integer> vagas) {
            this(janela, vaga, botao, acao, vagas, null);
        }
    }

    private final Deque<Clique> fila = new ArrayDeque<>();
    private final List<Integer> arrasto = new ArrayList<>();
    private Conta feito;
    private int pedido = 1;
    private long limite;

    private Fila(final UserConnection u) {
        super(u);
    }

    static Fila de(final UserConnection u) {
        synchronized (u) {
            if (!u.has(Fila.class)) {
                u.put(new Fila(u));
            }
            return u.get(Fila.class);
        }
    }

    synchronized void clicou(final int janela, final int vaga, final int botao, final int acao) {
        if (acao == Conta.ARRASTA) {
            switch (botao & 3) {
                case 0 -> this.arrasto.clear();
                case 1 -> this.arrasto.add(vaga);
                default -> {
                    this.fila.add(new Clique(janela, vaga, botao, acao, List.copyOf(this.arrasto)));
                    this.arrasto.clear();
                }
            }
        } else {
            this.fila.add(new Clique(janela, vaga, botao, acao, List.of()));
        }
        this.andar();
    }

    /** No criativo o Java so diz como a vaga deve ficar. */
    synchronized void criou(final int vaga, final Item item) {
        this.fila.add(new Clique(0, vaga, 0, Conta.CRIA, List.of(), item));
        this.andar();
    }

    static Receitas receitas(final UserConnection u) {
        synchronized (u) {
            if (!u.has(Receitas.class)) {
                u.put(new Receitas(u));
            }
            return u.get(Receitas.class);
        }
    }

    private void criar(final Conta conta, final Clique c) {
        final ItemRewriter r = this.user().get(ItemRewriter.class);
        final Receitas lista = receitas(this.user());
        final boolean nada = c.item == null || c.item.isEmpty();
        Receitas.DoCriativo achado = null;
        if (!nada) {
            for (final Receitas.DoCriativo d : lista.criativo) {
                final Item j = r.javaItem(d.item().copy());
                if (j.identifier() == c.item.identifier()) {
                    if (Objects.equals(j.dataContainer(), c.item.dataContainer())) {
                        achado = d;
                        break;
                    }
                    achado = achado == null ? d : achado;
                }
            }
        }
        conta.criar(c.vaga, nada ? 0 : c.item.amount(), achado, i -> !nada && !i.isEmpty() && r.javaItem(i.copy()).identifier() == c.item.identifier(),
                i -> lista.criativo.stream().anyMatch(d -> !d.item().isDifferent(i)));
    }

    private void andar() {
        final InventoryTracker t = this.user().get(InventoryTracker.class);
        if (this.feito != null) {
            if (System.currentTimeMillis() < this.limite) {
                return;
            }
            System.out.println("[CacambaBedrock] pedido " + this.pedido + " ficou sem resposta");
            this.feito = null;
            this.fila.clear();
        }
        while (!this.fila.isEmpty()) {
            final Clique c = this.fila.peek();
            if (t.getPendingCloseContainer() != null || !this.user().get(GameSessionStorage.class).isInventoryServerAuthoritative()) {
                this.fila.clear();
                break;
            }
            final Container aberto = t.getContainerServerbound((byte) c.janela);
            if (aberto == null) {
                if (this.limite != 0 && System.currentTimeMillis() > this.limite) {
                    System.out.println("[CacambaBedrock] o servidor nao abriu o inventario");
                }
                if (c.janela != 0 || t.isAnyScreenOpen() || this.limite != 0 && System.currentTimeMillis() > this.limite) {
                    this.fila.clear();
                    break;
                }
                // O Java abre o inventario sem avisar; o Bedrock precisa saber antes do primeiro clique.
                if (this.limite == 0) {
                    this.limite = System.currentTimeMillis() + ESPERA;
                    this.pedirInventario();
                    this.voltar();
                }
                return;
            }
            this.limite = 0;
            this.fila.poll();
            final Conta conta = new Conta(this.user(), aberto);
            if (c.acao == Conta.CRIA) {
                this.criar(conta, c);
            } else {
                conta.clicar(c);
            }
            if (!conta.passos.isEmpty()) {
                this.feito = conta;
                this.pedido -= 2;
                this.limite = System.currentTimeMillis() + ESPERA;
                this.mandar(conta);
                this.voltar();
                return;
            }
        }
        this.limite = 0;
        this.mostrar();
    }

    /** Se o servidor nao responder, desiste e mostra o que ele tinha dito por ultimo. */
    private void voltar() {
        this.user().getChannel().eventLoop().schedule(() -> {
            synchronized (this) {
                if (this.limite != 0 && System.currentTimeMillis() >= this.limite) {
                    this.andar();
                }
            }
        }, ESPERA + 50, TimeUnit.MILLISECONDS);
    }

    private void pedirInventario() {
        final PacketWrapper w = PacketWrapper.create(ServerboundBedrockPackets.INTERACT, this.user());
        w.write(Types.UNSIGNED_BYTE, (short) InteractPacketPayload_Action.OpenInventory.getValue());
        w.write(BedrockTypes.UNSIGNED_VAR_LONG, this.user().get(EntityTracker.class).getClientPlayer().runtimeId());
        w.write(BedrockTypes.OPTIONAL_POSITION_3F, null);
        w.sendToServer(BedrockProtocol.class);
    }

    private void mostrar() {
        final InventoryTracker t = this.user().get(InventoryTracker.class);
        PacketFactory.sendJavaContainerSetContent(this.user(), t.getInventoryContainer());
        final Container c = t.getCurrentContainer();
        if (c != null && c.type() != ContainerType.INVENTORY) {
            PacketFactory.sendJavaContainerSetContent(this.user(), c);
        }
        if (c != null) {
            final BedrockItem feito = new Conta(this.user(), c).resultado();
            if (feito != null) {
                final PacketWrapper w = PacketWrapper.create(ClientboundPackets26_4.CONTAINER_SET_SLOT, this.user());
                w.write(Types.VAR_INT, (int) c.javaContainerId());
                w.write(Types.VAR_INT, 0);
                w.write(Types.SHORT, (short) 0);
                w.write(VersionedTypes.V26_4.item, this.user().get(ItemRewriter.class).javaItem(feito.copy()));
                w.send(BedrockProtocol.class);
            }
        }
    }

    private void mandar(final Conta conta) {
        final PacketWrapper w = PacketWrapper.create(ServerboundBedrockPackets.ITEM_STACK_REQUEST, this.user());
        escrever(w, this.pedido, conta);
        w.sendToServer(BedrockProtocol.class);
    }

    static void escrever(final PacketWrapper w, final int pedido, final Conta conta) {
        w.write(BedrockTypes.UNSIGNED_VAR_INT, 1);
        w.write(BedrockTypes.VAR_INT, pedido);
        w.write(BedrockTypes.UNSIGNED_VAR_INT, conta.passos.size());
        for (final Conta.Passo p : conta.passos) {
            // Dois tipos antigos sairam da lista, mas o numero de um byte continua contando com eles.
            w.write(BedrockTypes.UNSIGNED_VAR_INT, p.tipo() > 8 ? p.tipo() - 2 : p.tipo());
            w.write(Types.BYTE, (byte) p.tipo());
            switch (p.tipo()) {
                case Conta.PEGA, Conta.POE -> {
                    w.write(Types.BYTE, (byte) p.n());
                    vaga(w, p.de(), p.idDe(), pedido);
                    vaga(w, p.para(), p.idPara(), pedido);
                }
                case Conta.TROCA -> {
                    vaga(w, p.de(), p.idDe(), pedido);
                    vaga(w, p.para(), p.idPara(), pedido);
                }
                case Conta.LARGA -> {
                    w.write(Types.BYTE, (byte) p.n());
                    vaga(w, p.de(), p.idDe(), pedido);
                    w.write(Types.BOOLEAN, false);
                }
                case Conta.DESTROI, Conta.GASTA -> {
                    w.write(Types.BYTE, (byte) p.n());
                    vaga(w, p.de(), p.idDe(), pedido);
                }
                case Conta.SAIDA -> w.write(Types.BYTE, (byte) p.n());
                case Conta.RECEITA, Conta.CRIATIVO -> {
                    w.write(BedrockTypes.UNSIGNED_VAR_INT, p.receita());
                    w.write(Types.BYTE, (byte) p.n());
                }
                case Conta.RESULTADO -> {
                    w.write(BedrockTypes.UNSIGNED_VAR_INT, p.feito().size());
                    for (final BedrockItem i : p.feito()) {
                        feito(w, conta, i);
                    }
                    w.write(Types.BYTE, (byte) p.n());
                }
                default -> throw new IllegalStateException("passo " + p.tipo());
            }
        }
        w.write(BedrockTypes.UNSIGNED_VAR_INT, 0); // textos
        w.write(BedrockTypes.INT_LE, 0); // motivo dos textos
    }

    /** Um item pelo nome, sem numero de rede. */
    private static void feito(final PacketWrapper w, final Conta conta, final BedrockItem i) {
        final boolean tem = !i.isEmpty();
        w.write(BedrockTypes.UNSIGNED_VAR_INT, tem ? 1 : 0);
        w.write(Types.BYTE, (byte) (tem ? 1 : 0));
        if (tem) {
            w.write(BedrockTypes.STRING, conta.nomeInteiro(i));
            w.write(BedrockTypes.VAR_INT, (int) i.data());
        }
        w.write(BedrockTypes.SHORT_LE, (short) i.amount());
        w.write(BedrockTypes.UNSIGNED_VAR_INT, tem ? i.blockRuntimeId() : 0);
        if (!tem) {
            w.write(BedrockTypes.UNSIGNED_VAR_INT, 0);
            return;
        }
        final ByteBuf b = Unpooled.buffer();
        if (i.tag() != null) {
            b.writeShortLE(-1);
            b.writeByte(1);
            BedrockTypes.TAG_LE.write(b, i.tag());
        } else {
            b.writeShortLE(0);
        }
        BedrockTypes.UTF8_STRING_ARRAY.write(b, i.canPlace());
        BedrockTypes.UTF8_STRING_ARRAY.write(b, i.canBreak());
        if ("minecraft:shield".equals(conta.nomeInteiro(i))) {
            b.writeLongLE(0);
        }
        w.write(BedrockTypes.UNSIGNED_VAR_INT, b.readableBytes());
        final byte[] v = new byte[b.readableBytes()];
        b.readBytes(v);
        w.write(Types.REMAINING_BYTES, v);
    }

    private static void vaga(final PacketWrapper w, final Conta.Vaga v, final int numero, final int pedido) {
        final int id = numero == Conta.DO_PEDIDO ? pedido : numero;
        w.write(BedrockTypes.FULL_CONTAINER_NAME, new FullContainerName(v.nome(), null));
        w.write(Types.BYTE, (byte) v.numero());
        w.write(BedrockTypes.INT_LE, id);
    }

    synchronized void respondeu(final PacketWrapper w) {
        final int n = w.read(BedrockTypes.UNSIGNED_VAR_INT);
        for (int i = 0; i < n; i++) {
            final int resultado = w.read(Types.UNSIGNED_BYTE);
            final int id = w.read(BedrockTypes.VAR_INT);
            final boolean meu = this.feito != null && id == this.pedido;
            if (w.read(Types.BOOLEAN)) {
                final int caixas = w.read(BedrockTypes.UNSIGNED_VAR_INT);
                for (int c = 0; c < caixas; c++) {
                    final FullContainerName nome = w.read(BedrockTypes.FULL_CONTAINER_NAME);
                    final int vagas = w.read(BedrockTypes.UNSIGNED_VAR_INT);
                    for (int v = 0; v < vagas; v++) {
                        final int numero = w.read(Types.UNSIGNED_BYTE);
                        w.read(Types.UNSIGNED_BYTE);
                        final int quantos = w.read(Types.UNSIGNED_BYTE);
                        final Integer rede = w.read(Types.BOOLEAN) ? w.read(BedrockTypes.VAR_INT) : null;
                        w.read(BedrockTypes.STRING);
                        if (w.read(Types.BOOLEAN)) {
                            w.read(BedrockTypes.STRING);
                        }
                        w.read(BedrockTypes.VAR_INT);
                        if (meu && resultado == 0) {
                            this.feito.acertar(nome.name(), numero, quantos, rede);
                        }
                    }
                }
            }
            if (meu) {
                final Conta conta = this.feito;
                this.feito = null;
                this.limite = 0;
                if (resultado == 0) {
                    System.out.println("[CacambaBedrock] pedido " + id + " aceito, " + conta.passos.size() + " passos");
                    for (final Map.Entry<Conta.Vaga, BedrockItem> e : conta.agora.entrySet()) {
                        e.getKey().onde().setItem(e.getKey().indice(), e.getValue());
                    }
                } else {
                    // O que vinha depois contava com este.
                    System.out.println("[CacambaBedrock] o servidor recusou o clique: " + resultado);
                    this.fila.clear();
                }
                this.andar();
            }
        }
    }

    /** Abre a janela no Java. O tradutor so conhecia o bau de 27 vagas. */
    synchronized void abriu(final PacketWrapper w) {
        final InventoryTracker t = this.user().get(InventoryTracker.class);
        final byte id = w.read(Types.BYTE);
        final ContainerType tipo = ContainerType.getByValue(w.read(Types.BYTE));
        final BlockPosition onde = w.read(BedrockTypes.BLOCK_POSITION);
        w.read(BedrockTypes.VAR_LONG);
        w.cancel();
        if (tipo == null) {
            return;
        }
        if (t.isAnyScreenOpen()) {
            PacketFactory.sendBedrockContainerClose(this.user(), (byte) -1, ContainerType.NONE);
            return;
        }
        if (tipo == ContainerType.INVENTORY) {
            t.setCurrentContainer(new InventoryContainer(this.user(), id, onde, t.getInventoryContainer()));
        } else {
            final boolean anda = tipo == ContainerType.MINECART_CHEST || tipo == ContainerType.MINECART_HOPPER || tipo == ContainerType.CHEST_BOAT;
            final ChunkTracker chunks = this.user().get(ChunkTracker.class);
            final String bloco = anda ? null : this.user().get(BlockStateRewriter.class).tag(chunks.getBlockState(onde));
            final BedrockBlockEntity e = anda ? null : chunks.getBlockEntity(onde);
            final boolean duplo = e != null && e.tag() != null && e.tag().get("pairx") instanceof IntTag;
            TextComponent titulo = new TranslationComponent("container." + switch (tipo) {
                case WORKBENCH -> "crafting";
                case BREWING_STAND -> "brewing";
                case CONTAINER -> duplo ? "chestDouble" : "ender_chest".equals(bloco) ? "enderchest" : "barrel".equals(bloco) ? "barrel" : "shulker_box".equals(bloco) ? "shulkerBox" : "chest";
                case MINECART_HOPPER -> "hopper";
                case MINECART_CHEST, CHEST_BOAT -> "chest";
                default -> tipo.name().toLowerCase(java.util.Locale.ROOT);
            });
            if (e != null && e.tag() != null && e.tag().get("CustomName") instanceof StringTag n && !n.getValue().isEmpty()) {
                titulo = TextUtil.stringToTextComponent(this.user().get(ResourcePackStorage.class).getTexts().translate(n.getValue()));
            }
            final Janela j = Janela.nova(this.user(), id, tipo, titulo, anda ? null : onde, bloco, duplo);
            if (j == null) {
                if (tipo != ContainerType.NONE && tipo != ContainerType.HUD && tipo != ContainerType.HAND && tipo != ContainerType.ARMOR) {
                    System.out.println("[CacambaBedrock] janela que ainda nao existe: " + tipo);
                    PacketFactory.sendBedrockContainerClose(this.user(), id, ContainerType.NONE);
                    PacketFactory.sendJavaSystemChat(this.user(), TextUtil.stringToNbt("\u00a7e[Ca\u00e7amba] This block does not open on Bedrock servers yet."));
                }
                return;
            }
            t.setCurrentContainer(j);
            System.out.println("[CacambaBedrock] abriu " + tipo + (duplo ? " duplo" : ""));
            final PacketWrapper abre = PacketWrapper.create(ClientboundPackets26_4.OPEN_SCREEN, this.user());
            abre.write(Types.VAR_INT, (int) id);
            abre.write(Types.VAR_INT, duplo ? BAU_DUPLO : BedrockProtocol.MAPPINGS.getBedrockToJavaContainers().get(tipo));
            abre.write(Types.TAG, TextUtil.textComponentToNbt(titulo));
            abre.send(BedrockProtocol.class);
            if (j.forno()) {
                medida(id, 3, tipo == ContainerType.FURNACE ? 200 : 100);
            }
        }
        if (this.feito == null && !this.fila.isEmpty()) {
            this.andar();
        }
    }

    private void medida(final int janela, final int qual, final int v) {
        final PacketWrapper w = PacketWrapper.create(ClientboundPackets26_4.CONTAINER_SET_DATA, this.user());
        w.write(Types.VAR_INT, janela);
        w.write(Types.SHORT, (short) qual);
        w.write(Types.SHORT, (short) Math.min(v, Short.MAX_VALUE));
        w.send(BedrockProtocol.class);
    }

    /** O fogo e a seta da fornalha, e as bolhas do suporte de pocoes. */
    void mediu(final int janela, final int qual, final int v) {
        if (this.user().get(InventoryTracker.class).getCurrentContainer() instanceof Janela j && j.containerId() == (byte) janela) {
            if (j.forno() && qual >= 0 && qual <= 2) {
                medida(janela, qual == 0 ? 2 : qual - 1, v);
            } else if (j.type() == ContainerType.BREWING_STAND && (qual == 0 || qual == 1)) {
                medida(janela, qual, v);
            }
        }
    }
}
