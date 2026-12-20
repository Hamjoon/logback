package ch.qos.logback.core;

import ch.qos.logback.core.UnsynchronizedAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class UnsynchronizedAppenderBase_toString_7_SBTest {

    // Simple concrete implementation of the abstract UnsynchronizedAppenderBase
    private static class MyAppender extends UnsynchronizedAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing
        }
    }

    @Test
    public void testToString() {
        MyAppender appender = new MyAppender();

        // When name is not set, it should be "null"
        String defaultString = appender.toString();
        assertEquals(appender.getClass().getName() + "[null]", defaultString);

        // After setting a name, the string should reflect it
        appender.setName("myAppender");
        String namedString = appender.toString();
        assertEquals(appender.getClass().getName() + "[myAppender]", namedString);
    }
}
