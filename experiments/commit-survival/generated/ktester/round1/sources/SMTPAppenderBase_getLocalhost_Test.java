package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getLocalhost_Test {

    private TestSMTPAppender appender;

    /**
     * A very small concrete subclass used only for testing the getter/setter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // not needed for these tests
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // not needed for these tests
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test in case start() is called
        // by future extensions of this test suite.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies all single‑set test cases extracted from the specification:
     * empty strings, whitespace, special characters, Unicode, long strings, etc.
     */
    private static Stream<Arguments> singleValueProvider() {
        return Stream.of(// Set and get localhost
        Arguments.of("mail.example.com", "mail.example.com"), Arguments.of("", ""), Arguments.of(null, null), // Whitespace handling
        Arguments.of("   ", "   "), Arguments.of("\t\n\r", "\t\n\r"), // Special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",./<>?", "!@#$%^&*()_+-=[]{}|;':\",./<>?"), Arguments.of("mail.example.com:25", "mail.example.com:25"), // Unicode handling
        Arguments.of("メール例.テスト", "メール例.テスト"), Arguments.of("😀🚀🌍", "😀🚀🌍"), // Boundary length strings
        Arguments.of("a", "a"), Arguments.of("L", "L"), Arguments.of("x", "x"), // Very long string (over 200 characters)
        Arguments.of("aVeryLongStringThatExceedsTypicalHostnameLengthsAndContainsMultipleSegmentsToTestBoundaryConditionsLikeMaximumAllowedLengthInVariousMailServersAndTransportLayers", "aVeryLongStringThatExceedsTypicalHostnameLengthsAndContainsMultipleSegmentsToTestBoundaryConditionsLikeMaximumAllowedLengthInVariousMailServersAndTransportLayers"));
    }

    @Test
    @DisplayName("getLocalhost() returns null when no value has been set")
    void getLocalhost_returnsNullByDefault() {
        // Given – a newly created appender (setup in @BeforeEach)
        // When
        String result = appender.getLocalhost();
        // Then
        assertNull(result, "Expected localhost to be null before any setter call");
    }

    @Test
    @DisplayName("getLocalhost() returns the value previously set via setLocalhost(String)")
    void getLocalhost_returnsValueAfterSetter() {
        // Given
        String expected = "my-host.example.com";
        appender.setLocalhost(expected);
        // When
        String actual = appender.getLocalhost();
        // Then
        assertEquals(expected, actual, "Getter should return the value supplied to the setter");
    }

    @Test
    @DisplayName("Multiple setLocalhost() calls – last value wins")
    void multipleUpdates_lastValueIsReturned() {
        // Given
        appender.setLocalhost("first.example.com");
        appender.setLocalhost("second.example.org");
        // When
        String actual = appender.getLocalhost();
        // Then
        assertEquals("second.example.org", actual, "The second call to setLocalhost should overwrite the first value");
    }

    @Test
    @DisplayName("Setting a value then resetting to null yields null")
    void multipleUpdates_resetToNullReturnsNull() {
        // Given
        appender.setLocalhost("initial");
        appender.setLocalhost(null);
        // When
        String actual = appender.getLocalhost();
        // Then
        assertNull(actual, "After resetting to null, getLocalhost should return null");
    }

    @Test
    @DisplayName("Value survives start() call")
    void lifecycle_preStartValuePersistsAfterStart() {
        // Given
        appender.setLocalhost("preStart.example.com");
        // When
        // start does not modify localhost
        appender.start();
        String afterStart = appender.getLocalhost();
        // Then
        assertEquals("preStart.example.com", afterStart, "getLocalhost should return the configured value after start()");
    }

    @Test
    @DisplayName("Value survives stop() call")
    void lifecycle_postStopValuePersistsAfterStop() {
        // Given
        appender.setLocalhost("postStop.example.com");
        // When
        // stop does not modify localhost
        appender.stop();
        String afterStop = appender.getLocalhost();
        // Then
        assertEquals("postStop.example.com", afterStop, "getLocalhost should return the configured value after stop()");
    }
}