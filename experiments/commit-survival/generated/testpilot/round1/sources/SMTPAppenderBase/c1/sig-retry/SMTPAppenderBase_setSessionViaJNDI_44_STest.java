package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSessionViaJNDI_44_STest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String getSubject(Object event) {
            return null;
        }

        @Override
        protected String getBody(Object event) {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test we do not need a real Layout implementation.
            return null;
        }

        @Override
        public void start() {
            // No‑op for this test
        }

        @Override
        public void stop() {
            // No‑op for this test
        }
    }

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Set to true and verify the private field reflects the change
        appender.setSessionViaJNDI(true);
        Field f = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        f.setAccessible(true);
        assertTrue("sessionViaJNDI should be true after setSessionViaJNDI(true)",
                (Boolean) f.get(appender));

        // Set to false and verify again
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setSessionViaJNDI(false)",
                (Boolean) f.get(appender));
    }
}
