package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.Future;
import jakarta.mail.Session;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;

class SMTPAppenderBase_setLocalhost_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used only for testing the abstract base class.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            return null;
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side effects.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies a variety of input strings together with the expected stored
     * value. The expected value is identical to the input because the setter
     * does not perform any trimming or validation.
     */
    private static Stream<Arguments> provideLocalhostValues() {
        return Stream.of(// typical non‑null hostname
        Arguments.of("mail.example.com", "mail.example.com"), // null value – handled in a dedicated test below
        // empty string
        Arguments.of("", ""), // leading/trailing whitespace should be preserved
        Arguments.of("   spaced.example.com   ", "   spaced.example.com   "), // hyphens, underscores and other allowed punctuation
        Arguments.of("host-with-dash_and_underscore.example.com", "host-with-dash_and_underscore.example.com"), // Unicode characters
        Arguments.of("例子.测试", "例子.测试"), // newline character inside the string
        Arguments.of("line1\nline2", "line1\nline2"));
    }

    @Test
    void setLocalhost_assignsValue_correctly() {
        // given
        String expectedHost = "my.local.host";
        // when
        appender.setLocalhost(expectedHost);
        // then
        assertEquals(expectedHost, appender.getLocalhost(), "The localhost field should be set to the value passed to setLocalhost");
    }

    @Test
    void setLocalhost_allowsNullValue() {
        // given
        String expectedHost = null;
        // when
        appender.setLocalhost(expectedHost);
        // then
        assertNull(appender.getLocalhost(), "The localhost field should be null when setLocalhost is called with null");
    }

    /**
     * Verifies that {@code setLocalhost} stores the exact string that is passed,
     * including empty strings, whitespace, special characters, Unicode and
     * control characters.
     */
    @ParameterizedTest(name = "{index}: setLocalhost(''{0}'') → getLocalhost() = ''{1}''")
    @MethodSource("provideLocalhostValues")
    void setLocalhost_preservesProvidedValue(String input, String expected) {
        // when
        appender.setLocalhost(input);
        // then
        assertEquals(expected, appender.getLocalhost(), "The localhost field should contain exactly the value supplied to setLocalhost");
    }

    @Test
    void setLocalhost_multipleCalls_lastValueWins() {
        // first call
        appender.setLocalhost("a");
        assertEquals("a", appender.getLocalhost(), "After first call, getLocalhost() should return the first value");
        // second call overwrites the first
        appender.setLocalhost("b");
        assertEquals("b", appender.getLocalhost(), "After second call, getLocalhost() should return the most recent value");
    }

    @Test
    void setLocalhost_doesNotAffectOtherProperties() {
        // set an unrelated property first
        appender.setUsername("originalUser");
        // change localhost
        appender.setLocalhost("x");
        // verify both values are as expected
        assertEquals("x", appender.getLocalhost(), "localhost should be set to the supplied value");
        assertEquals("originalUser", appender.getUsername(), "Setting localhost must not modify the username property");
    }

    @Test
    void setLocalhost_acceptsVeryLongHostname() {
        // Build a 1024‑character string (a typical upper bound for hostnames in tests)
        StringBuilder sb = new StringBuilder(1024);
        for (int i = 0; i < 1024; i++) {
            sb.append('a');
        }
        String longHostname = sb.toString();
        // when
        appender.setLocalhost(longHostname);
        // then
        assertEquals(longHostname, appender.getLocalhost(), "The very long hostname should be stored without truncation");
    }
}