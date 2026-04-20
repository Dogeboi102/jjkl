package com.jjkaddon.malevolentshrine;

import com.jjkaddon.malevolentshrine.registry.SpellRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(MalevolentShrineAddon.MOD_ID)
public class MalevolentShrineAddon {

    public static final String MOD_ID = "malevolent_shrine";

    public MalevolentShrineAddon(IEventBus modEventBus) {
        SpellRegistry.SPELLS.register(modEventBus);
    }
}
