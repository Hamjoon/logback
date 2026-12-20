package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setFrom_11_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        @Override
        public void setLayout(Layout<Object> layout) {
            // no‑op
        }

        @Override
        public void setEvaluator(EventEvaluator<Object> evaluator) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // The abstract methods that SMTPAppenderBase requires subclasses to
        // implement. For the purpose of this test they can simply return null.
        // -----------------------------------------------------------------
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewSubjectPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetFrom() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the protected 'from' field via reflection
        Field fromField = SMTPAppenderBase.class.getDeclaredField("from");
        fromField.setAccessible(true);

        // 1. Normal non‑null value
        String address = "test@example.com";
        appender.setFrom(address);
        assertEquals("The 'from' field should be set to the supplied address",
                address, fromField.get(appender));

        // 2. Null value should result in a null field
        appender.setFrom(null);
        assertNull("The 'from' field should be null after setting null", fromField.get(appender));
    }
}
