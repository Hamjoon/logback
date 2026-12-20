package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_STest {

    // Minimal concrete subclass to allow instantiation of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject() {
            return null;
        }

        @Override
        public Layout<Object> getLayout() {
            return null;
        }

        @Override
        public EventEvaluator<Object> getEvaluator() {
            return null;
        }

        // The abstract method that the base class requires
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetAsynchronousSending() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Access the private field that stores the flag
        Field asyncField = SMTPAppenderBase.class.getDeclaredField("asynchronousSending");
        asyncField.setAccessible(true);

        // Default value should be false
        assertFalse("Default asynchronousSending should be false", asyncField.getBoolean(appender));

        // Set to true and verify
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setter", asyncField.getBoolean(appender));

        // Set back to false and verify
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setter", asyncField.getBoolean(appender));
    }
}
