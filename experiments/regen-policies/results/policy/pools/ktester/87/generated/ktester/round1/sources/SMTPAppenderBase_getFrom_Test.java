package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.internet.InternetAddress;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getFrom_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            // No lifecycle handling needed for this test.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No buffer filling needed for this test.
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout; the implementation is irrelevant for the test.
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Return a dummy layout; the implementation is irrelevant for the test.
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No actual appending required for the getFrom tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped in case start() was invoked in future tests.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Provides a range of non‑null strings that should be returned unchanged
     * by {@link SMTPAppenderBase#getFrom()} after being set via {@code setFrom}.
     */
    private static Stream<Arguments> provideNonNullFromValues() {
        return Stream.of(Arguments.of("john.doe@example.com", "regular e‑mail address"), Arguments.of("", "empty string"), Arguments.of("   ", "whitespace‑only string"));
    }

    @Test
    @DisplayName("getFrom() returns null when no value has been set")
    void getFromReturnsNullByDefault() {
        assertNull(appender.getFrom(), "Expected getFrom() to return null when the 'from' property has not been configured.");
    }

    @Test
    @DisplayName("setFrom(String) followed by getFrom() returns the same value")
    void setFromThenGetFromReturnsSameValue() {
        String expected = "test@example.com";
        appender.setFrom(expected);
        assertEquals(expected, appender.getFrom(), "getFrom() should return the value previously supplied via setFrom(String).");
    }

    @Test
    @DisplayName("setFrom(null) results in getFrom() returning null")
    void setFromNullResultsInNull() {
        appender.setFrom(null);
        assertNull(appender.getFrom(), "After setting a null 'from' address, getFrom() should return null.");
    }

    @Test
    @DisplayName("setFrom('') returns empty string")
    void setFromEmptyStringReturnsEmpty() {
        appender.setFrom("");
        assertEquals("", appender.getFrom(), "When setFrom(\"\") is called, getFrom() must return the empty string unchanged.");
    }

    @Test
    @DisplayName("setFrom('   ') returns whitespace string unchanged")
    void setFromWhitespaceStringReturnsWhitespace() {
        String whitespace = "   ";
        appender.setFrom(whitespace);
        assertEquals(whitespace, appender.getFrom(), "When setFrom(\"   \") is called, getFrom() should return the same whitespace string.");
    }
}