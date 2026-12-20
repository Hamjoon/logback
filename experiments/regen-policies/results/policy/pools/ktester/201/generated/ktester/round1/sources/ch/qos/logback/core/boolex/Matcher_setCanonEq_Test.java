package ch.qos.logback.core.boolex;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Matcher_setCanonEq_Test {

    private Context context;

    private Matcher matcher;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Matcher for each test
        context = new ContextBase();
        matcher = new Matcher();
        matcher.setContext(context);
        matcher.setName("testMatcher");
    }

    @AfterEach
    void teardownAfterEach() {
        // Cleanup references – not strictly required but keeps the pattern consistent
        matcher = null;
        context = null;
    }

    @Test
    void defaultCanonEqIsFalse() {
        // Given a newly created Matcher (no explicit call to setCanonEq)
        // When we query the canonical‑equivalence flag
        boolean canonEq = matcher.isCanonEq();
        // Then it should be false by default
        assertFalse(canonEq, "canonEq should be false by default");
    }

    @Test
    void setCanonEqTrueReflectsInIsCanonEq() {
        // Given a Matcher
        // When we enable canonical‑equivalence
        matcher.setCanonEq(true);
        // Then isCanonEq should return true
        assertTrue(matcher.isCanonEq(), "canonEq should be true after setCanonEq(true)");
    }

    @Test
    void setCanonEqFalseReflectsInIsCanonEq() {
        // Given a Matcher with canonEq previously set to true
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "pre‑condition failed: canonEq should be true");
        // When we disable canonical‑equivalence
        matcher.setCanonEq(false);
        // Then isCanonEq should return false
        assertFalse(matcher.isCanonEq(), "canonEq should be false after setCanonEq(false)");
    }

    @Test
    void multipleTogglesResultInCorrectFinalState() {
        // Description: Toggle canonEq multiple times – true → false → true.
        // The final state must reflect the last assignment (true).
        // First toggle: enable
        matcher.setCanonEq(true);
        assertTrue(matcher.isCanonEq(), "After first setCanonEq(true) the flag should be true");
        // Second toggle: disable
        matcher.setCanonEq(false);
        assertFalse(matcher.isCanonEq(), "After setCanonEq(false) the flag should be false");
        // Third toggle: enable again
        matcher.setCanonEq(true);
        // Verify final state
        assertTrue(matcher.isCanonEq(), "After final setCanonEq(true) the flag should be true");
    }
}
