package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doNothing;

class FileAppender_setPrudent_Test {

    /**
     * Instance of the class under test.
     */
    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender if it was started; this is a safe‑guard
        // for future extensions of the test suite.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> toggleMatrixProvider() {
        return Stream.of(// true → false
        Arguments.of(true, false, false), // false → true
        Arguments.of(false, true, true));
    }

    @Test
    void setPrudent_toTrue_reflectedByIsPrudent() {
        // given
        assertFalse(appender.isPrudent(), "Prudent should be false by default");
        // when
        appender.setPrudent(true);
        // then
        assertTrue(appender.isPrudent(), "Prudent flag should be true after setPrudent(true)");
    }

    @Test
    void setPrudent_toFalse_reflectedByIsPrudent() {
        // given
        // make sure we start from true
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Precondition: prudent should be true");
        // when
        appender.setPrudent(false);
        // then
        assertFalse(appender.isPrudent(), "Prudent flag should be false after setPrudent(false)");
    }

    @Test
    void defaultPrudentFlag_isFalse() {
        // No call to setPrudent – the default must be false.
        assertFalse(appender.isPrudent(), "A newly instantiated FileAppender must have prudent flag disabled by default");
    }

    @Test
    void setPrudent_true_twice_stillTrue() {
        appender.setPrudent(true);
        // second call should leave the flag unchanged
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Calling setPrudent(true) repeatedly must keep the flag true");
    }

    @Test
    void setPrudent_false_twice_stillFalse() {
        appender.setPrudent(false);
        // second call should leave the flag unchanged
        appender.setPrudent(false);
        assertFalse(appender.isPrudent(), "Calling setPrudent(false) repeatedly must keep the flag false");
    }

    @Test
    void toggleFromTrueToFalse_reflectedCorrectly() {
        appender.setPrudent(true);
        appender.setPrudent(false);
        assertFalse(appender.isPrudent(), "After toggling from true to false the flag must be false");
    }

    @Test
    void toggleFromFalseToTrue_reflectedCorrectly() {
        appender.setPrudent(false);
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "After toggling from false to true the flag must be true");
    }

    @Test
    void setPrudent_true_afterStart_noExceptionAndFlagUpdated()throws Exception {
        // Use a spy to avoid real file I/O when start() is called.
        FileAppender<String> spyAppender = Mockito.spy(new FileAppender<>());
        // openFile is invoked only if a file name is set; stub it just in case.
        doNothing().when(spyAppender).openFile(anyString());
        // start the appender – should not throw.
        assertDoesNotThrow(spyAppender::start, "start() must not throw for a fresh appender");
        // now set prudent flag
        assertDoesNotThrow(() -> spyAppender.setPrudent(true), "setPrudent(true) after start() must not throw");
        assertTrue(spyAppender.isPrudent(), "Flag must be true after setPrudent(true) post‑start");
    }

    @Test
    void setPrudent_false_afterStart_noExceptionAndFlagUpdated()throws Exception {
        FileAppender<String> spyAppender = Mockito.spy(new FileAppender<>());
        doNothing().when(spyAppender).openFile(anyString());
        assertDoesNotThrow(spyAppender::start, "start() must not throw for a fresh appender");
        assertDoesNotThrow(() -> spyAppender.setPrudent(false), "setPrudent(false) after start() must not throw");
        assertFalse(spyAppender.isPrudent(), "Flag must be false after setPrudent(false) post‑start");
    }

    @Test
    void setPrudent_true_doesNotAffectAppendFlag() {
        // By default, append flag is true.
        assertTrue(appender.isAppend(), "Precondition: append flag should be true by default");
        // Change prudent flag.
        appender.setPrudent(true);
        // Verify append flag unchanged.
        assertTrue(appender.isAppend(), "Setting prudent must not modify the append flag");
    }

    @ParameterizedTest(name = "{index} => first={0}, second={1}, expected={2}")
    @MethodSource("toggleMatrixProvider")
    void togglePrudentFlag_sequence(boolean first, boolean second, boolean expected) {
        appender.setPrudent(first);
        appender.setPrudent(second);
        assertEquals(expected, appender.isPrudent(), String.format("After setting %s then %s, expected prudent=%s", first, second, expected));
    }
}