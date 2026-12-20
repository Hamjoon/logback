package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class OnPrintStreamStatusListenerBase_setResetResistant_Test {

    private TestListener listener;

    /**
     * Minimal concrete implementation of the abstract base class.
     * The {@code getPrintStream()} method is not used by the
     * {@code setResetResistant} tests, so it simply returns {@code null}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {

        @Override
        protected java.io.PrintStream getPrintStream() {
            // no printing needed for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        listener = new TestListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        listener = null;
    }

    @Test
    void setResetResistant_true_shouldMarkListenerAsResetResistant() {
        // given
        // (listener already created in @BeforeEach)
        // when
        listener.setResetResistant(true);
        // then
        assertTrue(listener.isResetResistant(), "Listener should report resetResistant == true after setting it to true");
    }

    @Test
    void setResetResistant_false_shouldMarkListenerAsNotResetResistant() {
        // given
        // (listener already created in @BeforeEach)
        // when
        listener.setResetResistant(false);
        // then
        assertFalse(listener.isResetResistant(), "Listener should report resetResistant == false after setting it to false");
    }

    @Test
    void defaultResetResistant_isFalse() {
        // given: a freshly created listener (already done in @BeforeEach)
        // when: we query the flag without having called setResetResistant
        boolean actual = listener.isResetResistant();
        // then: the default should be false
        assertFalse(actual, "Listener should be non‑reset‑resistant by default");
    }

    @ParameterizedTest(name = "setResetResistant({0}) should be reflected by isResetResistant()")
    @ValueSource(booleans = { true, false })
    void setResetResistant_shouldReflectInIsResetResistant(boolean valueToSet) {
        // given: a fresh listener
        // when: we set the flag to the supplied value
        listener.setResetResistant(valueToSet);
        // then: isResetResistant must return the same value
        assertEquals(valueToSet, listener.isResetResistant(), "Listener should report resetResistant == " + valueToSet + " after setting it");
    }

    @Test
    void toggleResetResistant_multipleTimes_behaviourIsConsistent() {
        // given: a fresh listener (resetResistant == false)
        // when: we toggle the flag several times
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant(), "After first true set, flag should be true");
        listener.setResetResistant(false);
        assertFalse(listener.isResetResistant(), "After setting false, flag should be false");
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant(), "After second true set, flag should be true again");
    }
}
