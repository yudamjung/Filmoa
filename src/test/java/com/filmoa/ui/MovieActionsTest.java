package com.filmoa.ui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MovieActionsTest {

    @Test
    void objectParticleFollowsFinalConsonant() {
        assertEquals("을", MovieActions.objectParticle("인셉션"));
        assertEquals("를", MovieActions.objectParticle("파묘"));
        assertEquals("를", MovieActions.objectParticle("존 윅 4"));
        assertEquals("을", MovieActions.objectParticle("Avatar 3"));
        assertEquals("을(를)", MovieActions.objectParticle("Avatar"));
    }
}
