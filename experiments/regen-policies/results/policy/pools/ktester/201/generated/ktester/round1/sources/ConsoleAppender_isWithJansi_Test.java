package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConsoleAppender_isWithJansi_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private ConsoleAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new appender for every test to avoid state leakage.
        appender = new ConsoleAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // The appender does not hold external resources that need explicit cleanup.
        // If start() had been called we would stop it here, but it is not needed.
        appender = null;
    }

    /**
     * Provides a sequence of boolean values to be applied one after another.
     * The last value in the array is the expected final state.
     */
    private static Stream<Arguments> toggleSequences() {
        return Stream.of(// single toggle (already covered by basic tests but kept for completeness)
        Arguments.of(new boolean[] { true }, true), // multiple toggles: true → false → true → false → true
        Arguments.of(new boolean[] { true, false, true, false, true }, true), // false → true → false
        Arguments.of(new boolean[] { false, true, false }, false));
    }

    @Test
    @DisplayName("Default withJansi flag should be false")
    void defaultWithJansiIsFalse() {
        // given – a freshly constructed ConsoleAppender (handled in @BeforeEach)
        // when
        boolean result = appender.isWithJansi();
        // then
        assertFalse(result, "The default value of withJansi should be false");
    }

    @Test
    @DisplayName("Setting withJansi to true should be reflected by isWithJansi()")
    void setWithJansiTrueIsReflected() {
        // given
        appender.setWithJansi(true);
        // when
        boolean result = appender.isWithJansi();
        // then
        assertTrue(result, "isWithJansi() should return true after setWithJansi(true)");
    }

    @Test
    @DisplayName("Setting withJansi to false after true should be reflected by isWithJansi()")
    void setWithJansiToggleBackToFalse() {
        // given
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Pre‑condition: flag should be true after first set");
        // when
        appender.setWithJansi(false);
        boolean result = appender.isWithJansi();
        // then
        assertFalse(result, "isWithJansi() should return false after setWithJansi(false)");
    }

    @Test
    @DisplayName("Explicitly setting withJansi to false (default) stays false")
    void setWithJansiExplicitFalse() {
        // given
        appender.setWithJansi(false);
        // when
        boolean result = appender.isWithJansi();
        // then
        assertFalse(result, "isWithJansi() should remain false after setWithJansi(false)");
    }

    @ParameterizedTest(name = "Applying toggles {0} should end with {1}")
    @MethodSource("toggleSequences")
    @DisplayName("Multiple toggles of withJansi flag")
    void multipleToggles(boolean[] toggles, boolean expectedFinal) {
        for (boolean value : toggles) {
            appender.setWithJansi(value);
        }
        assertEquals(expectedFinal, appender.isWithJansi(), "After applying the toggle sequence the final flag value should match");
    }

    @Test
    @DisplayName("isWithJansi() after start() when flag set to true")
    void isWithJansiAfterStartTrue() {
        // given
        appender.setWithJansi(true);
        // when
        // start() should not modify the flag
        appender.start();
        boolean result = appender.isWithJansi();
        // then
        assertTrue(result, "Flag must stay true after start()");
    }

    @Test
    @DisplayName("isWithJansi() after start() when flag set to false")
    void isWithJansiAfterStartFalse() {
        // given
        appender.setWithJansi(false);
        // when
        appender.start();
        boolean result = appender.isWithJansi();
        // then
        assertFalse(result, "Flag must stay false after start()");
    }

    @Test
    @DisplayName("Changing console target does not affect withJansi flag")
    void targetChangeDoesNotAffectWithJansi() {
        // given
        appender.setWithJansi(true);
        assertTrue(appender.isWithJansi(), "Pre‑condition: flag should be true");
        // when
        // accepted string according to ConsoleTarget enum
        appender.setTarget("System.err");
        boolean result = appender.isWithJansi();
        // then
        assertTrue(result, "Changing target must not modify the withJansi flag");
    }

    @Test
    @DisplayName("Reflection can set private withJansi field bypassing setter")
    void reflectionSetsWithJansiDirectly() throws Exception {
        // given – use reflection to set the field directly
        Field field = ConsoleAppender.class.getDeclaredField("withJansi");
        field.setAccessible(true);
        field.set(appender, true);
        // when
        boolean result = appender.isWithJansi();
        // then
        assertTrue(result, "isWithJansi() must reflect the value set via reflection");
    }

    @Test
    @DisplayName("Calling isWithJansi() on a null reference throws NPE")
    void nullReferenceThrowsNPE() {
        ConsoleAppender<String> nullAppender = null;
        assertThrows(NullPointerException.class, nullAppender::isWithJansi, "Invoking isWithJansi() on a null reference should throw NullPointerException");
    }
}