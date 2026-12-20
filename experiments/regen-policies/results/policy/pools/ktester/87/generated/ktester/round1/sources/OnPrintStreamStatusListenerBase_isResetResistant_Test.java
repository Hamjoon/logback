package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OnPrintStreamStatusListenerBase_isResetResistant_Test {

    /**
     * Concrete instance used for the tests.
     */
    private OnPrintStreamStatusListenerBase listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a simple concrete subclass that returns System.out.
        listener = new OnPrintStreamStatusListenerBase() {

            @Override
            protected java.io.PrintStream getPrintStream() {
                return System.out;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the listener is stopped after each test to avoid side‑effects.
        if (listener != null && listener.isStarted()) {
            listener.stop();
        }
    }

    @Test
    @DisplayName("Default resetResistant flag should be false")
    void defaultResetResistantIsFalse() {
        // given – listener created in @BeforeEach
        // when
        boolean result = listener.isResetResistant();
        // then
        assertFalse(result, "resetResistant should be false by default");
    }

    @Test
    @DisplayName("Setter should change the resetResistant flag")
    void setResetResistantChangesFlag() {
        // given
        listener.setResetResistant(true);
        // when
        boolean result = listener.isResetResistant();
        // then
        assertTrue(result, "resetResistant should reflect the value set via setResetResistant");
    }

    /**
     * Parameterized test covering both possible values of the flag.
     *
     * <p>Ensures that {@code isResetResistant()} always mirrors the last value
     * provided to {@code setResetResistant(boolean)}.</p>
     *
     * @param value    the value to set via the setter
     * @param expected the expected return value of {@code isResetResistant()}
     */
    @ParameterizedTest(name = "setResetResistant({0}) → isResetResistant() == {1}")
    @CsvSource({ "true, true", "false, false" })
    @DisplayName("isResetResistant reflects value set by setResetResistant")
    void isResetResistantReflectsSetter(boolean value, boolean expected) {
        // given
        listener.setResetResistant(value);
        // when
        boolean actual = listener.isResetResistant();
        // then
        assertEquals(expected, actual, () -> "After setResetResistant(" + value + "), isResetResistant() should return " + expected);
    }
}
