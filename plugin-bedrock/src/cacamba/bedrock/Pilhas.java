// Licenca: GPL-3.0-or-later
package cacamba.bedrock;

import java.util.Set;

/** Quantos de cada item cabem numa pilha, pelos nomes do Bedrock. Se errar, o servidor recusa e tudo volta ao lugar. */
final class Pilhas {

    private static final Set<String> UM = Set.of("bow", "crossbow", "trident", "mace", "shield", "elytra", "shears", "flint_and_steel", "fishing_rod", "carrot_on_a_stick",
            "warped_fungus_on_a_stick", "brush", "spyglass", "saddle", "totem_of_undying", "enchanted_book", "writable_book", "potion", "splash_potion", "lingering_potion",
            "mushroom_stew", "rabbit_stew", "beetroot_soup", "suspicious_stew", "cake", "bed", "goat_horn", "bundle", "minecart", "wolf_armor", "shulker_box", "undyed_shulker_box");
    private static final Set<String> UM_FIM = Set.of("_sword", "_pickaxe", "_axe", "_shovel", "_hoe", "_spear", "_helmet", "_chestplate", "_leggings", "_boots", "_bucket",
            "_boat", "_raft", "_minecart", "_shulker_box", "_bundle", "_horse_armor", "_nautilus_armor", "_harness", "_bed");
    private static final Set<String> DEZESSEIS = Set.of("snowball", "egg", "blue_egg", "brown_egg", "ender_pearl", "bucket", "honey_bottle", "armor_stand", "banner", "written_book");

    static int maximo(final String n) {
        if (DEZESSEIS.contains(n) || n.endsWith("_sign") || n.endsWith("_banner")) {
            return 16;
        }
        return UM.contains(n) || n.startsWith("music_disc_") || UM_FIM.stream().anyMatch(n::endsWith) ? 1 : 64;
    }

    /** 0 a 3 da cabeca aos pes, 4 a outra mao, -1 nada. */
    static int veste(final String n) {
        return n.endsWith("_helmet") ? 0 : n.endsWith("_chestplate") || n.equals("elytra") ? 1 : n.endsWith("_leggings") ? 2 : n.endsWith("_boots") ? 3 : n.equals("shield") ? 4 : -1;
    }

    private static final Set<String> MADEIRAS = Set.of("oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "bamboo", "crimson", "warped");
    private static final Set<String> QUEIMA = Set.of("coal", "charcoal", "coal_block", "lava_bucket", "blaze_rod", "dried_kelp_block", "stick", "bamboo");

    static boolean combustivel(final String n) {
        return QUEIMA.contains(n) || n.endsWith("_planks") || n.endsWith("_slab") && MADEIRAS.contains(n.substring(0, n.length() - 5));
    }

    /** Os grupos que as receitas do Bedrock usam. O servidor manda so o nome do grupo, nao quem esta nele. */
    static boolean noGrupo(final String grupo, final String item) {
        final String g = grupo.substring(grupo.indexOf(':') + 1), n = item.substring(item.indexOf(':') + 1);
        final boolean tronco = n.endsWith("_log") || n.endsWith("_wood") || n.endsWith("_stem") || n.endsWith("_hyphae");
        return switch (g) {
            case "planks" -> n.endsWith("_planks");
            case "logs" -> tronco;
            case "logs_that_burn" -> tronco && !n.contains("crimson") && !n.contains("warped");
            case "wooden_slabs" -> n.endsWith("_slab") && MADEIRAS.contains(n.substring(0, n.length() - 5));
            case "coals" -> n.equals("coal") || n.equals("charcoal");
            case "stone_tool_materials", "stone_crafting_materials" -> n.equals("cobblestone") || n.equals("blackstone") || n.equals("cobbled_deepslate");
            case "soul_fire_base_blocks" -> n.equals("soul_sand") || n.equals("soul_soil");
            case "wool" -> n.endsWith("_wool");
            case "egg" -> n.equals("egg") || n.equals("brown_egg") || n.equals("blue_egg");
            case "mushrooms_for_stew" -> n.equals("red_mushroom") || n.equals("brown_mushroom");
            case "metal_nuggets" -> n.equals("iron_nugget") || n.equals("gold_nugget") || n.equals("copper_nugget");
            case "is_pickaxe" -> n.endsWith("_pickaxe");
            default -> false;
        };
    }

    /** O que sobra na vaga quando o ingrediente e gasto. */
    static String resto(final String n) {
        return n.equals("honey_bottle") ? "glass_bottle" : n.endsWith("_bucket") ? "bucket" : null;
    }
}
