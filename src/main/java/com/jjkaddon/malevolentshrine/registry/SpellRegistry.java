package com.jjkaddon.malevolentshrine.registry;

import com.jjkaddon.malevolentshrine.MalevolentShrineAddon;
import com.jjkaddon.malevolentshrine.spells.InfiniteVoidSpell;
import com.jjkaddon.malevolentshrine.spells.MalevolentShrineSpell;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class SpellRegistry {

    public static final DeferredRegister<AbstractSpell> SPELLS =
            DeferredRegister.create(
                    io.redspace.ironsspellbooks.api.registry.SpellRegistry.SPELL_REGISTRY_KEY,
                    MalevolentShrineAddon.MOD_ID
            );

    public static final Supplier<MalevolentShrineSpell> MALEVOLENT_SHRINE_SPELL =
            SPELLS.register("malevolent_shrine", MalevolentShrineSpell::new);

    public static final Supplier<InfiniteVoidSpell> INFINITE_VOID_SPELL =
            SPELLS.register("infinite_void", InfiniteVoidSpell::new);
}
