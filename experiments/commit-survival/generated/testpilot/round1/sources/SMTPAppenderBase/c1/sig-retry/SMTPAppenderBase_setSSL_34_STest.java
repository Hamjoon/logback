package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSSL(boolean)}.
 */
public class SMTPAppenderBase_setSSL_34_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and inspect its internal state.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            return new Layout<Object>() {
                @Override public String doLayout(Object event) { return ""; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
                @Override public String getContentType() { return "text/plain"; }
            };
        }

        @Override
        protected Layout<Object> makeLayout() {
            return new Layout<Object>() {
                @Override public String doLayout(Object event) { return ""; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
                @Override public String getContentType() { return "text/plain"; }
            };
        }

        /**
         * The abstract method introduced in newer Logback versions that creates a
         * layout from a pattern string. For the purpose of this test we can return
         * a very simple layout that ignores the pattern.
         */
        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return new Layout<Object>() {
                @Override public String doLayout(Object event) { return ""; }
                @Override public void start() {}
                @Override public void stop() {}
                @Override public boolean isStarted() { return true; }
                @Override public String getContentType() { return "text/plain"; }
            };
        }
    }

    /**
     * Verifies that {@code setSSL(true)} sets the internal {@code ssl} flag to
     * {@code true} and disables {@code starttls}. Also checks that calling
     * {@code setSSL(false)} clears the {@code ssl} flag without re‑enabling
     * {@code starttls}.
     */
    @Test
    public void testSetSSL() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // initial state – both flags should be false
        assertFalse((Boolean) getPrivateField(appender, "ssl"));
        assertFalse((Boolean) getPrivateField(appender, "starttls"));

        // enable SSL – ssl becomes true and starttls is forced to false
        appender.setSSL(true);
        assertTrue((Boolean) getPrivateField(appender, "ssl"));
        assertFalse((Boolean) getPrivateField(appender, "starttls"));

        // disable SSL – ssl becomes false, starttls stays false
        appender.setSSL(false);
        assertFalse((Boolean) getPrivateField(appender, "ssl"));
        assertFalse((Boolean) getPrivateField(appender, "starttls"));
    }

    /**
     * Utility to read a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
