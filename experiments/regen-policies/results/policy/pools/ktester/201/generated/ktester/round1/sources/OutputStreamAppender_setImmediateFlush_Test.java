package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_setImmediateFlush_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private OutputStreamAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // A plain appender is sufficient; no context or encoder is needed
        // for exercising the immediateFlush flag.
        appender = new OutputStreamAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case a future test adds start/stop logic.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * By specification the {@code immediateFlush} flag is {@code true}
     * when a new {@link OutputStreamAppender} is created.
     */
    @Test
    void defaultImmediateFlush_isTrue() {
        // When
        boolean actual = appender.isImmediateFlush();
        // Then
        assertTrue(actual, "The default value of immediateFlush should be true");
    }

    /**
     * Setting the flag to {@code false} must be reflected by the getter.
     */
    @Test
    void setImmediateFlush_toFalse() {
        // When
        appender.setImmediateFlush(false);
        boolean actual = appender.isImmediateFlush();
        // Then
        assertFalse(actual, "After setImmediateFlush(false) the getter should return false");
    }

    /**
     * The flag can be toggled back to {@code true} after being set to {@code false}.
     */
    @Test
    void setImmediateFlush_toggleBackToTrue() {
        // Given
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "Pre‑condition: flag should be false");
        // When
        appender.setImmediateFlush(true);
        boolean actual = appender.isImmediateFlush();
        // Then
        assertTrue(actual, "After setImmediateFlush(true) the getter should return true");
    }

    /**
     * Re‑setting the flag to the same value does not change the observable state.
     */
    @Test
    void setImmediateFlush_idempotentWhenSameValue() {
        // Given
        appender.setImmediateFlush(true);
        boolean firstRead = appender.isImmediateFlush();
        // When
        appender.setImmediateFlush(true);
        boolean secondRead = appender.isImmediateFlush();
        // Then
        assertEquals(firstRead, secondRead, "Calling setImmediateFlush with the current value must leave the state unchanged");
    }

    /**
     * The setter must update the flag and the getter must reflect the new value.
     * This test runs for both {@code true} and {@code false}.
     */
    @ParameterizedTest(name = "setImmediateFlush({0}) → isImmediateFlush() returns {0}")
    @ValueSource(booleans = { true, false })
    void setImmediateFlush_updatesGetter(boolean newValue) {
        // When: set the flag
        assertDoesNotThrow(() -> appender.setImmediateFlush(newValue), "setImmediateFlush should not throw for a valid boolean argument");
        // Then: getter reflects the change
        assertEquals(newValue, appender.isImmediateFlush(), "isImmediateFlush() must return the value passed to setImmediateFlush()");
    }

    /**
     * Re‑setting the flag to the same value repeatedly must leave the observable
     * state unchanged (idempotent behaviour).
     */
    @ParameterizedTest(name = "setImmediateFlush({0}) repeated {1} times → isImmediateFlush() returns {0}")
    @CsvSource({ "true, 2", "true, 5", "false, 2", "false, 5" })
    void setImmediateFlush_idempotentWhenRepeated(boolean value, int repetitions) {
        // When: invoke the setter multiple times with the same argument
        for (int i = 0; i < repetitions; i++) {
            appender.setImmediateFlush(value);
        }
        // Then: the getter still returns the same value
        assertEquals(value, appender.isImmediateFlush(), "Repeated calls with the same value must not alter the flag");
    }

    /**
     * Verify that toggling the flag back and forth works as expected.
     */
    @Test
    void setImmediateFlush_toggleBackAndForth() {
        // Given: set to false first
        appender.setImmediateFlush(false);
        assertFalse(appender.isImmediateFlush(), "Pre‑condition: flag should be false");
        // When: toggle back to true
        appender.setImmediateFlush(true);
        // Then: getter reports true
        assertTrue(appender.isImmediateFlush(), "After toggling back, flag should be true");
    }
}
