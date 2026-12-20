package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setJndiLocation_42_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and test the {@code setJndiLocation} method.
     */
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op for the test
        }

        @Override
        public void start() {
            // No‑op for the test
        }

        @Override
        public void stop() {
            // No‑op for the test
        }

        /**
         * The abstract method required by {@link SMTPAppenderBase}.  For the
         * purpose of this test we can return a simple {@link PatternLayout}
         * instance; the layout is never used by the test itself.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetJndiLocation() throws Exception {
        DummySMTPAppender appender = new DummySMTPAppender();

        // Access the private field that stores the JNDI location.
        Field jndiField = SMTPAppenderBase.class.getDeclaredField("jndiLocation");
        jndiField.setAccessible(true);

        // 1. Verify the default value (as defined in the source code).
        String defaultLocation = (String) jndiField.get(appender);
        assertEquals("java:comp/env/mail/Session", defaultLocation);

        // 2. Set a custom location and verify it is stored.
        String customLocation = "java:global/mail/CustomSession";
        appender.setJndiLocation(customLocation);
        assertEquals(customLocation, jndiField.get(appender));

        // 3. Set the location to null (or empty) and verify it becomes null.
        appender.setJndiLocation(null);
        assertNull(jndiField.get(appender));

        // 4. Empty string should also be treated as null according to the implementation.
        appender.setJndiLocation("");
        assertNull(jndiField.get(appender));
    }
}
