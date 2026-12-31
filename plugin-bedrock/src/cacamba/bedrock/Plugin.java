// Licenca: GPL-3.0-or-later
package cacamba.bedrock;

import com.viaversion.viaversion.api.Via;
import com.viaversion.viaversion.api.protocol.packet.PacketWrapper;
import com.viaversion.viaversion.api.type.Types;
import com.viaversion.viaversion.protocols.v26_2to26_3.packet.ServerboundPackets26_3;
import com.viaversion.viaversion.api.type.Type;
import com.viaversion.viaversion.api.type.types.version.VersionedTypes;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.raphimc.viabedrock.protocol.model.BedrockItem;
import net.raphimc.viabedrock.protocol.rewriter.ItemRewriter;
import net.raphimc.viabedrock.protocol.types.BedrockTypes;
import net.lenni0451.lambdaevents.EventHandler;
import net.raphimc.viabedrock.protocol.BedrockProtocol;
import net.raphimc.viabedrock.protocol.ClientboundBedrockPackets;
import net.raphimc.viaproxy.ViaProxy;
import net.raphimc.viaproxy.plugins.ViaProxyPlugin;
import net.raphimc.viaproxy.plugins.events.ViaProxyLoadedEvent;

public class Plugin extends ViaProxyPlugin {

    @Override
    public void onEnable() {
        ViaProxy.EVENT_MANAGER.register(this);
    }

    @EventHandler
    public void pronto(final ViaProxyLoadedEvent e) {
        // O ViaProxy abre a porta antes de o ViaBedrock terminar de registrar os pacotes.
        final Thread t = new Thread(() -> {
            try {
                final BedrockProtocol p = Via.getManager().getProtocolManager().getProtocol(BedrockProtocol.class);
                while (!p.hasRegisteredClientbound(ClientboundBedrockPackets.ITEM_STACK_RESPONSE) || !p.hasRegisteredServerbound(ServerboundPackets26_3.CONTAINER_CLICK)) {
                    Thread.sleep(10);
                }
                Thread.sleep(50);
                ligar(p);
            } catch (final Throwable x) {
                x.printStackTrace();
            }
        }, "CacambaBedrock");
        t.setDaemon(true);
        t.start();
    }

    private static void ligar(final BedrockProtocol p) {
        p.replaceServerbound(ServerboundPackets26_3.CONTAINER_CLICK, w -> {
            w.cancel();
            final int janela = w.read(Types.VAR_INT);
            w.read(Types.VAR_INT);
            final short vaga = w.read(Types.SHORT);
            final byte botao = w.read(Types.BYTE);
            Fila.de(w.user()).clicou(janela, vaga, botao, w.read(Types.VAR_INT));
        });
        p.registerClientbound(ClientboundBedrockPackets.ITEM_STACK_RESPONSE, null, w -> {
            w.cancel();
            Fila.de(w.user()).respondeu(w);
        }, true);
        p.replaceClientbound(ClientboundBedrockPackets.CONTAINER_OPEN, w -> Fila.de(w.user()).abriu(w));
        p.registerClientbound(ClientboundBedrockPackets.CONTAINER_SET_DATA, null, w -> {
            w.cancel();
            final int janela = w.read(Types.BYTE), qual = w.read(BedrockTypes.VAR_INT);
            Fila.de(w.user()).mediu(janela, qual, w.read(BedrockTypes.VAR_INT));
        }, true);
        p.replaceServerbound(ServerboundPackets26_3.SET_CREATIVE_MODE_SLOT, w -> {
            w.cancel();
            final short vaga = w.read(Types.SHORT);
            Fila.de(w.user()).criou(vaga, w.read(VersionedTypes.V26_4.lengthPrefixedItem));
        });
        lista(p, ClientboundBedrockPackets.CRAFTING_DATA, "receitas", Receitas::ler);
        lista(p, ClientboundBedrockPackets.CREATIVE_CONTENT, "criativo", Receitas::lerCriativo);
        System.out.println("[CacambaBedrock] inventario ligado");
    }

    private interface Leitor {
        void ler(Receitas r, ByteBuf b, Type<BedrockItem> tipo);
    }

    /** Estas listas so servem para nos: se uma vier diferente, o resto do jogo segue sem ela. */
    private static void lista(final BedrockProtocol p, final ClientboundBedrockPackets qual, final String nome, final Leitor l) {
        p.registerClientbound(qual, null, w -> {
            w.cancel();
            final ByteBuf b = Unpooled.wrappedBuffer(w.read(Types.REMAINING_BYTES));
            final Receitas r = Fila.receitas(w.user());
            try {
                l.ler(r, b, w.user().get(ItemRewriter.class).itemType());
                System.out.println("[CacambaBedrock] " + nome + ": " + r.receitas.size() + " receitas, " + r.criativo.size() + " itens");
            } catch (final RuntimeException x) {
                System.out.println("[CacambaBedrock] nao entendi a lista de " + nome + ": " + x);
            }
        }, true);
    }
}
