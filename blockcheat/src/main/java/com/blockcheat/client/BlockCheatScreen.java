package com.blockcheat.client;

import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class BlockCheatScreen extends Screen {

    private TextFieldWidget searchField;
    private List<Block> filteredBlocks = new ArrayList<>();
    private final List<Block> allBlocks = new ArrayList<>();
    private int scrollOffset = 0;

    private static final int COLS = 9;
    private static final int ROWS = 5;
    private static final int SLOT = 18;

    // Tooltip tracking
    private ItemStack hoveredStack = ItemStack.EMPTY;
    private int tooltipX, tooltipY;

    public BlockCheatScreen() {
        super(Text.literal("Block Cheat Menu"));
    }

    @Override
    protected void init() {
        allBlocks.clear();
        for (Block block : Registries.BLOCK) {
            Item item = block.asItem();
            if (item instanceof BlockItem) {
                allBlocks.add(block);
            }
        }
        filteredBlocks = new ArrayList<>(allBlocks);

        int panelW = COLS * SLOT + 20;
        int panelX = (this.width - panelW) / 2;
        int panelY = (this.height - (ROWS * SLOT + 55)) / 2;

        searchField = new TextFieldWidget(
                this.textRenderer,
                panelX + 6, panelY + 22,
                panelW - 12, 14,
                Text.literal("Search")
        );
        searchField.setMaxLength(64);
        searchField.setPlaceholder(Text.literal("Search blocks..."));
        searchField.setChangedListener(q -> {
            scrollOffset = 0;
            if (q.isBlank()) {
                filteredBlocks = new ArrayList<>(allBlocks);
            } else {
                String lo = q.toLowerCase();
                filteredBlocks = allBlocks.stream()
                        .filter(b -> Registries.BLOCK.getId(b).getPath().contains(lo))
                        .collect(Collectors.toList());
            }
        });
        this.addDrawableChild(searchField);
        this.setInitialFocus(searchField);
    }

    private int panelX() { return (this.width - COLS * SLOT - 20) / 2; }
    private int panelY() { return (this.height - (ROWS * SLOT + 55)) / 2; }
    private int gridX() { return panelX() + 10; }
    private int gridY() { return panelY() + 40; }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        this.renderBackground(ctx, mx, my, delta);

        int pw = COLS * SLOT + 20;
        int ph = ROWS * SLOT + 55;
        int px = panelX();
        int py = panelY();
        int gx = gridX();
        int gy = gridY();

        // Panel background
        ctx.fill(px, py, px + pw, py + ph, 0xD0101010);
        // Border
        ctx.fill(px,       py,       px + pw, py + 1,  0xFFFFAA00);
        ctx.fill(px,       py+ph-1,  px + pw, py + ph, 0xFFFFAA00);
        ctx.fill(px,       py,       px + 1,  py + ph, 0xFFFFAA00);
        ctx.fill(px+pw-1,  py,       px + pw, py + ph, 0xFFFFAA00);

        // Title
        ctx.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("§6⚡ Block Cheat Menu"), this.width / 2, py + 7, 0xFFFFFF);

        // Grid slots
        hoveredStack = ItemStack.EMPTY;
        int start = scrollOffset * COLS;
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int idx = start + row * COLS + col;
                int sx = gx + col * SLOT;
                int sy = gy + row * SLOT;

                // Slot bg
                ctx.fill(sx, sy, sx + SLOT - 1, sy + SLOT - 1, 0x88222222);

                if (idx < filteredBlocks.size()) {
                    Block block = filteredBlocks.get(idx);
                    ItemStack stack = new ItemStack(block.asItem());
                    boolean hovered = mx >= sx && mx < sx + SLOT - 1 && my >= sy && my < sy + SLOT - 1;
                    if (hovered) {
                        ctx.fill(sx, sy, sx + SLOT - 1, sy + SLOT - 1, 0x99FFAA00);
                        hoveredStack = stack;
                        tooltipX = mx;
                        tooltipY = my;
                    }
                    ctx.drawItem(stack, sx + 1, sy + 1);
                }
            }
        }

        // Scroll indicator
        int totalRows = (int) Math.ceil(filteredBlocks.size() / (double) COLS);
        if (totalRows > ROWS) {
            String scrollTxt = "▲▼ Scroll | Row " + (scrollOffset + 1) + "/" + totalRows;
            ctx.drawCenteredTextWithShadow(this.textRenderer,
                    Text.literal("§7" + scrollTxt), this.width / 2, py + ph - 12, 0xAAAAAA);
        }

        // Count
        ctx.drawTextWithShadow(this.textRenderer,
                Text.literal("§7" + filteredBlocks.size() + " blocks"),
                px + 4, py + ph - 12, 0xAAAAAA);

        super.render(ctx, mx, my, delta);

        // Tooltip on top
        if (!hoveredStack.isEmpty()) {
            ctx.drawItemTooltip(this.textRenderer, hoveredStack, tooltipX, tooltipY);
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int gx = gridX();
        int gy = gridY();
        int start = scrollOffset * COLS;

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                int idx = start + row * COLS + col;
                if (idx >= filteredBlocks.size()) break;

                int sx = gx + col * SLOT;
                int sy = gy + row * SLOT;

                if (mx >= sx && mx < sx + SLOT - 1 && my >= sy && my < sy + SLOT - 1) {
                    giveBlock(filteredBlocks.get(idx), button);
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    private void giveBlock(Block block, int button) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.getNetworkHandler() == null) return;

        Identifier id = Registries.BLOCK.getId(block);
        // Left click = 1 block, right click = full stack (64)
        int amount = (button == 1) ? 64 : 1;
        String cmd = "give " + client.player.getName().getString() + " " + id + " " + amount;

        client.getNetworkHandler().sendChatCommand(cmd);

        client.player.sendMessage(
                Text.literal("§a[BlockCheat] §fGave §e" + amount + "x §b" + id.getPath()),
                true // action bar
        );
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmount, double vAmount) {
        int totalRows = (int) Math.ceil(filteredBlocks.size() / (double) COLS);
        int maxScroll = Math.max(0, totalRows - ROWS);
        if (vAmount < 0) {
            scrollOffset = Math.min(scrollOffset + 1, maxScroll);
        } else if (vAmount > 0) {
            scrollOffset = Math.max(scrollOffset - 1, 0);
        }
        return true;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
