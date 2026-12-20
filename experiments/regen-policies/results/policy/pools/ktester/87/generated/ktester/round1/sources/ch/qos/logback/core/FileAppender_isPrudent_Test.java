package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_isPrudent_Test {

    /**
     * Instance of the class under test, created before each test method.
     */
    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // FileAppender has a no‑arg constructor; we can safely instantiate it.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        // if a test accidentally starts it.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("Default prudent flag should be false")
    void defaultPrudentIsFalse() {
        // given – a freshly constructed FileAppender (setup in @BeforeEach)
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "FileAppender should be non‑prudent by default");
    }

    @Test
    @DisplayName("Setting prudent to true should be reflected by isPrudent()")
    void setPrudentTrue() {
        // given
        appender.setPrudent(true);
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertTrue(prudent, "FileAppender should report prudent = true after setPrudent(true)");
    }

    @Test
    @DisplayName("Setting prudent to false should be reflected by isPrudent()")
    void setPrudentFalse() {
        // given – first set to true to ensure the setter actually changes the state
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Pre‑condition failed: prudent should be true after first set");
        // when – set back to false
        appender.setPrudent(false);
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "FileAppender should report prudent = false after setPrudent(false)");
    }

    /**
     * Parameterized test that verifies {@link FileAppender#setPrudent(boolean)} and
     * {@link FileAppender#isPrudent()} work for both possible flag values.
     *
     * @param input   the value passed to {@code setPrudent}
     * @param expected the expected result from {@code isPrudent()}
     */
    @ParameterizedTest(name = "setPrudent({0}) → isPrudent() == {1}")
    @CsvSource({ "true, true", "false, false" })
    @DisplayName("Parameterized test for setPrudent / isPrudent round‑trip")
    void setPrudentParameterized(boolean input, boolean expected) {
        // given
        appender.setPrudent(input);
        // when
        boolean actual = appender.isPrudent();
        // then
        assertEquals(expected, actual, () -> "After setPrudent(" + input + "), isPrudent() should return " + expected);
    }
}
