package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.LayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and inspect the {@code asynchronousSending} flag.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        public void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing
        }

        @Override
        public String getSubject(Object event) {
            return "test-subject";
        }

        /**
         * Required abstract method from {@link SMTPAppenderBase}. For the purpose
         * of this test we can return a dummy layout that does nothing.
         */
        @Override
        protected LayoutBase<Object> makeNewToPatternLayout(String pattern) {
            return new LayoutBase<Object>() {
                @Override
                public String doLayout(Object event) {
                    return "";
                }
            };
        }
    }

    @Test
    public void testSetAsynchronousSending() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the private/protected field via reflection
        java.lang.reflect.Field asyncField = SMTPAppenderBase.class
                .getDeclaredField("asynchronousSending");
        asyncField.setAccessible(true);

        // Default value should be false
        assertFalse("Default asynchronousSending should be false",
                (Boolean) asyncField.get(appender));

        // Set to true and verify
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting true",
                (Boolean) asyncField.get(appender));

        // Set back to false and verify
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting false",
                (Boolean) asyncField.get(appender));
    }
}
