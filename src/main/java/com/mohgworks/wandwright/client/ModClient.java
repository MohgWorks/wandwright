package com.mohgworks.wandwright.client;

import com.mohgworks.wandwright.Wandwright;
import com.mohgworks.wandwright.entity.ModEntities;
import com.mohgworks.wandwright.item.ModItems;
import com.mohgworks.wandwright.item.RobeItem;
import com.mohgworks.wandwright.item.SpellPageItem;
import com.mohgworks.wandwright.menu.ModMenus;
import com.mohgworks.wandwright.spell.Spell;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.Nullable;

/** Client registrations: renderers, menu screen, keys, mana HUD, robe tint and spell page icons. */
public final class ModClient {
    /** Item model predicate on spell pages: 0 for blank, (school + 1) / 10 for written pages. */
    public static final ResourceLocation SCHOOL_PROPERTY = Wandwright.id("school");

    private ModClient() {}

    public static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> {
            event.registerEntityRenderer(ModEntities.SPELL_BOLT, context -> new ThrownItemRenderer<>(context, 1.0F, true));
            event.registerEntityRenderer(ModEntities.SPELL_ZONE, NoopRenderer::new);
        });
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            for (KeyMapping key : Keys.all()) event.register(key);
        });
        modBus.addListener((RegisterGuiOverlaysEvent event) ->
                event.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "mana", (gui, graphics, partialTick, width, height) -> ManaHud.render(graphics)));
        modBus.addListener((RegisterColorHandlersEvent.Item event) -> event.register(ModClient::robeColor,
                ModItems.MAGE_HOOD, ModItems.MAGE_ROBE, ModItems.MAGE_LEGGINGS, ModItems.MAGE_BOOTS));
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(() -> {
            MenuScreens.register(ModMenus.ARCANE_TABLE, ArcaneTableScreen::new);
            ItemProperties.register(ModItems.SPELL_PAGE, SCHOOL_PROPERTY, ModClient::pageSchool);
        }));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) Keys.onClientTick(Minecraft.getInstance());
        });
    }

    public static float pageSchool(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        Spell spell = SpellPageItem.spell(stack);
        return spell == null ? 0.0F : (spell.school().ordinal() + 1) / 10.0F;
    }

    /** Robe tint: layer 0 is the dyed cloth, layer 1 the gold trim. */
    public static int robeColor(ItemStack stack, int tintIndex) {
        return tintIndex == 0 && stack.getItem() instanceof RobeItem robe ? robe.getColor(stack) : -1;
    }
}
