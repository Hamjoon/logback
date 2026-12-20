package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link SMTPAppenderBase#getSmtpHost()}.
 */
public class SMTPAppenderBase_getSmtpHost_16_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that satisfies all
     * abstract methods. The implementations are not used by this test, so they simply
     * return {@code null}.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        @Override
        protected PatternLayout makeToPatternLayout() {
            return null;
        }

        @Override
        protected PatternLayout makeCcPatternLayout() {
            return null;
        }

        @Override
        protected PatternLayout makeBccPatternLayout() {
            return null;
        }

        @Override
        protected PatternLayout makeFromPatternLayout() {
            return null;
        }

        @Override
        protected PatternLayout makeReplyToPatternLayout() {
            return null;
        }
    }

    @Test
    public void testGetSmtpHost() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<Object> appender = new MinimalSMTPAppender();

        String expectedHost = "smtp.example.com";

        // Try to use the public setter if it exists; otherwise set the field directly.
        try {
            Method setter = appender.getClass().getMethod("setSMTPHost", String.class);
            setter.invoke(appender, expectedHost);
        } catch (NoSuchMethodException nsme) {
            // Fallback: access the private field directly.
            Field hostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
            hostField.setAccessible(true);
            hostField.set(appender, expectedHost);
        }

        // Verify that the getter returns the value we set.
        assertEquals(
                "The SMTP host returned by getSmtpHost() should match the value set earlier.",
                expectedHost,
                appender.getSmtpHost()
        );
    }
}
