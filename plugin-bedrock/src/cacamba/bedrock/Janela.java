// Licenca: GPL-3.0-or-later
package cacamba.bedrock;

import com.viaversion.viaversion.api.connection.UserConnection;
import com.viaversion.viaversion.api.minecraft.BlockPosition;
import com.viaversion.viaversion.api.minecraft.item.Item;
import com.viaversion.viaversion.api.minecraft.item.StructuredItem;
import com.viaversion.viaversion.libs.mcstructs.text.TextComponent;
import net.raphimc.viabedrock.api.model.container.Container;
import net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.ContainerEnumName;
import net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.ContainerType;
import net.raphimc.viabedrock.protocol.model.BedrockItem;
import net.raphimc.viabedrock.protocol.storage.InventoryTracker;

import static net.raphimc.viabedrock.protocol.data.enums.bedrock.generated.ContainerEnumName.*;

/** Uma janela aberta no mundo. As vagas estao na ordem do Java; cada uma sabe a do Bedrock. */
final class Janela extends Container {

    /** Vagas antes das do jogador, contando a do resultado na bancada. */
    final int vagas;
    private final ContainerEnumName[] nomes;
    private final int[] numeros;

    private Janela(final UserConnection u, final byte id, final ContainerType tipo, final TextComponent titulo, final BlockPosition onde, final ContainerEnumName[] nomes, final int[] numeros, final int guarda) {
        super(u, id, tipo, titulo, onde, guarda);
        this.vagas = nomes.length;
        this.nomes = nomes;
        this.numeros = numeros;
    }

    static Janela nova(final UserConnection u, final byte id, final ContainerType tipo, final TextComponent titulo, final BlockPosition onde, final String bloco, final boolean duplo) {
        return switch (tipo) {
            case CONTAINER, MINECART_CHEST, CHEST_BOAT -> igual(u, id, tipo, titulo, onde, duplo ? 54 : 27,
                    "barrel".equals(bloco) ? BarrelContainer : "shulker_box".equals(bloco) ? ShulkerBoxContainer : LevelEntityContainer);
            case HOPPER, MINECART_HOPPER -> igual(u, id, tipo, titulo, onde, 5, LevelEntityContainer);
            case DISPENSER, DROPPER -> igual(u, id, tipo, titulo, onde, 9, LevelEntityContainer);
            case FURNACE -> forno(u, id, tipo, titulo, onde, FurnaceIngredientContainer);
            case BLAST_FURNACE -> forno(u, id, tipo, titulo, onde, BlastFurnaceIngredientContainer);
            case SMOKER -> forno(u, id, tipo, titulo, onde, SmokerIngredientContainer);
            case BREWING_STAND -> new Janela(u, id, tipo, titulo, onde,
                    new ContainerEnumName[]{BrewingStandResultContainer, BrewingStandResultContainer, BrewingStandResultContainer, BrewingStandInputContainer, BrewingStandFuelContainer}, new int[]{1, 2, 3, 0, 4}, 5);
            case WORKBENCH -> {
                final ContainerEnumName[] n = new ContainerEnumName[10];
                final int[] v = new int[10];
                n[0] = CreatedOutputContainer;
                v[0] = 50;
                for (int i = 1; i < 10; i++) {
                    n[i] = CraftingInputContainer;
                    v[i] = 31 + i;
                }
                yield new Janela(u, id, tipo, titulo, onde, n, v, 0);
            }
            default -> null;
        };
    }

    private static Janela igual(final UserConnection u, final byte id, final ContainerType tipo, final TextComponent titulo, final BlockPosition onde, final int n, final ContainerEnumName nome) {
        final ContainerEnumName[] nomes = new ContainerEnumName[n];
        final int[] v = new int[n];
        for (int i = 0; i < n; i++) {
            nomes[i] = nome;
            v[i] = i;
        }
        return new Janela(u, id, tipo, titulo, onde, nomes, v, n);
    }

    private static Janela forno(final UserConnection u, final byte id, final ContainerType tipo, final TextComponent titulo, final BlockPosition onde, final ContainerEnumName entra) {
        return new Janela(u, id, tipo, titulo, onde, new ContainerEnumName[]{entra, FurnaceFuelContainer, FurnaceResultContainer}, new int[]{0, 1, 2}, 3);
    }

    boolean bancada() {
        return this.type == ContainerType.WORKBENCH;
    }

    boolean forno() {
        return this.nomes.length == 3;
    }

    /** A vaga `s` do Java; nula na do resultado da bancada. */
    Conta.Vaga vaga(final InventoryTracker t, final int s) {
        if (this.bancada()) {
            return s == 0 ? null : new Conta.Vaga(t.getHudContainer(), this.numeros[s], this.nomes[s], this.numeros[s]);
        }
        return new Conta.Vaga(this, this.numeros[s], this.nomes[s], this.numeros[s]);
    }

    @Override
    public Item[] getJavaItems() {
        final InventoryTracker t = this.user.get(InventoryTracker.class);
        final Item[] v = StructuredItem.emptyArray(this.vagas);
        for (int s = 0; s < v.length; s++) {
            final Conta.Vaga q = this.vaga(t, s);
            if (q != null) {
                v[s] = q.onde().getJavaItem(q.indice());
            }
        }
        return v;
    }

    @Override
    public int javaSlot(final int slot) {
        for (int s = 0; s < this.vagas; s++) {
            if (this.numeros[s] == slot) {
                return s;
            }
        }
        return slot;
    }

    @Override
    public boolean setItems(final BedrockItem[] v) {
        final BedrockItem[] novo = this.getItems();
        System.arraycopy(v, 0, novo, 0, Math.min(v.length, novo.length));
        return super.setItems(novo);
    }

    /** Quem fecha quando o bloco some e o servidor. */
    @Override
    public boolean isValidBlockTag(final String tag) {
        return true;
    }
}
