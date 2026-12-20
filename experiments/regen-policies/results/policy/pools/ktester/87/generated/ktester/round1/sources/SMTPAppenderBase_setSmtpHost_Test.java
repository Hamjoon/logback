package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.util.OptionHelper;
import jakarta.mail.Session;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Collections;
import java.util.Map;
import ch.qos.logback.core.LayoutBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setSmtpHost_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout – not used in this test.
            return new PatternLayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return toPattern;
                }

                /**
                 * {@link PatternLayoutBase} requires this method. For the test we can
                 * simply return an empty map because no conversion rules are needed.
                 */
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }
            };
        }

        @Override
        protected Layout<String> makeSubjectLayout(String subjectStr) {
            // Use LayoutBase which already implements ContextAware methods.
            return new LayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return subjectStr;
                }
            };
        }

        @Override
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // no‑op for test
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // Initialise any default fields that the base class expects.
        // The base class does not require a Session for the setter test.
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        appender = null;
    }

    /**
     * Supplies the test data for {@link #setSmtpHost_ShouldStoreProvidedHost(String, String)}.
     *
     * The data mirrors the JSON cases: normal, empty, null, and long string.
     */
    private static Stream<Arguments> provideSmtpHostValues() {
        String longHost = "a-very-long-hostname-that-exceeds-normal-length-limits.example.org";
        return Stream.of(Arguments.of("mail.example.com", "mail.example.com"), Arguments.of("", ""), Arguments.of(null, null), Arguments.of(longHost, longHost));
    }

    @Test
    void setSmtpHost_ShouldStoreProvidedHost() {
        // GIVEN
        String expectedHost = "mail.example.com";
        // WHEN
        appender.setSmtpHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSmtpHost(), "SMTP host set via setSmtpHost should be returned by getSmtpHost");
        // The class also exposes getSMTPHost() which should delegate to the same field.
        assertEquals(expectedHost, appender.getSMTPHost(), "SMTP host set via setSmtpHost should be returned by getSMTPHost");
    }

    @Test
    void setSMTPHost_WrapperMethod_ShouldDelegateToSetSmtpHost() {
        // GIVEN
        String expectedHost = "smtp.wrapper.test";
        // WHEN
        // The original library provides a camel‑case wrapper that forwards to setSmtpHost.
        // It is public, so we can invoke it directly.
        appender.setSMTPHost(expectedHost);
        // THEN
        assertEquals(expectedHost, appender.getSmtpHost(), "setSMTPHost should delegate to setSmtpHost and store the host");
        assertEquals(expectedHost, appender.getSMTPHost(), "Both getters must reflect the value set via the wrapper method");
    }

    @Test
    void setSmtpHost_SecondCallShouldOverwriteFirst() {
        // GIVEN first value
        appender.setSmtpHost("first.example.com");
        assertEquals("first.example.com", appender.getSmtpHost(), "Pre‑condition: first value must be stored correctly");
        // WHEN second value is set
        appender.setSmtpHost("second.example.com");
        // THEN the second value overwrites the first
        assertEquals("second.example.com", appender.getSmtpHost(), "Second call to setSmtpHost should replace the previous value");
        assertEquals("second.example.com", appender.getSMTPHost(), "getSMTPHost must reflect the overwritten value as well");
    }
}
