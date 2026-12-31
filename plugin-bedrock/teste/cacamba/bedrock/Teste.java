// Licenca: GPL-3.0-or-later
package cacamba.bedrock;

import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.connection.UserConnectionImpl;
import com.viaversion.viaversion.protocol.packet.PacketWrapperImpl;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.raphimc.viabedrock.api.model.container.Container;
import net.raphimc.viabedrock.api.model.container.player.InventoryContainer;
import net.raphimc.viabedrock.protocol.ServerboundBedrockPackets;
import net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.ContainerType;
import net.raphimc.viabedrock.protocol.model.BedrockItem;
import net.raphimc.viabedrock.protocol.types.BedrockTypes;
import net.raphimc.viabedrock.protocol.storage.InventoryTracker;

import java.lang.reflect.Field;
import java.util.*;

/** Um servidor de mentira refaz cada passo com regras proprias e confere quantidades, limites e numeros de rede. */
public final class Teste {
    static final Map<Integer, String> NOMES = Map.of(1, "minecraft:stone", 2, "minecraft:dirt", 3, "minecraft:diamond_sword", 4, "minecraft:ender_pearl", 5, "minecraft:iron_helmet", 6, "minecraft:shield", 7, "minecraft:oak_log", 8, "minecraft:oak_planks", 9, "minecraft:stick", 10, "minecraft:crafting_table");
    static Receitas receitas;
    static int rede = 1;

    static BedrockItem novo(int id, int n) { return new BedrockItem(id, (short) 0, (byte) n, null, new String[0], new String[0], 0, 0, rede++); }
    static int max(int id) { return id == 4 ? 16 : id == 3 || id == 5 || id == 6 ? 1 : 64; }
    static BedrockItem[] itens(Container c) throws Exception { Field f = Container.class.getDeclaredField("items"); f.setAccessible(true); return (BedrockItem[]) f.get(c); }
    static void certo(boolean b, String s) { if (!b) throw new AssertionError(s); }

    static Map<Integer, Integer> soma(List<Container> v) throws Exception {
        final Map<Integer, Integer> m = new TreeMap<>();
        for (final Container c : v) for (final BedrockItem i : itens(c)) if (!i.isEmpty()) m.merge(i.identifier(), i.amount(), Integer::sum);
        return m;
    }

    /** Aplica o pedido como o servidor: numero de rede errado, vaga cheia ou item trocado derrubam o teste. */
    static Map<Integer, Integer> servidor(Conta c) throws Exception {
        final Map<Integer, Integer> caiu = new TreeMap<>();
        BedrockItem saida = null;
        int gastar = 0;
        for (final Conta.Passo p : c.passos) {
            if (p.tipo() == Conta.RECEITA) {
                final Receitas.Receita r = receitas.receitas.stream().filter(q -> q.rede() == p.receita()).findFirst().orElseThrow();
                saida = novo(r.sai().get(0).identifier(), r.sai().get(0).amount() * p.n());
                certo(saida.amount() <= 64, "fez mais que uma pilha");
                gastar = (int) r.quer().stream().filter(q -> !q.vazio()).count() * p.n();
                caiu.merge(saida.identifier(), -saida.amount(), Integer::sum);
                continue;
            }
            if (p.tipo() == Conta.CRIATIVO) {
                saida = novo(receitas.criativo.stream().filter(q -> q.rede() == p.receita()).findFirst().orElseThrow().item().identifier(), 64);
                caiu.merge(saida.identifier(), -64, Integer::sum);
                continue;
            }
            if (p.tipo() == Conta.RESULTADO) continue;
            final boolean feito = p.idDe() == Conta.DO_PEDIDO;
            certo(!feito || gastar == 0, "tirou antes de gastar tudo");
            final BedrockItem[] d = feito ? new BedrockItem[51] : itens(p.de().onde());
            if (feito) d[50] = saida;
            final BedrockItem a = d[p.de().indice()];
            if (feito) a.setNetId(p.idDe());
            certo(!a.isEmpty() && a.netId() == p.idDe(), "origem " + p);
            if (p.tipo() == Conta.GASTA) gastar -= p.n();
            if (p.tipo() == Conta.LARGA || p.tipo() == Conta.GASTA || p.tipo() == Conta.DESTROI) {
                certo(p.n() > 0 && p.n() <= a.amount(), "largou demais");
                caiu.merge(a.identifier(), p.n(), Integer::sum);
            } else {
                final BedrockItem[] e = itens(p.para().onde());
                final BedrockItem b = e[p.para().indice()];
                certo((b.isEmpty() ? 0 : b.netId()) == p.idPara(), "destino " + p);
                if (p.tipo() == Conta.TROCA) {
                    certo(!b.isEmpty(), "troca com vazio");
                    d[p.de().indice()] = b; e[p.para().indice()] = a;
                    continue;
                }
                certo(p.n() > 0 && p.n() <= a.amount(), "moveu demais");
                certo(b.isEmpty() || b.identifier() == a.identifier(), "misturou itens");
                certo((b.isEmpty() ? 0 : b.amount()) + p.n() <= max(a.identifier()), "passou da pilha");
                if (b.isEmpty()) e[p.para().indice()] = novo(a.identifier(), p.n()); else b.setAmount(b.amount() + p.n());
            }
            if (feito && a.amount() == p.n()) saida = null;
            if (a.amount() == p.n()) d[p.de().indice()] = BedrockItem.empty(); else a.setAmount(a.amount() - p.n());
        }
        // No criativo sobra na saida o que nao foi pego, e o servidor joga fora; na bancada nao pode sobrar.
        if (saida != null && saida.amount() > 0) {
            certo(gastar == 0, "faltou gastar");
            caiu.merge(saida.identifier(), saida.amount(), Integer::sum);
        }
        return caiu;
    }

    // As listas, escritas como o servidor escreve.
    static void texto(ByteBuf b, String s) { BedrockTypes.UNSIGNED_VAR_INT.write(b, s.length()); b.writeBytes(s.getBytes()); }
    static void quer(ByteBuf b, String s) {
        if (s == null) { b.writeByte(0); BedrockTypes.VAR_INT.write(b, 32767); BedrockTypes.VAR_INT.write(b, 0); return; }
        b.writeByte(1);
        if (s.startsWith("#")) { texto(b, "item_tag"); texto(b, "minecraft:" + s.substring(1)); } else { texto(b, "name"); texto(b, "minecraft:" + s); }
        BedrockTypes.VAR_INT.write(b, 32767); BedrockTypes.VAR_INT.write(b, 1);
    }
    static void item(ByteBuf b, int id, int n) { BedrockTypes.VAR_INT.write(b, id); b.writeShortLE(n); b.writeByte(0); BedrockTypes.VAR_INT.write(b, 0); if (id == 0) { b.writeByte(0); return; } b.writeByte(10); b.writeShortLE(0); b.writeIntLE(0); b.writeIntLE(0); }
    static void fim(ByteBuf b, int rede) { b.writeByte(1); BedrockTypes.VAR_INT.write(b, 0); b.writeByte(1); b.writeByte(1); quer(b, "stone"); BedrockTypes.UNSIGNED_VAR_INT.write(b, rede); }
    static void forma(ByteBuf b, int l, int a, int id, int n, int rede, String... q) {
        texto(b, "x"); BedrockTypes.VAR_INT.write(b, l); BedrockTypes.VAR_INT.write(b, a); b.writeByte(q.length); for (String s : q) quer(b, s);
        b.writeByte(1); item(b, id, n); b.writeZero(16); texto(b, "crafting_table"); BedrockTypes.VAR_INT.write(b, 0); b.writeByte(1); fim(b, rede);
    }
    static Receitas listas(UserConnectionImpl u) {
        final var tipo = new net.raphimc.viabedrock.protocol.types.item.BedrockItemType(6, new com.viaversion.viaversion.libs.fastutil.ints.Int2ObjectOpenHashMap<>(), false);
        final Receitas r = new Receitas(u);
        ByteBuf b = Unpooled.buffer();
        b.writeByte(4);
        forma(b, 1, 2, 9, 4, 501, "#planks", "#planks");
        forma(b, 2, 2, 10, 1, 502, "#planks", "#planks", "#planks", "#planks");
        forma(b, 1, 3, 3, 1, 503, "diamond", "diamond", "stick");
        forma(b, 2, 2, 1, 1, 504, "dirt", null, "dirt", "dirt");
        b.writeByte(1);
        texto(b, "y"); b.writeByte(1); quer(b, "#logs"); b.writeByte(1); item(b, 8, 4); b.writeZero(16); texto(b, "crafting_table"); BedrockTypes.VAR_INT.write(b, 0); fim(b, 505);
        b.writeByte(1); b.writeZero(16); b.writeByte(9);
        b.writeByte(0);
        r.ler(b, tipo);
        certo(r.receitas.size() == 5 && b.readableBytes() == 0, "receitas " + r.receitas.size() + " sobrou " + b.readableBytes());
        b = Unpooled.buffer();
        b.writeByte(2); b.writeByte(1); texto(b, "grupo"); item(b, 1, 1); b.writeByte(2); texto(b, ""); item(b, 0, 0);
        b.writeByte(3); for (int i : new int[]{1, 2, 8}) { b.writeByte(20 + i); item(b, i, 1); b.writeByte(0); }
        r.lerCriativo(b, tipo);
        certo(r.criativo.size() == 3 && b.readableBytes() == 0, "criativo");
        return r;
    }

    /** Uma ligacao que so existe: aqui ninguem manda nada. */
    static UserConnectionImpl ligacao() throws Exception {
        final Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
        f.setAccessible(true);
        return (UserConnectionImpl) ((sun.misc.Unsafe) f.get(null)).allocateInstance(UserConnectionImpl.class);
    }

    public static void main(String[] x) throws Exception {
        final UserConnectionImpl u = ligacao();
        receitas = listas(u);
        int fabricou = 0, criou = 0;
        final Random r = new Random(7);
        int cliques = 0, passos = 0;
        final int[] porAcao = new int[7];
        for (int volta = 0; volta < 400; volta++) {
            final InventoryTracker t = new InventoryTracker(u);
            final InventoryContainer inv = t.getInventoryContainer();
            final ContainerType tipo = new ContainerType[]{null, ContainerType.CONTAINER, ContainerType.WORKBENCH, ContainerType.FURNACE, ContainerType.BREWING_STAND, ContainerType.HOPPER, ContainerType.CONTAINER, ContainerType.WORKBENCH}[volta % 8];
            final Container aberto = tipo == null ? new InventoryContainer(u, (byte) 1, null, inv) : Janela.nova(u, (byte) 2, tipo, null, null, "barrel", volta % 8 == 6);
            final int bau = tipo == null ? 0 : ((Janela) aberto).vagas, lado = tipo == null ? 2 : tipo == ContainerType.WORKBENCH ? 3 : 0;
            final List<Container> tudo = new ArrayList<>(List.of(inv, t.getArmorContainer(), t.getOffhandContainer(), t.getHudContainer()));
            if (bau > 0) tudo.add(aberto);
            for (final Container c : List.of(inv, aberto)) for (int i = 0; i < c.size(); i++) if (r.nextInt(3) > 0) { final int id = 1 + r.nextInt(10); itens(c)[i] = novo(id, 1 + r.nextInt(max(id))); }
            for (int k = 0; k < 200; k++) {
                final int acao = new int[]{0, 0, 0, 1, 2, 4, 5, 6}[r.nextInt(8)], total = bau == 0 ? 46 : bau + 36;
                final int botao = acao == 5 ? r.nextInt(2) * 4 + 2 : acao == 2 ? (r.nextInt(5) == 0 ? 40 : r.nextInt(9)) : r.nextInt(2);
                final int vaga = acao == 0 && r.nextInt(15) == 0 ? -999 : r.nextInt(total);
                final List<Integer> vagas = new ArrayList<>();
                if (acao == 5) for (int q = 0; q < 1 + r.nextInt(12); q++) vagas.add(r.nextInt(total));
                final Conta c = new Conta(t, NOMES, aberto, receitas);
                if (lado > 0 && r.nextInt(3) == 0) {
                    // Monta uma receita na grade e clica no resultado.
                    for (int i = 0; i < lado * lado; i++) itens(t.getHudContainer())[(lado == 2 ? 28 : 32) + i] = BedrockItem.empty();
                    final int[][] g = {{8, 0, 8, 0}, {8, 8, 8, 8}, {7, 0, 0, 0}, {2, 0, 2, 2}, {0, 2, 2, 2}, {0, 0, 0, 7}, {0, 8, 0, 8}};
                    final int[] q = g[r.nextInt(g.length)];
                    for (int i = 0; i < 4; i++) if (q[i] > 0) itens(t.getHudContainer())[(lado == 2 ? 28 + i : 32 + i % 2 + i / 2 * 3)] = novo(q[i], 1 + r.nextInt(64));
                    certo(!c.resultado().isEmpty(), "nao achou a receita " + Arrays.toString(q));
                    c.clicar(new Fila.Clique(0, 0, r.nextInt(2), new int[]{0, 1, 2, 4}[r.nextInt(4)], List.of()));
                    if (!c.passos.isEmpty()) fabricou++;
                } else if (tipo == null && r.nextInt(3) == 0) {
                    final int id = 1 + r.nextInt(10), n = r.nextInt(4) == 0 ? 0 : 1 + r.nextInt(max(id));
                    c.criar(r.nextInt(8) == 0 ? -1 : 5 + r.nextInt(41), n, receitas.criativo.stream().filter(q -> q.item().identifier() == id).findFirst().orElse(null), i -> n > 0 && i.identifier() == id, i -> i.identifier() == 1 || i.identifier() == 2 || i.identifier() == 8);
                    if (!c.passos.isEmpty()) criou++;
                } else {
                    c.clicar(new Fila.Clique(0, vaga, botao, acao, vagas));
                }
                final Map<Integer, Integer> antes = soma(tudo);
                servidor(c).forEach((i, n) -> antes.merge(i, -n, Integer::sum));
                antes.values().removeIf(n -> n == 0);
                certo(antes.equals(soma(tudo)), "sumiu ou apareceu item: " + antes + " " + soma(tudo));
                for (final Map.Entry<Conta.Vaga, BedrockItem> e : c.agora.entrySet()) {
                    final BedrockItem la = itens(e.getKey().onde())[e.getKey().indice()], ca = e.getValue();
                    certo(la.isEmpty() == ca.isEmpty() && (la.isEmpty() || la.identifier() == ca.identifier() && la.amount() == ca.amount()), "conta diferente em " + e.getKey());
                }
                cliques++; passos += c.passos.size(); if (!c.passos.isEmpty()) porAcao[acao]++;
            }
        }
        System.out.println(cliques + " cliques, " + passos + " passos, com efeito por acao " + Arrays.toString(porAcao) + ", fabricou " + fabricou + ", criativo " + criou);

        final InventoryTracker t = new InventoryTracker(u);
        rede = 300;
        itens(t.getInventoryContainer())[0] = novo(1, 10);
        for (final int[] q : new int[][]{{36, 0, 0}, {36, 0, 4}, {0, 0, 0}}) {
            final Conta c = new Conta(t, NOMES, new InventoryContainer(u, (byte) 1, null, t.getInventoryContainer()), receitas);
            if (q[0] == 0) itens(t.getHudContainer())[28] = novo(7, 3);
            c.clicar(new Fila.Clique(0, q[0], q[1], q[2], List.of()));
            final PacketWrapper w = new PacketWrapperImpl(ServerboundBedrockPackets.ITEM_STACK_REQUEST, null, u);
            Fila.escrever(w, -1, c);
            final ByteBuf b = Unpooled.buffer();
            w.writeToBuffer(b);
            System.out.println(ByteBufUtil.hexDump(b));
        }
    }
}
