package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setSmtpHost(String)}.
 */
public class SMTPAppenderBase_setSmtpHost_14_SDTest {

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} so that we can
     * instantiate it. The only abstract methods that need to be implemented are
     * {@link #getLayout()}, {@link #setLayout(Layout)} and
     * {@link #makeNewToPatternLayout(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        private Layout<Object> layout;

        @Override
        public Layout<Object> getLayout() {
            return layout;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            this.layout = layout;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test the concrete layout is irrelevant.
            // Returning null is acceptable because the test never uses it.
            return null;
        }
    }

    @Test
    public void testSetSmtpHost() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. Set a non‑null host and verify the internal field is updated.
        String host = "smtp.example.org";
        appender.setSmtpHost(host);
        assertFieldEquals(appender, "smtpHost", host);

        // 2. Set a null host and verify the internal field becomes null.
        appender.setSmtpHost(null);
        assertFieldEquals(appender, "smtpHost", null);
    }

    /**
     * Helper that uses reflection to read the protected {@code smtpHost} field
     * from {@link SMTPAppenderBase} and asserts that it matches the expected value.
     */
    private static void assertFieldEquals(SMTPAppenderBase<?> appender,
                                          String fieldName,
                                          Object expected) {
        try {
            Field field = SMTPAppenderBase.class.getDeclaredField(fieldName);
            field.setAccessible(true);
            Object actual = field.get(appender);
            assertEquals("Field '" + fieldName + "' does not match", expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access field '" + fieldName + "': " + e);
        }
    }
}
