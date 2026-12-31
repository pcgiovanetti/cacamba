// Licenca: GPL-3.0-or-later
package cacamba.bedrock;

import com.viaversion.viaversion.api.connection.UserConnection;
import net.raphimc.viabedrock.api.model.container.Container;
import net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.ContainerEnumName;
import net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.ContainerType;
import net.raphimc.viabedrock.protocol.model.BedrockItem;
import net.raphimc.viabedrock.protocol.rewriter.ItemRewriter;
import net.raphimc.viabedrock.protocol.storage.InventoryTracker;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Transforma um clique do Java nos passos do Bedrock, com as contas de quanto vai para onde. */
final class Conta {

    static final int PEGA = 0, POE = 1, TROCA = 2, LARGA = 3, DESTROI = 4, GASTA = 5, SAIDA = 6, RECEITA = 12, CRIATIVO = 14, RESULTADO = 20;
    static final int CLIQUE = 0, SHIFT = 1, TECLA = 2, JOGA = 4, ARRASTA = 5, JUNTA = 6, CRIA = 7;
    /** O numero de rede do que acabou de ser feito e o do proprio pedido. */
    static final int DO_PEDIDO = Integer.MIN_VALUE;

    /** Uma vaga: onde o tradutor guarda o item e como o Bedrock chama ela. */
    record Vaga(Container onde, int indice, ContainerEnumName nome, int numero) {}

    record Passo(int tipo, int n, Vaga de, int idDe, Vaga para, int idPara, int receita, List<BedrockItem> feito) {
        Passo(final int tipo, final int n, final Vaga de, final int idDe, final Vaga para, final int idPara) {
            this(tipo, n, de, idDe, para, idPara, 0, List.of());
        }
    }

    final List<Passo> passos = new ArrayList<>();
    /** Como ficam as vagas mexidas. */
    final Map<Vaga, BedrockItem> agora = new LinkedHashMap<>();

    private final InventoryTracker t;
    private final Map<Integer, String> nomes;
    private final Container aberto;
    private final Vaga mao;
    /** Quantas vagas a janela tem antes das do jogador; -1 no inventario. */
    private final int bau;
    private final Receitas receitas;
    private final Vaga saida;

    Conta(final UserConnection u, final Container aberto) {
        this(u.get(InventoryTracker.class), u.get(ItemRewriter.class).getItems().inverse(), aberto, Fila.receitas(u));
    }

    Conta(final InventoryTracker t, final Map<Integer, String> nomes, final Container aberto, final Receitas receitas) {
        this.receitas = receitas;
        this.saida = new Vaga(t.getHudContainer(), 50, ContainerEnumName.CreatedOutputContainer, 50);
        this.t = t;
        this.nomes = nomes;
        this.aberto = aberto;
        this.mao = new Vaga(this.t.getHudContainer(), 0, ContainerEnumName.CursorContainer, 0);
        this.bau = aberto.type() == ContainerType.INVENTORY ? -1 : aberto instanceof Janela j ? j.vagas : aberto.size();
    }

    // Vagas

    private Vaga bolso(final int i) {
        return new Vaga(this.t.getInventoryContainer(), i, i < 9 ? ContainerEnumName.HotbarContainer : ContainerEnumName.InventoryContainer, i);
    }

    private Vaga armadura(final int i) {
        return new Vaga(this.t.getArmorContainer(), i, ContainerEnumName.ArmorContainer, i);
    }

    private Vaga outraMao() {
        return new Vaga(this.t.getOffhandContainer(), 0, ContainerEnumName.OffhandContainer, 1);
    }

    private Vaga doBau(final int i) {
        return this.aberto instanceof Janela j ? j.vaga(this.t, i) : new Vaga(this.aberto, i, ContainerEnumName.LevelEntityContainer, i);
    }

    /** A vaga de um numero do Java. */
    private Vaga vaga(final int s) {
        if (s < 0) {
            return null;
        }
        if (this.bau >= 0) {
            final int b = s - this.bau;
            return b < 0 ? this.doBau(s) : b < 27 ? this.bolso(b + 9) : b < 36 ? this.bolso(b - 27) : null;
        }
        if (s >= 1 && s <= 4) {
            return new Vaga(this.t.getHudContainer(), 27 + s, ContainerEnumName.CraftingInputContainer, 27 + s);
        }
        return s >= 5 && s <= 8 ? this.armadura(s - 5) : s >= 9 && s <= 35 ? this.bolso(s) : s >= 36 && s <= 44 ? this.bolso(s - 36) : s == 45 ? this.outraMao() : null;
    }

    // Contas

    private BedrockItem item(final Vaga v) {
        final BedrockItem i = this.agora.get(v);
        return i != null ? i : v.onde.getItem(v.indice);
    }

    private static int id(final BedrockItem i) {
        return i.isEmpty() || i.netId() == null ? 0 : i.netId();
    }

    String nomeInteiro(final BedrockItem i) {
        return this.nomes.getOrDefault(i.identifier(), "");
    }

    private String nome(final BedrockItem i) {
        final String n = this.nomes.get(i.identifier());
        return n == null ? "" : n.substring(n.indexOf(':') + 1);
    }

    private int cabe(final Vaga v, final BedrockItem i) {
        return v.nome == ContainerEnumName.ArmorContainer ? 1 : Pilhas.maximo(this.nome(i));
    }

    /** Quantos deste item ainda entram na vaga. */
    private int sobra(final Vaga v, final BedrockItem i) {
        if (soTira(v)) {
            return 0;
        }
        final BedrockItem ja = this.item(v);
        return ja.isEmpty() ? this.cabe(v, i) : ja.isDifferent(i) ? 0 : Math.max(0, this.cabe(v, i) - ja.amount());
    }

    private void mover(final Vaga de, final Vaga para, final int quantos) {
        final BedrockItem a = this.item(de).copy();
        final int n = Math.min(quantos, a.amount());
        if (n <= 0) {
            return;
        }
        final BedrockItem b = this.item(para);
        this.passos.add(new Passo(para == this.mao ? PEGA : POE, n, de, id(a), para, id(b)));
        final BedrockItem novo = b.isEmpty() ? a.copy() : b.copy();
        novo.setAmount((b.isEmpty() ? 0 : b.amount()) + n);
        this.agora.put(para, novo);
        this.tirar(de, a, n);
    }

    private void tirar(final Vaga de, final BedrockItem a, final int n) {
        a.setAmount(a.amount() - n);
        this.agora.put(de, a.amount() == 0 ? BedrockItem.empty() : a);
    }

    private static boolean soTira(final Vaga v) {
        return v.nome == ContainerEnumName.FurnaceResultContainer;
    }

    private void trocar(final Vaga a, final Vaga b) {
        if (soTira(a) || soTira(b)) {
            return;
        }
        final BedrockItem x = this.item(a), y = this.item(b);
        this.passos.add(new Passo(TROCA, 0, a, id(x), b, id(y)));
        this.agora.put(a, y.copy());
        this.agora.put(b, x.copy());
    }

    private void largar(final Vaga de, final int quantos) {
        final BedrockItem a = this.item(de).copy();
        final int n = Math.min(quantos, a.amount());
        if (!a.isEmpty() && n > 0) {
            this.passos.add(new Passo(LARGA, n, de, id(a), null, 0));
            this.tirar(de, a, n);
        }
    }

    void clicar(final Fila.Clique c) {
        final Vaga v = this.vaga(c.vaga());
        final BedrockItem mao = this.item(this.mao);
        if (c.vaga() == 0 && this.lado() > 0 && c.acao() != ARRASTA && c.acao() != JUNTA) {
            this.fabricar(c.acao(), c.botao());
            return;
        }
        switch (c.acao()) {
            case CLIQUE -> {
                if (c.vaga() == -999) {
                    this.largar(this.mao, c.botao() == 0 ? 64 : 1);
                } else if (v != null) {
                    this.clique(v, c.botao() == 0);
                }
            }
            case SHIFT -> {
                if (v != null && !this.item(v).isEmpty()) {
                    this.guardar(v);
                }
            }
            case TECLA -> {
                final Vaga h = c.botao() == 40 ? this.outraMao() : c.botao() >= 0 && c.botao() < 9 ? this.bolso(c.botao()) : null;
                if (v == null || h == null || h.equals(v)) {
                    return;
                }
                if (this.item(v).isEmpty()) {
                    if (!soTira(v)) {
                        this.mover(h, v, this.cabe(v, this.item(h)));
                    }
                } else if (this.item(h).isEmpty()) {
                    this.mover(v, h, 64);
                } else {
                    this.trocar(v, h);
                }
            }
            case JOGA -> {
                if (v != null && mao.isEmpty()) {
                    this.largar(v, c.botao() == 0 ? 1 : 64);
                }
            }
            case ARRASTA -> this.arrastar(c.vagas(), (c.botao() >> 2) & 3);
            case JUNTA -> this.juntar();
            default -> { }
        }
    }

    private void clique(final Vaga v, final boolean esquerdo) {
        final BedrockItem mao = this.item(this.mao), la = this.item(v);
        if (mao.isEmpty()) {
            this.mover(v, this.mao, esquerdo ? la.amount() : (la.amount() + 1) / 2);
        } else if (soTira(v)) {
            if (this.sobra(this.mao, la) >= la.amount()) {
                this.mover(v, this.mao, la.amount());
            }
        } else if (la.isEmpty() || !la.isDifferent(mao)) {
            this.mover(this.mao, v, Math.min(esquerdo ? 64 : 1, this.sobra(v, mao)));
        } else if (mao.amount() <= this.cabe(v, mao)) {
            this.trocar(this.mao, v);
        }
    }

    private void guardar(final Vaga v) {
        final List<Vaga> para = new ArrayList<>();
        final boolean bolso = v.onde == this.t.getInventoryContainer();
        if (this.bau >= 0) {
            if (bolso) {
                this.destinos(this.nome(this.item(v)), para);
            } else {
                for (int i = 8; i >= 0; i--) {
                    para.add(this.bolso(i));
                }
                for (int i = 35; i >= 9; i--) {
                    para.add(this.bolso(i));
                }
            }
        } else {
            final int veste = bolso ? Pilhas.veste(this.nome(this.item(v))) : -1;
            final Vaga roupa = veste < 0 ? null : veste == 4 ? this.outraMao() : this.armadura(veste);
            if (roupa != null && this.item(roupa).isEmpty()) {
                this.mover(v, roupa, this.cabe(roupa, this.item(v)));
                return;
            }
            for (int i = 9; i < 36; i++) {
                if (!bolso || v.indice < 9) {
                    para.add(this.bolso(i));
                }
            }
            for (int i = 0; i < 9; i++) {
                if (!bolso || v.indice >= 9) {
                    para.add(this.bolso(i));
                }
            }
        }
        // Primeiro completa as pilhas que ja existem; depois usa as vagas vazias.
        for (final boolean vazia : new boolean[]{false, true}) {
            for (final Vaga p : para) {
                final BedrockItem i = this.item(v);
                if (!i.isEmpty() && this.item(p).isEmpty() == vazia) {
                    this.mover(v, p, this.sobra(p, i));
                }
            }
        }
    }

    /** Onde o Shift poe um item do jogador na janela aberta. */
    private void destinos(final String n, final List<Vaga> para) {
        final Janela j = this.aberto instanceof Janela x ? x : null;
        if (j != null && j.forno()) {
            para.add(this.doBau(Pilhas.combustivel(n) ? 1 : 0));
        } else if (j != null && j.type() == ContainerType.BREWING_STAND) {
            if (n.equals("glass_bottle") || n.endsWith("potion")) {
                for (int i = 0; i < 3; i++) {
                    para.add(this.doBau(i));
                }
            } else {
                para.add(this.doBau(n.equals("blaze_powder") ? 4 : 3));
                para.add(this.doBau(3));
            }
        } else {
            for (int i = j != null && j.bancada() ? 1 : 0; i < this.bau; i++) {
                para.add(this.doBau(i));
            }
        }
    }

    // Fabricacao

    /** O lado da grade de fabricar da janela aberta; 0 se ela nao tem. */
    private int lado() {
        return this.bau < 0 ? 2 : this.aberto instanceof Janela j && j.bancada() ? 3 : 0;
    }

    private Receitas.Achada achar() {
        final int lado = this.lado();
        if (lado == 0) {
            return null;
        }
        final String[] nomes = new String[lado * lado];
        final BedrockItem[] itens = new BedrockItem[lado * lado];
        for (int i = 0; i < itens.length; i++) {
            itens[i] = this.item(this.vaga(i + 1));
            nomes[i] = itens[i].isEmpty() ? null : this.nomes.get(itens[i].identifier());
        }
        return this.receitas.achar(nomes, itens, lado);
    }

    /** O que a grade faz agora; nulo quando a janela nao fabrica. */
    BedrockItem resultado() {
        if (this.lado() == 0) {
            return null;
        }
        final Receitas.Achada a = this.achar();
        return a == null ? BedrockItem.empty() : a.receita().sai().get(0);
    }

    private void fabricar(final int acao, final int botao) {
        final Receitas.Achada a = this.achar();
        if (a == null) {
            return;
        }
        final List<BedrockItem> sai = a.receita().sai();
        final BedrockItem feito = sai.get(0).copy();
        feito.setNetId(null);
        final BedrockItem mao = this.item(this.mao);
        final List<Vaga> bolso = new ArrayList<>();
        for (int i = 8; i >= 0; i--) {
            bolso.add(this.bolso(i));
        }
        for (int i = 35; i >= 9; i--) {
            bolso.add(this.bolso(i));
        }
        int vezes = 1;
        Vaga para = null;
        switch (acao) {
            case CLIQUE -> {
                if (this.sobra(this.mao, feito) < feito.amount()) {
                    return;
                }
                para = this.mao;
            }
            case TECLA -> {
                para = botao == 40 ? this.outraMao() : this.bolso(botao);
                if (!this.item(para).isEmpty()) {
                    return;
                }
            }
            case SHIFT -> {
                vezes = sai.size() > 1 ? 1 : Math.max(1, this.cabe(this.mao, feito) / feito.amount());
                for (int i = 0; i < a.gasta().length; i++) {
                    if (a.gasta()[i] > 0) {
                        vezes = Math.min(vezes, this.item(this.vaga(i + 1)).amount() / a.gasta()[i]);
                    }
                }
                vezes = Math.min(vezes, bolso.stream().mapToInt(v -> this.sobra(v, feito)).sum() / feito.amount());
                if (vezes == 0) {
                    return;
                }
            }
            case JOGA -> {
                if (!mao.isEmpty()) {
                    return;
                }
            }
            default -> {
                return;
            }
        }
        this.passos.add(new Passo(RECEITA, vezes, null, 0, null, 0, a.receita().rede(), List.of()));
        this.passos.add(new Passo(RESULTADO, vezes, null, 0, null, 0, 0, sai));
        for (int i = 0; i < a.gasta().length; i++) {
            if (a.gasta()[i] > 0) {
                final Vaga v = this.vaga(i + 1);
                final BedrockItem x = this.item(v).copy();
                final String resto = Pilhas.resto(this.nome(x));
                this.passos.add(new Passo(GASTA, vezes * a.gasta()[i], v, id(x), null, 0));
                this.tirar(v, x, vezes * a.gasta()[i]);
                // Quando a receita ja devolve o balde, ele nao fica tambem na grade.
                if (resto != null && sai.size() == 1 && this.item(v).isEmpty()) {
                    this.nomes.forEach((k, n) -> {
                        if (n.equals("minecraft:" + resto)) {
                            this.agora.put(v, new BedrockItem(k));
                        }
                    });
                }
            }
        }
        for (int i = 0; i < sai.size(); i++) {
            final BedrockItem x = sai.get(i).copy();
            if (x.isEmpty()) {
                continue;
            }
            x.setNetId(null);
            if (sai.size() > 1) {
                this.passos.add(new Passo(SAIDA, i, null, 0, null, 0));
            }
            int falta = vezes * x.amount();
            if (i == 0 && para != null) {
                this.receber(para, x, falta);
                continue;
            }
            for (final boolean vazia : new boolean[]{false, true}) {
                for (final Vaga v : bolso) {
                    if (falta > 0 && (i > 0 || acao == SHIFT) && this.item(v).isEmpty() == vazia) {
                        falta -= this.receber(v, x, Math.min(falta, this.sobra(v, x)));
                    }
                }
            }
            if (falta > 0) {
                this.passos.add(new Passo(LARGA, falta, this.saida, DO_PEDIDO, null, 0));
            }
        }
    }

    /** Leva o que acabou de ser feito para uma vaga. */
    private int receber(final Vaga v, final BedrockItem x, final int n) {
        if (n > 0) {
            final BedrockItem ja = this.item(v);
            this.passos.add(new Passo(v == this.mao ? PEGA : POE, n, this.saida, DO_PEDIDO, v, id(ja)));
            final BedrockItem novo = ja.isEmpty() ? x.copy() : ja.copy();
            novo.setAmount((ja.isEmpty() ? 0 : ja.amount()) + n);
            this.agora.put(v, novo);
        }
        return n;
    }

    // Criativo

    /** Como os itens do Bedrock se comparam com o que o Java pediu. */
    interface Igual {
        boolean e(BedrockItem i);
    }

    /** O Java manda como a vaga deve ficar; `do_` e o item pronto do criativo, se existe. Vaga -1 e jogar no chao. */
    void criar(final int s, final int quer, final Receitas.DoCriativo do_, final Igual igual, final java.util.function.Predicate<BedrockItem> temIgual) {
        final Vaga v = this.vaga(s);
        if (v == null) {
            if (s < 0 && quer > 0) {
                if (igual.e(this.item(this.mao))) {
                    this.largar(this.mao, quer);
                } else if (do_ != null) {
                    this.sairDoCriativo(do_);
                    this.passos.add(new Passo(LARGA, quer, this.saida, DO_PEDIDO, null, 0));
                }
            }
            return;
        }
        final BedrockItem ja = this.item(v).copy();
        if (!ja.isEmpty() && quer > 0 && igual.e(ja)) {
            if (quer < ja.amount()) {
                this.destruir(v, ja.amount() - quer);
            } else if (quer > ja.amount() && do_ != null) {
                this.sairDoCriativo(do_);
                this.receber(v, do_.item(), quer - ja.amount());
            }
            return;
        }
        final boolean daMao = quer > 0 && igual.e(this.item(this.mao));
        if (quer > 0 && !daMao && do_ == null) {
            return;
        }
        if (!ja.isEmpty()) {
            if (daMao) {
                this.trocar(this.mao, v);
                return;
            }
            if (temIgual.test(ja)) {
                this.destruir(v, ja.amount());
            } else {
                // Este nao da para pegar de novo no criativo: espera na mao ate o Java dizer onde vai.
                if (!this.item(this.mao).isEmpty()) {
                    return;
                }
                this.mover(v, this.mao, ja.amount());
            }
        }
        if (daMao) {
            this.mover(this.mao, v, quer);
        } else if (quer > 0) {
            this.sairDoCriativo(do_);
            this.receber(v, do_.item(), quer);
        }
    }

    private void destruir(final Vaga v, final int n) {
        final BedrockItem a = this.item(v).copy();
        this.passos.add(new Passo(DESTROI, n, v, id(a), null, 0));
        this.tirar(v, a, n);
    }

    private void sairDoCriativo(final Receitas.DoCriativo d) {
        final BedrockItem x = d.item().copy();
        x.setAmount(Pilhas.maximo(this.nome(x)));
        this.passos.add(new Passo(CRIATIVO, 1, null, 0, null, 0, d.rede(), List.of()));
        this.passos.add(new Passo(RESULTADO, 1, null, 0, null, 0, 0, List.of(x)));
    }

    private void arrastar(final List<Integer> vagas, final int tipo) {
        final BedrockItem mao = this.item(this.mao);
        if (mao.isEmpty() || tipo > 1) {
            return;
        }
        final List<Vaga> onde = new ArrayList<>();
        for (final int s : vagas) {
            final Vaga v = this.vaga(s);
            if (v != null && s != (this.lado() > 0 ? 0 : -1) && !onde.contains(v) && onde.size() < mao.amount() && this.sobra(v, mao) > 0) {
                onde.add(v);
            }
        }
        if (onde.isEmpty()) {
            return;
        }
        final int cada = tipo == 1 ? 1 : mao.amount() / onde.size();
        for (final Vaga v : onde) {
            this.mover(this.mao, v, Math.min(cada, this.sobra(v, mao)));
        }
    }

    private void juntar() {
        final BedrockItem mao = this.item(this.mao);
        if (mao.isEmpty()) {
            return;
        }
        final int total = this.bau >= 0 ? this.bau + 36 : 46;
        for (final boolean cheia : new boolean[]{false, true}) {
            for (int s = 0; s < total; s++) {
                final Vaga v = this.vaga(s);
                if (v == null || this.item(v).isEmpty() || this.item(v).isDifferent(mao)) {
                    continue;
                }
                if ((this.item(v).amount() >= this.cabe(v, mao)) == cheia) {
                    this.mover(v, this.mao, this.sobra(this.mao, mao));
                }
            }
        }
    }

    /** O que o servidor respondeu vale mais que a nossa conta. */
    void acertar(final ContainerEnumName nome, final int numero, final int quantos, final Integer rede) {
        for (final Map.Entry<Vaga, BedrockItem> e : this.agora.entrySet()) {
            if (e.getKey().numero == numero && familia(e.getKey().nome) == familia(nome)) {
                if (quantos == 0) {
                    e.setValue(BedrockItem.empty());
                } else {
                    e.getValue().setAmount(quantos);
                    e.getValue().setNetId(rede);
                }
            }
        }
    }

    private static ContainerEnumName familia(final ContainerEnumName n) {
        return n == ContainerEnumName.HotbarContainer || n == ContainerEnumName.InventoryContainer ? ContainerEnumName.CombinedHotbarAndInventoryContainer : n;
    }
}
