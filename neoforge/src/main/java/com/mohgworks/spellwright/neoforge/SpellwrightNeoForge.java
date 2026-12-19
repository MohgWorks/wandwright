package com.mohgworks.spellwright.neoforge;

import com.mohgworks.spellwright.Common;
import com.mohgworks.spellwright.Loot;
import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.client.ClientMana;
import com.mohgworks.spellwright.menu.ArcaneTableMenu;
import com.mohgworks.spellwright.menu.ModMenus;
import com.mohgworks.spellwright.net.CooldownPayload;
import com.mohgworks.spellwright.net.CycleSpellPayload;
import com.mohgworks.spellwright.net.ManaPayload;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Spellwright.MOD_ID)
public class SpellwrightNeoForge {
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Spellwright.MOD_ID);

    public SpellwrightNeoForge(IEventBus modBus) {
        // The shared code registers straight into the vanilla registries, which are open while RegisterEvent runs.
        modBus.addListener(EventPriority.HIGHEST, (RegisterEvent event) -> {
            Spellwright.register();
            if (ModMenus.ARCANE_TABLE == null) {
                ModMenus.ARCANE_TABLE = Registry.register(BuiltInRegistries.MENU, Spellwright.id("arcane_table"),
                        new MenuType<>(ArcaneTableMenu::new, FeatureFlags.VANILLA_SET));
            }
        });
        TABS.register(Common.TAB_KEY.location().getPath(), () -> CreativeModeTab.builder()
                .title(Common.TAB_TITLE)
                .icon(Common::tabIcon)
                .displayItems((parameters, output) -> Common.fillTab(output::accept))
                .build());
        TABS.register(modBus);
        modBus.addListener((RegisterPayloadHandlersEvent event) -> {
            PayloadRegistrar registrar = event.registrar("1").optional();
            registrar.playToServer(CycleSpellPayload.TYPE, CycleSpellPayload.CODEC, (payload, context) -> {
                if (context.player() instanceof ServerPlayer player) CycleSpellPayload.handle(player, payload);
            });
            // The handlers only run on the client; ClientMana is not touched on a dedicated server.
            registrar.playToClient(ManaPayload.TYPE, ManaPayload.CODEC, (payload, context) -> ClientMana.receive(payload));
            registrar.playToClient(CooldownPayload.TYPE, CooldownPayload.CODEC, (payload, context) -> ClientMana.receiveCooldown(payload));
        });
        ManaPayload.sender = (player, payload) -> {
            if (player.connection.hasChannel(payload.type())) PacketDistributor.sendToPlayer(player, payload);
        };
        NeoForge.EVENT_BUS.addListener((LootTableLoadEvent event) ->
                Loot.extraPool(ResourceKey.create(Registries.LOOT_TABLE, event.getName()), event.getRegistries())
                        .ifPresent(pool -> event.getTable().addPool(pool)));
    }
}
