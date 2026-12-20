package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSSL_34_STest {

    // Minimal concrete subclass to allow instantiation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // Not needed for this test
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testSetSSL() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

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
