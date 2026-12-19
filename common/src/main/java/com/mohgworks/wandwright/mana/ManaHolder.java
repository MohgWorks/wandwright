package com.mohgworks.wandwright.mana;

/** Added to Player by PlayerMixin. */
public interface ManaHolder {
    float wandwright$getMana();

    void wandwright$setMana(float mana);

    /** Ticks until regen starts again. */
    void wandwright$setRegenDelay(int ticks);

    int wandwright$getRecallTicks();

    void wandwright$startRecall(int ticks);

    SpellCooldowns wandwright$cooldowns();
}
