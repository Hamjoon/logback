package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSessionViaJNDI_44_SBTest {

    /**
     * Minimal concrete implementation of the abstract {@link SMTPAppenderBase}
     * so that we can instantiate it in the test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    /**
     * Helper that reads the private {@code sessionViaJNDI} field via reflection.
     */
    private static boolean getSessionViaJNDI(SMTPAppenderBase<?> appender) throws Exception {
        Field f = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        f.setAccessible(true);
        return (Boolean) f.get(appender);
    }

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // default value should be false (as per Logback's source)
        assertFalse("Default sessionViaJNDI should be false", getSessionViaJNDI(appender));

        // set to true and verify
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting true", getSessionViaJNDI(appender));

        // set back to false and verify
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting false", getSessionViaJNDI(appender));
    }
}
