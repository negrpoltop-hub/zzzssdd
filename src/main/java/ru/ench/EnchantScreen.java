package ru.ench;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.*;
import net.minecraft.client.resources.I18n;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.server.integrated.IntegratedServer;
import org.lwjgl.input.Keyboard;

import java.io.IOException;
import java.util.*;

public class EnchantScreen extends GuiScreen {

    static final int MAX = 1000;
    static final String MARK = "\u00a77\u00a7r";
    static final int[] DELTAS = {-100, -10, -1, 1, 10, 100};
    static final Map<Integer, String> NAMES = new HashMap<Integer, String>();

    static {
        NAMES.put(0, "Защита");
        NAMES.put(1, "Огнеупорность");
        NAMES.put(2, "Невесомость");
        NAMES.put(3, "Взрывоустойчивость");
        NAMES.put(4, "Защита от снарядов");
        NAMES.put(5, "Подводное дыхание");
        NAMES.put(6, "Подводник");
        NAMES.put(7, "Шипы");
        NAMES.put(8, "Подводная ходьба");
        NAMES.put(16, "Острота");
        NAMES.put(17, "Небесная кара");
        NAMES.put(18, "Бич членистоногих");
        NAMES.put(19, "Отдача");
        NAMES.put(20, "Заговор огня");
        NAMES.put(21, "Добыча");
        NAMES.put(32, "Эффективность");
        NAMES.put(33, "Шёлковое касание");
        NAMES.put(34, "Прочность");
        NAMES.put(35, "Удача");
        NAMES.put(48, "Сила");
        NAMES.put(49, "Отбрасывание");
        NAMES.put(50, "Горящая стрела");
        NAMES.put(51, "Бесконечность");
        NAMES.put(61, "Везучий рыбак");
        NAMES.put(62, "Приманка");
    }

    private static final int ROWS = 13, ROW_H = 12, COL_W = 110;

    private final GuiScreen parent;
    private final List<Enchantment> list = new ArrayList<Enchantment>();
    private Enchantment selected;
    private GuiTextField levelField;
    private String status = "";
    private int cx, top;

    public EnchantScreen(GuiScreen parent) {
        this.parent = parent;
    }

    @SuppressWarnings("unchecked")
    static Map<Integer, Integer> ench(ItemStack st) {
        return (Map<Integer, Integer>) EnchantmentHelper.getEnchantments(st);
    }

    static String nameOf(int id) {
        String n = NAMES.get(id);
        if (n != null) return n;
        Enchantment e = Enchantment.getEnchantmentById(id);
        return e != null ? I18n.format(e.getName()) : "Ench#" + id;
    }

    static String colorOf(int id) {
        if (id <= 8) return "\u00a7b";
        if (id >= 16 && id <= 20) return "\u00a7c";
        if (id >= 48 && id <= 51) return "\u00a76";
        return "\u00a7a";
    }

    static String tagLine(int id, int lvl) {
        return MARK + colorOf(id) + nameOf(id) + " \u00a7f" + lvl;
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        list.clear();
        for (int i = 0; i < 256; i++) {
            Enchantment e = Enchantment.getEnchantmentById(i);
            if (e != null) list.add(e);
        }
        cx = width / 2;
        top = Math.max(22, (height - 210) / 2 + 14);
        int y1 = top + ROWS * ROW_H + 8;
        int y2 = y1 + 24;

        String prev = levelField != null ? levelField.getText() : "1000";
        levelField = new GuiTextField(100, fontRendererObj, cx - 175, y1, 60, 20);
        levelField.setMaxStringLength(4);
        levelField.setText(prev);
        levelField.setFocused(true);

        for (int i = 0; i < DELTAS.length; i++) {
            int d = DELTAS[i];
            buttonList.add(new GuiButton(i, cx - 108 + i * 37, y1, 35, 20, (d > 0 ? "+" : "") + d));
        }
        buttonList.add(new GuiButton(10, cx - 175, y2, 70, 20, "Макс"));
        buttonList.add(new GuiButton(11, cx - 100, y2, 100, 20, "Применить"));
        buttonList.add(new GuiButton(12, cx + 5, y2, 80, 20, "Убрать"));
        buttonList.add(new GuiButton(13, cx + 90, y2, 85, 20, "Назад"));
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private int getLevel() {
        int v;
        try {
            v = Integer.parseInt(levelField.getText().trim());
        } catch (NumberFormatException ex) {
            v = 1;
        }
        return Math.max(1, Math.min(MAX, v));
    }

    private void setLevel(int v) {
        levelField.setText(String.valueOf(Math.max(1, Math.min(MAX, v))));
    }

    private int rowX(int i) {
        return i / ROWS == 0 ? cx - 175 : cx - 60;
    }

    private int rowY(int i) {
        return top + (i % ROWS) * ROW_H;
    }

    @Override
    protected void actionPerformed(GuiButton b) throws IOException {
        if (b.id >= 0 && b.id < DELTAS.length) {
            setLevel(getLevel() + DELTAS[b.id]);
        } else if (b.id == 10) {
            setLevel(MAX);
        } else if (b.id == 11) {
            doApply(false);
        } else if (b.id == 12) {
            doApply(true);
        } else if (b.id == 13) {
            mc.displayGuiScreen(parent);
        }
    }

    private void doApply(final boolean remove) {
        if (selected == null) {
            status = "\u00a7cСначала выберите зачарование слева";
            return;
        }
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || p.getHeldItem() == null) {
            status = "\u00a7cВозьмите предмет в руку (хотбар)";
            return;
        }
        final IntegratedServer srv = mc.getIntegratedServer();
        if (srv == null) {
            status = "\u00a7cРаботает только в одиночной игре";
            return;
        }
        final int slot = p.inventory.currentItem;
        final UUID id = p.getUniqueID();
        final int enchId = selected.effectId;
        final int lvl = getLevel();
        srv.addScheduledTask(new Runnable() {
            @Override
            public void run() {
                EntityPlayerMP sp = srv.getConfigurationManager().getPlayerByUUID(id);
                if (sp == null) return;
                ItemStack st = sp.inventory.getStackInSlot(slot);
                if (st == null) return;
                change(st, enchId, lvl, remove);
                sp.inventory.markDirty();
                sp.inventoryContainer.detectAndSendChanges();
            }
        });
        status = remove ? "\u00a7aУбрано: " + nameOf(enchId) : "\u00a7aНаложено: " + nameOf(enchId) + " " + lvl;
    }

    /** Меняет зачарование и пересобирает плашки (по строке лора на каждое зачарование). */
    static void change(ItemStack st, int id, int lvl, boolean remove) {
        Map<Integer, Integer> m = ench(st);
        if (remove) m.remove(id);
        else m.put(id, lvl);
        EnchantmentHelper.setEnchantments(m, st);

        NBTTagCompound tag = st.getTagCompound();
        if (tag == null) {
            tag = new NBTTagCompound();
            st.setTagCompound(tag);
        }
        NBTTagCompound display = tag.getCompoundTag("display");
        tag.setTag("display", display);

        NBTTagList old = display.getTagList("Lore", 8);
        NBTTagList nl = new NBTTagList();
        for (Map.Entry<Integer, Integer> en : m.entrySet()) {
            nl.appendTag(new NBTTagString(tagLine(en.getKey(), en.getValue())));
        }
        for (int i = 0; i < old.tagCount(); i++) {
            String s = old.getStringTagAt(i);
            if (!s.startsWith(MARK)) nl.appendTag(new NBTTagString(s));
        }
        if (nl.tagCount() > 0) display.setTag("Lore", nl);
        else display.removeTag("Lore");

        int hf = tag.getInteger("HideFlags");
        hf = m.isEmpty() ? (hf & ~1) : (hf | 1);
        if (hf == 0) tag.removeTag("HideFlags");
        else tag.setInteger("HideFlags", hf);

        if (display.hasNoTags()) tag.removeTag("display");
        if (tag.hasNoTags()) st.setTagCompound(null);
    }

    @Override
    public void updateScreen() {
        levelField.updateCursorCounter();
    }

    @Override
    protected void keyTyped(char c, int key) throws IOException {
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
            return;
        }
        if (key == Keyboard.KEY_RETURN) {
            doApply(false);
            return;
        }
        if (Character.isDigit(c) || key == Keyboard.KEY_BACK || key == Keyboard.KEY_DELETE
                || key == Keyboard.KEY_LEFT || key == Keyboard.KEY_RIGHT
                || key == Keyboard.KEY_HOME || key == Keyboard.KEY_END) {
            levelField.textboxKeyTyped(c, key);
        }
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        super.mouseClicked(mx, my, btn);
        levelField.mouseClicked(mx, my, btn);
        levelField.setFocused(true);
        if (btn == 0) {
            for (int i = 0; i < list.size(); i++) {
                int x = rowX(i), y = rowY(i);
                if (mx >= x && mx < x + COL_W && my >= y && my < y + ROW_H - 1) {
                    selected = list.get(i);
                    ItemStack held = mc.thePlayer != null ? mc.thePlayer.getHeldItem() : null;
                    if (held != null) {
                        Integer cur = ench(held).get(selected.effectId);
                        if (cur != null) setLevel(cur);
                    }
                }
            }
        }
    }

    @Override
    public void drawScreen(int mx, int my, float pt) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Зачарования до " + MAX + " уровня", cx, top - 14, 0xFFFFFF);

        for (int i = 0; i < list.size(); i++) {
            Enchantment e = list.get(i);
            int x = rowX(i), y = rowY(i);
            boolean hover = mx >= x && mx < x + COL_W && my >= y && my < y + ROW_H - 1;
            if (e == selected) drawRect(x, y, x + COL_W, y + ROW_H - 1, 0xAA3A7A3A);
            else if (hover) drawRect(x, y, x + COL_W, y + ROW_H - 1, 0x66FFFFFF);
            else drawRect(x, y, x + COL_W, y + ROW_H - 1, 0x44000000);
            fontRendererObj.drawString(nameOf(e.effectId), x + 3, y + 2, 0xFFFFFF);
        }

        int x3 = cx + 58;
        fontRendererObj.drawString("На предмете в руке:", x3, top, 0xFFFF55);
        ItemStack held = mc.thePlayer != null ? mc.thePlayer.getHeldItem() : null;
        if (held == null) {
            fontRendererObj.drawString("\u00a77(пусто)", x3, top + 12, 0xFFFFFF);
        } else {
            int line = 0;
            for (Map.Entry<Integer, Integer> en : ench(held).entrySet()) {
                if (line >= 14) break;
                fontRendererObj.drawString(colorOf(en.getKey()) + nameOf(en.getKey()) + " \u00a7f" + en.getValue(),
                        x3, top + 12 + line * 10, 0xFFFFFF);
                line++;
            }
            if (line == 0) fontRendererObj.drawString("\u00a77(без зачарований)", x3, top + 12, 0xFFFFFF);
        }

        levelField.drawTextBox();
        super.drawScreen(mx, my, pt);
        drawCenteredString(fontRendererObj, status, cx, top + ROWS * ROW_H + 58, 0xFFFFFF);
    }
}
