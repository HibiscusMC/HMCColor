package com.hibiscusmc.hmccolor.menu;

import com.hibiscusmc.hmccolor.color.BaseColor;
import com.hibiscusmc.hmccolor.color.ColorOption;
import com.hibiscusmc.hmccolor.color.Dyer;
import com.hibiscusmc.hmccolor.color.Palette;
import com.hibiscusmc.hmccolor.config.ConfigItem;
import com.hibiscusmc.hmccolor.config.Messages;
import com.hibiscusmc.hmccolor.config.Settings;
import com.hibiscusmc.hmccolor.item.ItemResolver;
import com.hibiscusmc.hmccolor.util.TextUtil;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.DyedItemColor;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import team.hypox.config.core.ConfigHolder;
import xyz.xenondevs.invui.Click;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.inventory.VirtualInventory;
import xyz.xenondevs.invui.inventory.event.PlayerUpdateReason;
import xyz.xenondevs.invui.inventory.event.UpdateReason;
import xyz.xenondevs.invui.item.AbstractItem;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.ItemWrapper;
import xyz.xenondevs.invui.window.Window;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * One open dye menu. All state lives here, so nothing is shared between players and every item is built
 * from a fresh copy of the configured item.
 */
public class ColorMenu {

    private final Player player;

    private final MenuRequest request;

    private final Settings settings;

    private final ConfigHolder<Messages> messages;

    private final Palette palette;

    private final MenuLayout.Layout layout;

    private final Dyer dyer;

    private final ItemResolver resolver;

    private final TextUtil text;

    private final MenuTracker tracker;

    private final VirtualInventory input
            = new VirtualInventory(1);

    private final Gui gui;

    private final Map<Integer, SlotItem> slotItems
            = new HashMap<>();

    private final SlotItem output
            = new SlotItem();

    private Window window;

    private BaseColor selectedBase;

    private ColorOption selected;

    private boolean showEffects;

    private int baseOffset;

    private int subOffset;

    private boolean closed;

    ColorMenu(
            Player player, MenuRequest request, Settings settings, ConfigHolder<Messages> messages, Palette palette,
            MenuLayout.Layout layout, Dyer dyer, ItemResolver resolver, TextUtil text, MenuTracker tracker
    ) {
        this.player = player;
        this.request = request;
        this.settings = settings;
        this.messages = messages;
        this.palette = palette;
        this.layout = layout;
        this.dyer = dyer;
        this.resolver = resolver;
        this.text = text;
        this.tracker = tracker;
        this.gui = Gui.empty(9, layout.rows());
    }

    public void open() {
        placeInput();
        placeButtons();

        if (layout.output() >= 0) {
            gui.setItem(layout.output(), output);
        }

        fillBase();
        fillSub();
        refreshOutput();

        Component title = request.title() != null ? request.title() : TextUtil.parse(settings.title());

        window = Window.builder()
                .setViewer(player)
                .setTitle(title)
                .setUpperGui(gui)
                .addCloseHandler(reason -> release())
                .build();

        tracker.add(this);
        window.open();
    }

    /**
     * Closes the menu and returns the input item to the player.
     */
    public void close() {
        if (window != null && window.isOpen()) {
            window.close();
        }

        release();
    }

    private void release() {
        if (closed) {
            return;
        }

        closed = true;
        tracker.remove(this);

        ItemStack stack = input.getItem(0);
        if (stack == null || stack.isEmpty()) {
            return;
        }

        input.setItem(UpdateReason.SUPPRESSED, 0, null);
        give(stack);
    }

    private void placeInput() {
        int slot = layout.input();
        if (slot < 0) {
            return;
        }

        if (request.preview() != null) {
            slot(slot).set(request.preview().clone(), null);
            return;
        }

        input.addPreUpdateHandler(event -> {
            if (!(event.getUpdateReason() instanceof PlayerUpdateReason)) {
                return;
            }

            ItemStack added = event.getNewItem();
            if (added == null || added.isEmpty() || dyer.isDyeable(added)) {
                return;
            }

            event.setCancelled(true);
            text.send(player, messages.get().notDyeable());
        });

        input.addPostUpdateHandler(event -> {
            selected = null;
            refreshOutput();
        });

        gui.fillRectangle(slot % 9, slot / 9, 1, input);
    }

    private void placeButtons() {
        Settings.Items items = settings.items();

        if (layout.effectsToggle() >= 0 && !palette.effects().isEmpty()) {
            button(layout.effectsToggle(), items.effectsToggle(), this::toggleEffects);
        }

        button(layout.close(), items.close(), this::close);

        if (layout.baseType() == Settings.GridType.SCROLLING) {
            button(layout.baseBackward(), items.baseBackward(), () -> scrollBase(-1));
            button(layout.baseForward(), items.baseForward(), () -> scrollBase(1));
        }

        if (layout.subType() == Settings.GridType.SCROLLING) {
            button(layout.subBackward(), items.subBackward(), () -> scrollSub(-1));
            button(layout.subForward(), items.subForward(), () -> scrollSub(1));
        }
    }

    private void button(int slot, ConfigItem item, Runnable action) {
        if (slot < 0) {
            return;
        }

        slot(slot).set(item.stack(resolver), plain(action));
    }

    private void fillBase() {
        List<BaseColor> colors = palette.colors();
        ConfigItem template = settings.items().baseColor();

        if (layout.baseType() == Settings.GridType.NORMAL) {
            int index = 0;

            for (int[] row : layout.baseNormal()) {
                for (int slot : row) {
                    if (index >= colors.size()) {
                        slot(slot).set(null, null);
                        continue;
                    }

                    BaseColor color = colors.get(index++);

                    slot(slot).set(swatch(template, color.option()), plain(() -> selectBase(color)));
                }
            }

            return;
        }

        int[] row = layout.baseRow();

        for (int position = 0; position < row.length; position++) {
            if (position >= colors.size()) {
                slot(row[position]).set(null, null);
                continue;
            }

            int clicked = position;
            BaseColor color = colors.get(Math.floorMod(baseOffset + position, colors.size()));

            slot(row[position]).set(swatch(template, color.option()), plain(() -> clickBase(clicked)));
        }
    }

    private void clickBase(int position) {
        List<BaseColor> colors = palette.colors();
        BaseColor color = colors.get(Math.floorMod(baseOffset + position, colors.size()));

        baseOffset += position - centre(layout.baseRow().length);

        fillBase();
        selectBase(color);
    }

    private void scrollBase(int direction) {
        List<BaseColor> colors = palette.colors();
        int length = layout.baseRow().length;

        if (colors.isEmpty() || length == 0) {
            return;
        }

        baseOffset += direction;

        fillBase();
        selectBase(colors.get(Math.floorMod(baseOffset + centre(length), colors.size())));
    }

    private void selectBase(BaseColor color) {
        selectedBase = color;
        selected = null;
        showEffects = false;
        subOffset = 0;

        fillSub();
        refreshOutput();
    }

    private void toggleEffects() {
        showEffects = !showEffects;
        subOffset = 0;

        if (selectedBase == null && !palette.colors().isEmpty()) {
            selectedBase = palette.colors().getFirst();
        }

        fillSub();
    }

    private List<ColorOption> subColors() {
        if (showEffects) {
            return palette.effects();
        }

        return selectedBase == null ? List.of() : selectedBase.subColors();
    }

    private void fillSub() {
        List<ColorOption> colors = subColors();
        ConfigItem template = showEffects ? settings.items().effect() : settings.items().subColor();

        if (layout.subType() == Settings.GridType.NORMAL) {
            int index = 0;

            for (int[] row : layout.subNormal()) {
                int amount = Math.min(row.length, colors.size() - index);
                int start = (row.length - amount) / 2;

                for (int position = 0; position < row.length; position++) {
                    int offset = position - start;

                    if (offset < 0 || offset >= amount) {
                        slot(row[position]).set(null, null);
                        continue;
                    }

                    ColorOption option = colors.get(index + offset);

                    slot(row[position]).set(swatch(template, option), click -> clickSub(click, option));
                }

                index += amount;
            }

            return;
        }

        int[] row = layout.subRow();

        for (int position = 0; position < row.length; position++) {
            if (position >= colors.size()) {
                slot(row[position]).set(null, null);
                continue;
            }

            int clicked = position;
            ColorOption option = colors.get(Math.floorMod(subOffset + position, colors.size()));

            slot(row[position]).set(swatch(template, option), click -> clickSubScrolling(click, clicked));
        }
    }

    private void clickSub(ClickType click, ColorOption option) {
        if (click != ClickType.LEFT) {
            return;
        }

        select(option);
    }

    private void clickSubScrolling(ClickType click, int position) {
        if (click != ClickType.LEFT && click != ClickType.RIGHT) {
            return;
        }

        List<ColorOption> colors = subColors();
        ColorOption option = colors.get(Math.floorMod(subOffset + position, colors.size()));

        subOffset += position - centre(layout.subRow().length);

        fillSub();

        if (click == ClickType.LEFT) {
            select(option);
        }
    }

    private void scrollSub(int direction) {
        if (subColors().isEmpty() || layout.subRow().length == 0) {
            return;
        }

        subOffset += direction;

        fillSub();
    }

    private void select(ColorOption option) {
        if (!option.canUse(player)) {
            selected = null;
            text.send(player, messages.get().noPermission());
        } else {
            selected = option;
        }

        refreshOutput();
    }

    @Nullable
    private ItemStack currentInput() {
        if (request.preview() != null) {
            return request.preview();
        }

        ItemStack stack = input.getItem(0);

        return stack == null || stack.isEmpty() ? null : stack;
    }

    @Nullable
    private ItemStack result() {
        ItemStack base = currentInput();

        if (base == null || selected == null || !selected.canUse(player)) {
            return null;
        }

        return dyer.dye(base, selected.color());
    }

    private void refreshOutput() {
        output.set(result(), this::takeOutput);
    }

    private void takeOutput(ClickType click) {
        if (click != ClickType.LEFT && click != ClickType.RIGHT && !click.isShiftClick()) {
            return;
        }

        ItemStack result = result();
        if (result == null) {
            return;
        }

        Consumer<Color> onSelect = request.onSelect();
        if (onSelect != null) {
            Color color = selected.color();

            try {
                onSelect.accept(color);
            } finally {
                close();
            }

            return;
        }

        if (request.preview() != null) {
            return;
        }

        if (click.isShiftClick()) {
            give(result);
        } else if (player.getItemOnCursor().isEmpty()) {
            player.setItemOnCursor(result);
        } else {
            return;
        }

        input.setItem(UpdateReason.SUPPRESSED, 0, null);
        selected = null;

        refreshOutput();
    }

    private void give(ItemStack stack) {
        for (ItemStack left : player.getInventory().addItem(stack).values()) {
            player.getWorld().dropItemNaturally(player.getLocation(), left);
        }
    }

    @NotNull
    private ItemStack swatch(ConfigItem template, ColorOption option) {
        ItemStack stack = template.stack(resolver);

        stack.setData(DataComponentTypes.DYED_COLOR, DyedItemColor.dyedItemColor(option.color()));
        stack.setData(DataComponentTypes.CUSTOM_NAME, TextUtil.parseItem(option.name()));

        if (!option.canUse(player)) {
            List<Component> lore = new ArrayList<>();
            ItemLore existing = stack.getData(DataComponentTypes.LORE);

            if (existing != null) {
                lore.addAll(existing.lines());
            }

            lore.add(TextUtil.parseItem(messages.get().noPermissionLore()));

            stack.setData(DataComponentTypes.LORE, ItemLore.lore(lore));
        }

        return stack;
    }

    private SlotItem slot(int slot) {
        return slotItems.computeIfAbsent(slot, key -> {
            SlotItem item = new SlotItem();

            gui.setItem(key, item);

            return item;
        });
    }

    private static int centre(int length) {
        return length - 1 - (length - 1) / 2;
    }

    private static Consumer<ClickType> plain(Runnable action) {
        return click -> {
            if (click == ClickType.LEFT || click == ClickType.RIGHT) {
                action.run();
            }
        };
    }

    private static final class SlotItem extends AbstractItem {

        private ItemStack stack;

        private Consumer<ClickType> action;

        void set(@Nullable ItemStack stack, @Nullable Consumer<ClickType> action) {
            this.stack = stack;
            this.action = action;

            notifyWindows();
        }

        @Override
        public @NotNull ItemProvider getItemProvider(@NotNull Player viewer) {
            return stack == null ? ItemProvider.EMPTY : new ItemWrapper(stack.clone());
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player clicker, @NotNull Click click) {
            if (action != null) {
                action.accept(clickType);
            }
        }
    }
}
