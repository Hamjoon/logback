package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FileAppender_setAppend_Test {

    private FileAppender<String> appender;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh spy instance for every test
        appender = spy(new FileAppender<>());
        // Stub out file‑related operations.  They are only required for the
        // tests that call {@code start()}, but we declare them leniently to
        // avoid UnnecessaryStubbingException in the other tests.
        lenient().doNothing().when(appender).openFile(anyString());
        lenient().doReturn(false).when(appender).checkForFileCollisionInPreviousFileAppenders();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the combinations of a single {@code setAppend} call and the
     * expected result of {@code isAppend()}.
     */
    private static Stream<Arguments> singleAppendProvider() {
        return Stream.of(Arguments.of(null, true, "default value (no call)"), Arguments.of(true, true, "setAppend(true)"), Arguments.of(false, false, "setAppend(false)"));
    }

    @Test
    void setAppendShouldChangeAppendFlagToTrue() {
        assertTrue(appender.isAppend(), "Append flag should be true by default");
        appender.setAppend(true);
        assertTrue(appender.isAppend(), "Append flag should be true after setAppend(true)");
    }

    @Test
    void setAppendShouldChangeAppendFlagToFalse() {
        assertTrue(appender.isAppend(), "Append flag should be true by default");
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append flag should be false after setAppend(false)");
    }

    @Test
    void setAppendMultipleTimesShouldReflectLastValue() {
        assertTrue(appender.isAppend());
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append flag should be false after first change");
        appender.setAppend(true);
        assertTrue(appender.isAppend(), "Append flag should be true after second change");
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append flag should be false after third change");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("singleAppendProvider")
    void setAppendSingleStep(Boolean valueToSet, boolean expected, String description) {
        assertTrue(appender.isAppend(), "Pre‑condition: default append flag must be true");
        if (valueToSet != null) {
            appender.setAppend(valueToSet);
        }
        assertEquals(expected, appender.isAppend(), "After " + (valueToSet == null ? "no call" : "setAppend(" + valueToSet + ")") + " the append flag should be " + expected);
    }

    @Test
    void defaultAppenderHasAppendTrue() {
        assertTrue(appender.isAppend(), "A newly instantiated FileAppender must have append == true");
    }

    @Test
    void multipleSetAppendCallsReflectLastValue() {
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "After first setAppend(false)");
        appender.setAppend(true);
        assertTrue(appender.isAppend(), "After second setAppend(true)");
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "After third setAppend(false)");
    }

    @Test
    void setAppendTrueTwiceLeavesFlagTrue() {
        appender.setAppend(true);
        appender.setAppend(true);
        assertTrue(appender.isAppend(), "Two successive setAppend(true) calls must keep flag true");
    }

    @Test
    void setAppendFalseTwiceLeavesFlagFalse() {
        appender.setAppend(false);
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Two successive setAppend(false) calls must keep flag false");
    }

    @Test
    void setAppendFalseThenConfigureFileAndStartRetainsFalse() {
        appender.setAppend(false);
        appender.setFile("target/test.log");
        // openFile is stubbed
        appender.start();
        assertFalse(appender.isAppend(), "Append flag must stay false after start() when it was set to false before");
    }

    @Test
    void setAppendTrueStartThenSetAppendFalseReflectsChange() {
        appender.setAppend(true);
        appender.setFile("target/test.log");
        // openFile stubbed
        appender.start();
        assertTrue(appender.isAppend(), "Append flag should be true after start()");
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append flag must reflect the latest setAppend(false) even after the appender has started");
    }

    @Test
    void appendAndPrudentFlagsAreIndependent() {
        appender.setAppend(true);
        appender.setPrudent(true);
        assertTrue(appender.isAppend(), "Append flag must stay true when prudent mode is enabled");
        assertTrue(appender.isPrudent(), "Prudent flag must be true after setPrudent(true)");
    }

    @Test
    void setAppendFalseWithoutFileNameLeavesFileNull() {
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append flag must be false");
        assertNull(appender.getFile(), "File name should remain null when not configured");
    }

    @Test
    void setAppendTrueThenSetAppendFalseAfterStartWithNoFile() {
        appender.setAppend(true);
        // no file configured, openFile not invoked
        appender.start();
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Append flag must be false after calling setAppend(false) post‑start even if no file was configured");
    }
}
