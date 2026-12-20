package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FileAppender_isPrudent_Test {

    /**
     * Instance of the class under test.
     */
    private FileAppender<String> appender;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh FileAppender for every test to avoid state leakage.
        appender = new FileAppender<>();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case a test started it.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> prudentStateProvider() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(true, true), org.junit.jupiter.params.provider.Arguments.of(false, false));
    }

    /**
     * Verify that a newly‑constructed appender is not prudent by default.
     */
    @Test
    void defaultIsPrudentShouldBeFalse() {
        // given – a freshly created appender (handled in @BeforeEach)
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "FileAppender should be non‑prudent by default");
    }

    /**
     * Verify that setting the prudent flag to {@code true} is reflected by {@code isPrudent()}.
     */
    @Test
    void setPrudentTrueShouldBeReflected() {
        // given
        appender.setPrudent(true);
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertTrue(prudent, "FileAppender should report prudent = true after setPrudent(true)");
    }

    /**
     * Verify that resetting the prudent flag to {@code false} works as expected.
     */
    @Test
    void setPrudentFalseShouldBeReflected() {
        // given – first enable prudent mode
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Pre‑condition failed: prudent should be true");
        // when – disable it again
        appender.setPrudent(false);
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "FileAppender should report prudent = false after setPrudent(false)");
    }

    @Test
    void isPrudentRemainsTrueAfterStart() {
        // given
        appender.setPrudent(true);
        assertTrue(appender.isPrudent(), "Pre‑condition failed: prudent should be true before start");
        // when
        appender.start();
        // then
        assertTrue(appender.isPrudent(), "Prudent flag must stay true after start()");
    }

    @Test
    void isPrudentRemainsFalseAfterStart() {
        // given
        appender.setPrudent(false);
        assertFalse(appender.isPrudent(), "Pre‑condition failed: prudent should be false before start");
        // when
        appender.start();
        // then
        assertFalse(appender.isPrudent(), "Prudent flag must stay false after start()");
    }

    @Test
    void isPrudentRemainsTrueAfterStop() {
        // given
        appender.setPrudent(true);
        // start first to put the appender into a running state
        appender.start();
        assertTrue(appender.isPrudent(), "Pre‑condition failed: prudent should be true before stop");
        // when
        appender.stop();
        // then
        assertTrue(appender.isPrudent(), "Prudent flag must stay true after stop()");
    }

    @Test
    void isPrudentRemainsFalseAfterStop() {
        // given
        appender.setPrudent(false);
        appender.start();
        assertFalse(appender.isPrudent(), "Pre‑condition failed: prudent should be false before stop");
        // when
        appender.stop();
        // then
        assertFalse(appender.isPrudent(), "Prudent flag must stay false after stop()");
    }

    @Test
    void setPrudentTrueTwiceLeavesFlagTrue() {
        // given
        appender.setPrudent(true);
        // second call
        appender.setPrudent(true);
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertTrue(prudent, "Calling setPrudent(true) twice should keep the flag true");
    }

    @Test
    void transitionFalseToTrueResultsInTrue() {
        // given
        appender.setPrudent(false);
        appender.setPrudent(true);
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertTrue(prudent, "Transition from false to true must result in true");
    }

    @Test
    void transitionTrueToFalseResultsInFalse() {
        // given
        appender.setPrudent(true);
        appender.setPrudent(false);
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "Transition from true to false must result in false");
    }

    @Test
    void prudentTrueUnchangedBySetAppend() {
        // given
        appender.setPrudent(true);
        // change append mode
        appender.setAppend(false);
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertTrue(prudent, "Changing append mode must not affect prudent flag");
    }

    @Test
    void prudentTrueUnchangedBySetFile() {
        // given
        appender.setPrudent(true);
        // assign a file name
        appender.setFile("/tmp/log.txt");
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertTrue(prudent, "Assigning a file name must not affect prudent flag");
    }

    @Test
    void prudentFalseUnchangedBySetBufferSize() {
        // given
        appender.setPrudent(false);
        appender.setBufferSize(new FileSize(1024L));
        // when
        boolean prudent = appender.isPrudent();
        // then
        assertFalse(prudent, "Changing buffer size must not affect prudent flag");
    }

    /**
     * Demonstrates that a series of (setPrudent, expected) pairs all behave as
     * advertised.  The method is kept simple because the core logic is already
     * covered by the explicit tests above.
     */
    @ParameterizedTest(name = "[{index}] setPrudent({0}) → isPrudent() = {1}")
    @MethodSource("prudentStateProvider")
    void parameterisedPrudentState(boolean setValue, boolean expected) {
        appender.setPrudent(setValue);
        assertEquals(expected, appender.isPrudent(), "isPrudent() should reflect the value passed to setPrudent()");
    }
}