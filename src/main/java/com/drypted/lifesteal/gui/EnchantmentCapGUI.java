package com.drypted.lifesteal.gui;

import com.drypted.lifesteal.compat.Compat;
import com.drypted.lifesteal.config.LifestealConfigManager;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.*;

import static net.minecraft.world.item.Items.ENCHANTED_BOOK;

//? if >=1.21 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.ItemEnchantments;
//?}

public class EnchantmentCapGUI {

    private static final Map<ServerPlayer, PageState> PAGE_STATES = new java.util.concurrent.ConcurrentHashMap<>();

    private static final int[] LEFT_SLOTS = {0,1,2,3, 9,10,11,12, 18,19,20,21,27,28,29,30, 36,37,38,39};
    private static final int[] RIGHT_SLOTS = {5,6,7,8, 14,15,16,17, 23,24,25,26, 32,33,34,35, 41,42,43,44};
    private static final int[] DIVIDER_SLOTS = {4, 13, 22, 31, 40, 49};

    private static class PageState {
        int leftPage = 0;
        int rightCategory = 0;
        int rightPage = 0;
    }

    //? if >=1.21 {
    private static final List<Category> CATEGORIES = Arrays.asList(
        new Category("armor", "§cARMOR", holder -> holder.is(EnchantmentTags.ARMOR_EXCLUSIVE) || holder.is(EnchantmentTags.BOOTS_EXCLUSIVE)),
        new Category("weapon", "§6WEAPON", holder -> holder.is(EnchantmentTags.DAMAGE_EXCLUSIVE)),
        new Category("bow", "§bBOW", holder -> holder.is(EnchantmentTags.BOW_EXCLUSIVE)),
        new Category("crossbow", "§3CROSSBOW", holder -> holder.is(EnchantmentTags.CROSSBOW_EXCLUSIVE)),
        new Category("tool", "§aTOOL", holder -> holder.is(EnchantmentTags.MINING_EXCLUSIVE)),
        new Category("trident", "§dTRIDENT", holder -> holder.is(EnchantmentTags.RIPTIDE_EXCLUSIVE)),
        new Category("curse", "§5CURSE", holder -> holder.is(EnchantmentTags.CURSE)),
        new Category("other", "§7OTHER", holder -> !(holder.is(EnchantmentTags.ARMOR_EXCLUSIVE) || holder.is(EnchantmentTags.BOOTS_EXCLUSIVE) ||
                                            holder.is(EnchantmentTags.DAMAGE_EXCLUSIVE) || holder.is(EnchantmentTags.BOW_EXCLUSIVE) ||
                                            holder.is(EnchantmentTags.CROSSBOW_EXCLUSIVE) || holder.is(EnchantmentTags.MINING_EXCLUSIVE) ||
                                            holder.is(EnchantmentTags.RIPTIDE_EXCLUSIVE) || holder.is(EnchantmentTags.CURSE)))
    );
    //?} else {
    /*private static final List<Category> CATEGORIES = Arrays.asList(
        new Category("armor", "§cARMOR", holder -> false),
        new Category("weapon", "§6WEAPON", holder -> false),
        new Category("bow", "§bBOW", holder -> false),
        new Category("crossbow", "§3CROSSBOW", holder -> false),
        new Category("tool", "§aTOOL", holder -> false),
        new Category("trident", "§dTRIDENT", holder -> false),
        new Category("curse", "§5CURSE", holder -> false),
        new Category("other", "§7OTHER", holder -> true)
    );
    *///?}

    private record Category(String key, String displayName, java.util.function.Predicate<Holder<Enchantment>> predicate) {}

    public static class CapListContainer extends SimpleContainer {
        public CapListContainer() { super(54); }
    }

    public static class AdjusterContainer extends SimpleContainer {
        private final String enchantmentId;
        private int currentCap;
        private int maxPossible;
        public AdjusterContainer(String enchantmentId, int currentCap, int maxPossible) {
            super(27);
            this.enchantmentId = enchantmentId;
            this.currentCap = currentCap;
            this.maxPossible = maxPossible;
        }
        public String getEnchantmentId() { return enchantmentId; }
        public int getCurrentCap() { return currentCap; }
        public int getMaxPossible() { return maxPossible; }
        public void setCurrentCap(int cap) { this.currentCap = cap; }
        public void updateDisplay() {
            ItemStack display = createGlass(Items.PAPER, "§eCurrent cap: §a" + currentCap + " / " + maxPossible);
            this.setItem(13, display);
        }
    }

    public static void openMainMenu(ServerPlayer player) {
        CapListContainer container = new CapListContainer();
        updateMainMenu(player, container);
        player.openMenu(new SimpleMenuProvider(
            (id, inv, p) -> new ChestMenu(MenuType.GENERIC_9x6, id, inv, container, 6),
            Component.literal("Enchantment Caps")
        ));
    }

    public static void updateMainMenu(ServerPlayer player, CapListContainer container) {
        PageState state = PAGE_STATES.computeIfAbsent(player, k -> new PageState());

        for (int i = 0; i < 54; i++) container.setItem(i, createGlass(Compat.grayGlass(), " "));
        for (int slot : DIVIDER_SLOTS) container.setItem(slot, createGlass(Compat.blackGlass(), " "));

        List<Map.Entry<String, Integer>> capsList = new ArrayList<>(LifestealConfigManager.getInstance().enchantmentCaps.entrySet());
        int capsPerPage = LEFT_SLOTS.length;
        int leftTotalPages = Math.max(1, (capsList.size() + capsPerPage - 1) / capsPerPage);
        if (state.leftPage >= leftTotalPages) state.leftPage = leftTotalPages - 1;
        if (state.leftPage < 0) state.leftPage = 0;

        int startLeft = state.leftPage * capsPerPage;
        int endLeft = Math.min(startLeft + capsPerPage, capsList.size());

        for (int i = 0; i < capsPerPage; i++) {
            int slot = LEFT_SLOTS[i];
            int listIndex = startLeft + i;

            if (listIndex < endLeft) {
                Map.Entry<String, Integer> entry = capsList.get(listIndex);
                String enchId = entry.getKey();
                int maxLevel = entry.getValue();
                Optional<Holder<Enchantment>> enchHolder = getEnchantmentHolder(player, enchId);

                if (enchHolder.isPresent()) {
                    ItemStack icon = new ItemStack(ENCHANTED_BOOK);
                    //? if >=1.21 {
                    ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                    mutable.set(enchHolder.get(), maxLevel);
                    icon.set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable());
                    //?}
                    Compat.setCustomName(icon, Component.literal("§e" + enchId.split(":")[1] + " §7Cap: §a" + maxLevel));
                    Compat.setCustomString(icon, "enchant_id", enchId);
                    container.setItem(slot, icon);
                } else {
                    container.setItem(slot, createGlass(Items.BARRIER, "§cUnknown: " + enchId));
                }
            } else {
                container.setItem(slot, ItemStack.EMPTY);
            }
        }

        container.setItem(45, createGlass(Items.ARROW, "§e« Prev Caps"));
        container.setItem(46, createGlass(Items.PAPER, "§7Page " + (state.leftPage + 1) + "/" + leftTotalPages));
        container.setItem(47, createGlass(Items.ARROW, "§eNext Caps »"));

        Category currentCat = CATEGORIES.get(state.rightCategory);
        List<Holder<Enchantment>> catEnchants = getEnchantmentsForCategory(player, currentCat);
        int itemsPerPage = RIGHT_SLOTS.length;
        int rightTotalPages = Math.max(1, (catEnchants.size() + itemsPerPage - 1) / itemsPerPage);
        if (state.rightPage >= rightTotalPages) state.rightPage = rightTotalPages - 1;
        if (state.rightPage < 0) state.rightPage = 0;

        int startRight = state.rightPage * itemsPerPage;
        int endRight = Math.min(startRight + itemsPerPage, catEnchants.size());

        for (int i = 0; i < itemsPerPage; i++) {
            int slot = RIGHT_SLOTS[i];
            int listIndex = startRight + i;

            if (listIndex < endRight) {
                Holder<Enchantment> enchHolder = catEnchants.get(listIndex);
                Identifier id = getEnchantmentId(player, enchHolder);
                if (id == null) continue;
                ItemStack book = new ItemStack(ENCHANTED_BOOK);
                Compat.setCustomName(book, Component.literal("§b" + id.getPath()));
                Compat.setCustomString(book, "enchant_id", id.toString());
                container.setItem(slot, book);
            } else {
                container.setItem(slot, ItemStack.EMPTY);
            }
        }

        container.setItem(50, createGlass(Items.ARROW, "§e« Prev Enchants"));
        container.setItem(51, createGlass(Items.PAPER, "§7Page " + (state.rightPage + 1) + "/" + rightTotalPages));
        container.setItem(52, createGlass(Items.ARROW, "§eNext Enchants »"));
        container.setItem(53, createGlass(Items.NAME_TAG, "§eCycle Cat: " + currentCat.displayName()));
    }

    private static List<Holder<Enchantment>> getAllEnchantments(ServerPlayer player) {
        List<Holder<Enchantment>> result = new ArrayList<>();
        //? if >=1.21.2 {
        var lookup = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        lookup.listElements().forEach(h -> result.add(h));
        //?} else {
        /*//? if >=1.20.5 {
        Registry<Enchantment> registry = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        for (Identifier id : registry.keySet()) {
            registry.getHolder(id).ifPresent(h -> result.add(h));
        }
        //?} else {
        /^Registry<Enchantment> registry = BuiltInRegistries.ENCHANTMENT;
        for (Identifier id : registry.keySet()) {
            Enchantment enchantment = registry.get(id);
            if (enchantment != null) result.add(registry.wrapAsHolder(enchantment));
        }
        ^///?}
        *///?}
        return result;
    }

    private static Identifier getEnchantmentId(ServerPlayer player, Holder<Enchantment> holder) {
        //? if >=1.21.2 {
        return holder.unwrapKey().map(key -> {
            //? if >=1.21.11 {
            return key.identifier();
            //?} else {
            /*return key.location();
            *///?}
        }).orElse(null);
        //?} else {
        /*//? if >=1.20.5 {
        Registry<Enchantment> registry = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        //?} else {
        /^Registry<Enchantment> registry = BuiltInRegistries.ENCHANTMENT;
        ^///?}
        return registry.getKey(holder.value());
        *///?}
    }

    private static List<Holder<Enchantment>> getEnchantmentsForCategory(ServerPlayer player, Category cat) {
        List<Holder<Enchantment>> result = new ArrayList<>();
        for (Holder<Enchantment> holder : getAllEnchantments(player)) {
            Identifier id = getEnchantmentId(player, holder);
            if (id == null) continue;
            //? if >=1.21 {
            boolean matches = cat.predicate().test(holder);
            //?} else {
            /*boolean matches = matchesLegacyCategory(cat.key(), id.getPath());
            *///?}
            if (matches) {
                result.add(holder);
            }
        }
        result.sort(Comparator.comparing(h -> {
            Identifier key = getEnchantmentId(player, h);
            return key == null ? "" : key.getPath();
        }));
        return result;
    }

    private static boolean matchesLegacyCategory(String category, String path) {
        if ("curse".equals(category)) return path.contains("curse");
        if ("armor".equals(category)) return path.contains("protection") || path.contains("feather_falling") || path.contains("respiration") || path.contains("aqua_affinity") || path.contains("thorns") || path.contains("depth_strider") || path.contains("frost_walker") || path.contains("soul_speed") || path.contains("swift_sneak");
        if ("weapon".equals(category)) return path.contains("sharpness") || path.contains("smite") || path.contains("bane_of_arthropods") || path.contains("knockback") || path.contains("fire_aspect") || path.contains("looting") || path.contains("sweeping");
        if ("bow".equals(category)) return path.contains("power") || path.contains("punch") || path.equals("flame") || path.equals("infinity");
        if ("crossbow".equals(category)) return path.contains("multishot") || path.contains("quick_charge") || path.equals("piercing");
        if ("trident".equals(category)) return path.contains("impaling") || path.equals("riptide") || path.equals("loyalty") || path.equals("channeling");
        if ("tool".equals(category)) return path.contains("efficiency") || path.contains("silk_touch") || path.equals("unbreaking") || path.equals("fortune");
        return !(path.contains("curse") || path.contains("protection") || path.contains("feather_falling") || path.contains("respiration") || path.contains("aqua_affinity") || path.contains("thorns") || path.contains("depth_strider") || path.contains("frost_walker") || path.contains("soul_speed") || path.contains("swift_sneak") || path.contains("sharpness") || path.contains("smite") || path.contains("bane_of_arthropods") || path.contains("knockback") || path.contains("fire_aspect") || path.contains("looting") || path.contains("sweeping") || path.contains("power") || path.contains("punch") || path.equals("flame") || path.equals("infinity") || path.contains("multishot") || path.contains("quick_charge") || path.equals("piercing") || path.contains("impaling") || path.equals("riptide") || path.equals("loyalty") || path.equals("channeling") || path.contains("efficiency") || path.contains("silk_touch") || path.equals("unbreaking") || path.equals("fortune"));
    }

    private static Optional<Holder<Enchantment>> getHolder(ServerPlayer player, Identifier id) {
        //? if >=1.21.2 {
        var lookup = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        return lookup.get(ResourceKey.create(Registries.ENCHANTMENT, id)).map(h -> (Holder<Enchantment>) h);
        //?} else {
        /*//? if >=1.20.5 {
        Registry<Enchantment> registry = player.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        return registry.getHolder(id).map(h -> (Holder<Enchantment>) h);
        //?} else {
        /^Enchantment enchantment = BuiltInRegistries.ENCHANTMENT.get(id);
        return enchantment == null ? Optional.empty() : Optional.of(BuiltInRegistries.ENCHANTMENT.wrapAsHolder(enchantment));
        ^///?}
        *///?}
    }

    public static void changeLeftPage(ServerPlayer player, int delta, CapListContainer container) {
        PageState state = PAGE_STATES.computeIfAbsent(player, k -> new PageState());
        List<Map.Entry<String, Integer>> capsList = new ArrayList<>(LifestealConfigManager.getInstance().enchantmentCaps.entrySet());
        int totalPages = Math.max(1, (capsList.size() + LEFT_SLOTS.length - 1) / LEFT_SLOTS.length);
        state.leftPage = Math.max(0, Math.min(totalPages - 1, state.leftPage + delta));
        updateMainMenu(player, container);
    }

    public static void changeRightPage(ServerPlayer player, int delta, CapListContainer container) {
        PageState state = PAGE_STATES.computeIfAbsent(player, k -> new PageState());
        Category currentCat = CATEGORIES.get(state.rightCategory);
        List<Holder<Enchantment>> catEnchants = getEnchantmentsForCategory(player, currentCat);
        int totalPages = Math.max(1, (catEnchants.size() + RIGHT_SLOTS.length - 1) / RIGHT_SLOTS.length);
        state.rightPage = Math.max(0, Math.min(totalPages - 1, state.rightPage + delta));
        updateMainMenu(player, container);
    }

    public static void changeCategory(ServerPlayer player, int delta, CapListContainer container) {
        PageState state = PAGE_STATES.computeIfAbsent(player, k -> new PageState());
        int newCat = state.rightCategory + delta;
        if (newCat < 0) newCat = CATEGORIES.size() - 1;
        if (newCat >= CATEGORIES.size()) newCat = 0;
        state.rightCategory = newCat;
        state.rightPage = 0;
        updateMainMenu(player, container);
    }

    public static void openAdjuster(ServerPlayer player, String enchantmentId, int currentCap, int maxPossible) {
        AdjusterContainer container = new AdjusterContainer(enchantmentId, currentCap, maxPossible);
        for (int i = 0; i < 27; i++) container.setItem(i, createGlass(Compat.grayGlass(), " "));

        container.setItem(11, createGlass(Compat.redGlass(), "§c-1"));
        container.setItem(13, createGlass(Items.PAPER, "§eCurrent cap: §a" + currentCap + " / " + maxPossible));
        container.setItem(15, createGlass(Compat.limeGlass(), "§a+1"));
        container.setItem(22, createGlass(Items.BARRIER, "§cRemove Cap"));
        container.setItem(26, createGlass(Items.ARROW, "§eBack"));

        player.openMenu(new SimpleMenuProvider(
            (id, inv, p) -> new ChestMenu(MenuType.GENERIC_9x3, id, inv, container, 3),
            Component.literal("Adjust Cap: " + enchantmentId)
        ));
    }

    public static int getMaxPossibleLevel(ServerPlayer player, String enchantmentId) {
        Optional<Holder<Enchantment>> ench = getEnchantmentHolder(player, enchantmentId);
        return ench.map(e -> e.value().getMaxLevel()).orElse(0);
    }

    private static Optional<Holder<Enchantment>> getEnchantmentHolder(ServerPlayer player, String idStr) {
        Identifier id = Compat.parseId(idStr);
        if (id == null) return Optional.empty();
        return getHolder(player, id);
    }

    private static ItemStack createGlass(Item item, String name) {
        ItemStack stack = new ItemStack(item);
        Compat.setCustomName(stack, Component.literal(name).withStyle(s -> s.withItalic(false)));
        return stack;
    }
}
