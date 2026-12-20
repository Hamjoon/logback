package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSSL_34_SBTest {

    @Test
    public void testSetSSL() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public Layout<Object> getLayout() { return null; }

            @Override
            public void setLayout(Layout<Object> layout) { }

            @Override
            public Layout<Object> getSubjectLayout() { return null; }

            @Override
            public void setSubjectLayout(Layout<Object> layout) { }

            @Override
            public EventEvaluator<Object> getEvaluator() { return null; }

            @Override
            public void setEvaluator(EventEvaluator<Object> evaluator) { }

            @Override
            protected void append(Object eventObject) { }
        };

        // Access the private 'ssl' field via reflection
        Field sslField = SMTPAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);

        // Default value should be false
        assertFalse("SSL should be false by default", sslField.getBoolean(appender));

        // Set to true and verify
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", sslField.getBoolean(appender));

        // Set back to false and verify
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", sslField.getBoolean(appender));
    }
}
