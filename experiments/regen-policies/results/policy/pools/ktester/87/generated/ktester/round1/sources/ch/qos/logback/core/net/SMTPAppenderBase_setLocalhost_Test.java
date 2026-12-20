package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.mail.internet.InternetAddress;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.Layout;
import java.util.Collections;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setLocalhost_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected boolean eventMarksEndOfLife(Object eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<Object> cb, StringBuffer sbuf) {
            // No‑op for this test
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout – its behaviour is irrelevant for the test
            return new PatternLayoutBase<Object>() {

                @Override
                public String doLayout(Object event) {
                    return toPattern;
                }

                // PatternLayoutBase requires this abstract method.
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    // An empty map is sufficient for the test scenario.
                    return Collections.emptyMap();
                }
            };
        }

        @Override
        protected Layout<Object> makeSubjectLayout(String subjectStr) {
            // Return a dummy layout – its behaviour is irrelevant for the test
            return new LayoutBase<Object>() {

                @Override
                public String doLayout(Object event) {
                    return subjectStr;
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }

                @Override
                public boolean isStarted() {
                    return true;
                }
            };
        }

        @Override
        protected void subAppend(CyclicBuffer<Object> cb, Object eventObject) {
            // No‑op for this test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly stop the appender in case start() was called in future tests.
        if (appender != null) {
            appender.stop();
        }
        appender = null;
    }

    /**
     * Supplies the diverse set of input / expected pairs extracted from the JSON test cases.
     */
    private static Stream<Arguments> provideLocalhostValues() {
        // a 256‑character long hostname (all 'a')
        String longHost = "a".repeat(256);
        return Stream.of(// typical hostname
        Arguments.of("myhost.example.com", "myhost.example.com"), // empty string
        Arguments.of("", ""), // null value
        Arguments.of(null, null), // whitespace only
        Arguments.of("   ", "   "), // leading and trailing spaces
        Arguments.of("  hostWithSpaces  ", "  hostWithSpaces  "), // special characters
        Arguments.of("host!@#$.com", "host!@#$.com"), // Unicode hostname
        Arguments.of("ホスト名.jp", "ホスト名.jp"), // long hostname (256 chars)
        Arguments.of(longHost, longHost), // hostname with hyphens
        Arguments.of("host-with-dash", "host-with-dash"), // IP address as hostname
        Arguments.of("192.168.1.1", "192.168.1.1"));
    }

    @Test
    void setLocalhost_assignsValue_correctly() {
        // given
        String expected = "my.localhost.example.com";
        // when
        appender.setLocalhost(expected);
        // then
        assertEquals(expected, appender.getLocalhost(), "The localhost property should be set to the supplied value");
    }

    @Test
    void setLocalhost_allowsNullValue() {
        // given
        String expected = null;
        // when
        appender.setLocalhost(expected);
        // then
        assertNull(appender.getLocalhost(), "The localhost property should be null when a null value is supplied");
    }

    /**
     * Parameterized test that covers the majority of the JSON‑driven test cases.
     */
    @ParameterizedTest(name = "[{index}] setLocalhost(\"{0}\") ⇒ \"{1}\"")
    @MethodSource("provideLocalhostValues")
    void setLocalhost_variousInputs(String input, String expected) {
        // when
        appender.setLocalhost(input);
        // then
        assertEquals(expected, appender.getLocalhost(), () -> "Expected getLocalhost() to return the value that was set");
    }

    /**
     * Verifies that calling {@code setLocalhost} multiple times stores the last value.
     */
    @Test
    void setLocalhost_multipleAssignments_lastOneWins() {
        // first assignment
        appender.setLocalhost("firstHost");
        // second assignment – should overwrite the first
        appender.setLocalhost("secondHost");
        assertEquals("secondHost", appender.getLocalhost(), "The last assigned localhost value should be returned");
    }
}
