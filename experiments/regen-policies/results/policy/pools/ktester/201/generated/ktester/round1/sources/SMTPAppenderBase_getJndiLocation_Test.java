package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.spi.CyclicBufferTracker;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.util.JNDIUtil;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.Layout;
import java.util.Map;
import java.util.HashMap;
import ch.qos.logback.core.pattern.Converter;
import java.util.function.Supplier;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_getJndiLocation_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete subclass used for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for the test – we never invoke this path.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout; its behaviour is irrelevant for the test.
            return new PatternLayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return toPattern;
                }

                @Override
                public Map<String, String> getDefaultConverterMap() {
                    // Empty map – the test does not need any converters.
                    return new HashMap<>();
                }

                @Override
                public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                    // Empty map – the test does not need any converters.
                    return new HashMap<>();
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
            // No‑op – not needed for the getter test.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation.
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped in case a test triggers start().
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void defaultJndiLocation_isCoreConstant() {
        // When
        String actual = appender.getJndiLocation();
        // Then
        String expected = CoreConstants.JNDI_COMP_PREFIX + "/mail/Session";
        assertEquals(expected, actual, "The default JNDI location should match the constant defined by CoreConstants.");
    }

    @Test
    void setJndiLocation_returnsConfiguredValue() {
        // Given
        String customLocation = "java:comp/env/custom/MailSession";
        appender.setJndiLocation(customLocation);
        // When
        String actual = appender.getJndiLocation();
        // Then
        assertEquals(customLocation, actual, "After calling setJndiLocation, getJndiLocation should return the configured value.");
    }

    /**
     * Parameterized test that checks a variety of custom JNDI locations.
     *
     * <p>This ensures the getter does not perform any hidden transformation
     * and simply returns the value stored in the private field.</p>
     */
    @ParameterizedTest
    @ValueSource(strings = { // empty string edge case
    // empty string edge case
    // empty string edge case
    "java:comp/env/mail/Session", // empty string edge case
    "java:global/mail/Session", "ldap://example.com/mail/Session", "jndi:/custom/Session", "" })
    void setJndiLocation_multipleValues_areReturnedUnchanged(String customLocation) {
        // When
        appender.setJndiLocation(customLocation);
        String actual = appender.getJndiLocation();
        // Then
        assertEquals(customLocation, actual, () -> "Expected getJndiLocation() to return the exact value set: [" + customLocation + "]");
    }
}
