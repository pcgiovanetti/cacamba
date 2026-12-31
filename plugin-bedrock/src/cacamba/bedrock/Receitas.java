// Licenca: GPL-3.0-or-later
package cacamba.bedrock;

import com.viaversion.viaversion.api.connection.StoredObject;
import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.type.Type;
import io.netty.buffer.ByteBuf;
import net.raphimc.viabedrock.protocol.model.BedrockItem;
import net.raphimc.viabedrock.protocol.types.BedrockTypes;

import java.util.ArrayList;
import java.util.List;

/** As receitas de bancada e os itens do criativo que o servidor mandou. */
final class Receitas extends StoredObject {

    static final int QUALQUER = 32767;

    /** Um ingrediente: um nome, ou os grupos em que ele pode estar. */
    record Quer(String nome, int dado, List<String> grupos, int n) {
        boolean vazio() {
            return this.nome == null && this.grupos.isEmpty();
        }

        boolean serve(final String item, final int d) {
            if (this.nome != null) {
                return this.nome.equals(item) && (this.dado == QUALQUER || this.dado == d || this.dado == 0 && d == 0);
            }
            return this.grupos.stream().anyMatch(g -> Pilhas.noGrupo(g, item));
        }
    }

    /** `largura` 0 e a receita sem forma. */
    record Receita(int rede, int largura, int altura, boolean espelha, List<Quer> quer, List<BedrockItem> sai) {}

    record DoCriativo(int rede, BedrockItem item) {}

    /** A receita achada e quanto cada vaga da grade gasta. */
    record Achada(Receita receita, int[] gasta) {}

    final List<Receita> receitas = new ArrayList<>();
    final List<DoCriativo> criativo = new ArrayList<>();

    Receitas(final UserConnection u) {
        super(u);
    }

    // Leitura

    synchronized void ler(final ByteBuf b, final Type<BedrockItem> tipo) {
        final List<Receita> novas = new ArrayList<>();
        for (int n = conta(b); n > 0; n--) {
            comForma(b, tipo, novas);
        }
        for (int n = conta(b); n > 0; n--) {
            semForma(b, tipo, novas);
        }
        for (int n = conta(b); n > 0; n--) { // feitas pelo proprio jogo: fogos, tinturas, copia de livro
            b.skipBytes(16);
            conta(b);
        }
        for (int n = conta(b); n > 0; n--) { // guardam os dados do item, como a caixa de shulker tingida
            semForma(b, tipo, novas);
        }
        this.receitas.clear();
        this.receitas.addAll(novas);
    }

    synchronized void lerCriativo(final ByteBuf b, final Type<BedrockItem> tipo) {
        final List<DoCriativo> novos = new ArrayList<>();
        for (int n = conta(b); n > 0; n--) {
            b.skipBytes(1);
            texto(b);
            item(b, tipo);
        }
        for (int n = conta(b); n > 0; n--) {
            final int rede = conta(b);
            final BedrockItem i = item(b, tipo);
            conta(b);
            if (!i.isEmpty()) {
                novos.add(new DoCriativo(rede, i));
            }
        }
        this.criativo.clear();
        this.criativo.addAll(novos);
    }

    private static void comForma(final ByteBuf b, final Type<BedrockItem> tipo, final List<Receita> v) {
        texto(b);
        final int l = inteiro(b), a = inteiro(b);
        final List<Quer> quer = queres(b);
        final List<BedrockItem> sai = itens(b, tipo);
        b.skipBytes(16);
        final String bloco = texto(b);
        inteiro(b);
        final boolean espelha = b.readBoolean();
        final int rede = fim(b);
        if ("crafting_table".equals(bloco) && !sai.isEmpty() && quer.size() == l * a) {
            v.add(new Receita(rede, l, a, espelha, quer, sai));
        }
    }

    private static void semForma(final ByteBuf b, final Type<BedrockItem> tipo, final List<Receita> v) {
        texto(b);
        final List<Quer> quer = queres(b);
        final List<BedrockItem> sai = itens(b, tipo);
        b.skipBytes(16);
        final String bloco = texto(b);
        inteiro(b);
        final int rede = fim(b);
        if ("crafting_table".equals(bloco) && !sai.isEmpty() && !quer.isEmpty()) {
            v.add(new Receita(rede, 0, 0, false, quer, sai));
        }
    }

    /** Quando a receita aparece no livro, que aqui nao interessa, e o numero dela. */
    private static int fim(final ByteBuf b) {
        if (b.readBoolean()) {
            inteiro(b);
            if (b.readBoolean()) {
                queres(b);
            }
        }
        return conta(b);
    }

    private static List<Quer> queres(final ByteBuf b) {
        final List<Quer> v = new ArrayList<>();
        for (int n = conta(b); n > 0; n--) {
            String nome = null;
            int dado = QUALQUER;
            List<String> grupos = List.of();
            if (conta(b) == 0) {
                inteiro(b);
            } else {
                switch (texto(b)) {
                    case "name" -> {
                        nome = texto(b);
                        dado = inteiro(b);
                    }
                    case "tags" -> {
                        grupos = new ArrayList<>();
                        final java.util.regex.Matcher m = java.util.regex.Pattern.compile("'([^']+)'").matcher(texto(b));
                        while (m.find()) {
                            grupos.add(m.group(1));
                        }
                        inteiro(b);
                    }
                    case "item_tag" -> {
                        grupos = List.of(texto(b));
                        inteiro(b);
                    }
                    default -> throw new IllegalStateException("ingrediente desconhecido");
                }
            }
            v.add(new Quer(nome, dado, grupos, Math.max(1, inteiro(b))));
        }
        return v;
    }

    private static List<BedrockItem> itens(final ByteBuf b, final Type<BedrockItem> tipo) {
        final List<BedrockItem> v = new ArrayList<>();
        for (int n = conta(b); n > 0; n--) {
            v.add(item(b, tipo));
        }
        return v;
    }

    /** O tipo do tradutor para no numero quando o item e vazio, mas o resto vem do mesmo jeito. */
    private static BedrockItem item(final ByteBuf b, final Type<BedrockItem> tipo) {
        final int onde = b.readerIndex();
        if (inteiro(b) != 0) {
            b.readerIndex(onde);
            return tipo.read(b);
        }
        b.skipBytes(2);
        conta(b);
        inteiro(b);
        b.skipBytes(conta(b));
        return BedrockItem.empty();
    }

    private static int conta(final ByteBuf b) {
        return BedrockTypes.UNSIGNED_VAR_INT.read(b);
    }

    private static int inteiro(final ByteBuf b) {
        return BedrockTypes.VAR_INT.read(b);
    }

    private static String texto(final ByteBuf b) {
        return BedrockTypes.STRING.read(b);
    }

    // Procura

    /** `nomes` e `itens` sao a grade, linha por linha; nome nulo e vaga vazia. */
    synchronized Achada achar(final String[] nomes, final BedrockItem[] itens, final int lado) {
        int x0 = lado, y0 = lado, x1 = -1, y1 = -1, cheias = 0;
        for (int i = 0; i < nomes.length; i++) {
            if (nomes[i] != null) {
                x0 = Math.min(x0, i % lado);
                x1 = Math.max(x1, i % lado);
                y0 = Math.min(y0, i / lado);
                y1 = Math.max(y1, i / lado);
                cheias++;
            }
        }
        if (cheias == 0) {
            return null;
        }
        for (final Receita r : this.receitas) {
            final int[] g = new int[nomes.length];
            if (r.largura == 0) {
                if (r.quer.size() == cheias && casar(r, 0, nomes, itens, g)) {
                    return new Achada(r, g);
                }
            } else if (r.largura == x1 - x0 + 1 && r.altura == y1 - y0 + 1
                    && (naForma(r, false, x0, y0, lado, nomes, itens, g) || r.espelha && naForma(r, true, x0, y0, lado, nomes, itens, g))) {
                return new Achada(r, g);
            }
        }
        return null;
    }

    private static boolean serve(final Quer q, final String nome, final BedrockItem i) {
        return nome != null && i.amount() >= q.n && q.serve(nome, i.data());
    }

    private static boolean naForma(final Receita r, final boolean espelho, final int x0, final int y0, final int lado, final String[] nomes, final BedrockItem[] itens, final int[] g) {
        java.util.Arrays.fill(g, 0);
        for (int y = 0; y < r.altura; y++) {
            for (int x = 0; x < r.largura; x++) {
                final Quer q = r.quer.get(y * r.largura + (espelho ? r.largura - 1 - x : x));
                final int s = (y0 + y) * lado + x0 + x;
                if (q.vazio() ? nomes[s] != null : !serve(q, nomes[s], itens[s])) {
                    return false;
                }
                g[s] = q.vazio() ? 0 : q.n;
            }
        }
        return true;
    }

    private static boolean casar(final Receita r, final int k, final String[] nomes, final BedrockItem[] itens, final int[] g) {
        if (k == r.quer.size()) {
            return true;
        }
        for (int s = 0; s < nomes.length; s++) {
            if (g[s] == 0 && serve(r.quer.get(k), nomes[s], itens[s])) {
                g[s] = r.quer.get(k).n;
                if (casar(r, k + 1, nomes, itens, g)) {
                    return true;
                }
                g[s] = 0;
            }
        }
        return false;
    }
}
