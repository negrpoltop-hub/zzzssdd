package ru.ench;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod(modid = "enchantunlimited", name = "Enchant Unlimited", version = "1.0",
        acceptedMinecraftVersions = "[1.8]", clientSideOnly = true)
public class EnchantUnlimitedMod {

    private static final int BTN_ID = 9100;

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onInit(GuiScreenEvent.InitGuiEvent.Post e) {
        if (e.gui instanceof InventoryEffectRenderer) {
            e.buttonList.add(new GuiButton(BTN_ID, 4, 4, 100, 20, "Зачарования"));
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Post e) {
        if (e.button.id == BTN_ID && e.gui instanceof InventoryEffectRenderer) {
            Minecraft.getMinecraft().displayGuiScreen(new EnchantScreen(e.gui));
        }
    }
}
