package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import ch.qos.logback.core.Layout;
// <-- added import
import static org.mockito.Mockito.mock;
// <-- needed for stubbing
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getSuffixPattern_Test {

    private TestSyslogAppender appender;

    /**
     * Minimal concrete implementation used only for testing the getter / setter.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        @Override
        public Layout<String> buildLayout() {
            // not needed for the current tests
            return null;
        }

        // The base method does not declare any checked exceptions, so we must not
        // add a throws clause here.
//         @Override
//         public SyslogOutputStream createOutputStream() {
//             // Provide a mock SyslogOutputStream so that start()/stop() can run without NPE.
//             SyslogOutputStream mockSos = mock(SyslogOutputStream.class);
//             // The start() method queries the send buffer size; return a harmless value.
//             when(mockSos.getSendBufferSize()).thenReturn(0);
//             return mockSos;
//         }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // dummy value
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was invoked in a future test.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    private static Stream<Arguments> suffixPatternProvider() {
        return Stream.of(Arguments.of("firstPattern", "firstPattern"), Arguments.of("secondPattern", "secondPattern"), Arguments.of("   ", "   "), Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"), Arguments.of("測試✓", "測試✓"));
    }

    /**
     * Helper that prepares the appender with the minimal configuration required
     * for a successful {@code start()} call. The concrete {@code TestSyslogAppender}
     * returns {@code null} for {@code createOutputStream()}, which is acceptable
     * because the tests only verify that {@code start()} does not mutate the
     * {@code suffixPattern} field.
     */
    private void prepareAppenderForStart() {
        // a dummy layout to satisfy AppenderBase.start() checks
        @SuppressWarnings("unchecked")
        Layout<String> dummyLayout = (Layout<String>) mock(Layout.class);
        appender.setLayout(dummyLayout);
        appender.setSyslogHost("localhost");
        appender.setPort(SyslogConstants.SYSLOG_PORT);
        appender.setCharset(StandardCharsets.UTF_8);
    }

    @Test
    void defaultSuffixPatternIsNull() {
        // GIVEN – a newly created appender (set up in @BeforeEach)
        // WHEN
        String suffix = appender.getSuffixPattern();
        // THEN
        assertNull(suffix, "Suffix pattern should be null before any setter call");
    }

    @Test
    void setAndGetSuffixPattern() {
        // GIVEN
        String expected = "%msg%n";
        // WHEN
        appender.setSuffixPattern(expected);
        String actual = appender.getSuffixPattern();
        // THEN
        assertEquals(expected, actual, "Getter should return the value previously set by the setter");
    }

    @Test
    void setSuffixPatternToEmptyString() {
        // GIVEN
        String expected = "";
        // WHEN
        appender.setSuffixPattern(expected);
        String actual = appender.getSuffixPattern();
        // THEN
        assertEquals(expected, actual, "Getter should correctly handle empty string values");
    }

    @Test
    void setSuffixPatternToNull() {
        // GIVEN
        appender.setSuffixPattern(null);
        // WHEN
        String actual = appender.getSuffixPattern();
        // THEN
        assertNull(actual, "Getter should return null after the suffixPattern is set to null");
    }

    @ParameterizedTest(name = "setSuffixPattern(''{0}'') → getSuffixPattern() = ''{1}''")
    @MethodSource("suffixPatternProvider")
    void suffixPatternGetterVariousValues(String setValue, String expected) {
        // GIVEN
        appender.setSuffixPattern(setValue);
        // WHEN
        String actual = appender.getSuffixPattern();
        // THEN
        assertEquals(expected, actual, "Getter should return exactly the string that was set, even for edge‑case values");
    }

    @Test
    void setSuffixPatternMultipleTimesKeepsLastValue() {
        // GIVEN
        appender.setSuffixPattern("firstPattern");
        appender.setSuffixPattern("secondPattern");
        // WHEN
        String actual = appender.getSuffixPattern();
        // THEN
        assertEquals("secondPattern", actual, "The last call to setSuffixPattern should win");
    }

    @Test
    void resetSuffixPatternToNullAfterNonNull() {
        // GIVEN
        appender.setSuffixPattern("temp");
        appender.setSuffixPattern(null);
        // WHEN
        String actual = appender.getSuffixPattern();
        // THEN
        assertNull(actual, "After resetting to null the getter must return null");
    }

    @Test
    void startDoesNotAlterConfiguredSuffixPattern() {
        // GIVEN
        String configured = "lifecyclePattern";
        appender.setSuffixPattern(configured);
        prepareAppenderForStart();
        // WHEN
        // may initialise internal resources
        appender.start();
        String afterStart = appender.getSuffixPattern();
        // THEN
        assertEquals(configured, afterStart, "Calling start() must not change the previously configured suffixPattern");
    }

    @Test
    void stopDoesNotAlterConfiguredSuffixPattern() {
        // GIVEN
        String configured = "configuredPattern";
        appender.setSuffixPattern(configured);
        prepareAppenderForStart();
        // ensure the appender is in a started state
        appender.start();
        // WHEN
        appender.stop();
        String afterStop = appender.getSuffixPattern();
        // THEN
        assertEquals(configured, afterStop, "Calling stop() must not change the stored suffixPattern");
    }
}