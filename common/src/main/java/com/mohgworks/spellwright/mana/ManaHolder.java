package com.mohgworks.spellwright.mana;

/** Added to Player by PlayerMixin. */
public interface ManaHolder {
    float spellwright$getMana();

    void spellwright$setMana(float mana);

    /** Ticks until regen starts again. */
    void spellwright$setRegenDelay(int ticks);

    int spellwright$getRecallTicks();

    void spellwright$startRecall(int ticks);

    SpellCooldowns spellwright$cooldowns();
}
