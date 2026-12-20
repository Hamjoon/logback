package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.Layout;

/**
 * Test for the {@code getPassword()} / {@code setPassword()} methods of
 * {@link SMTPAppenderBase}. The abstract class requires an implementation of
 * {@code makeNewToPatternLayout(String)}; a minimal stub is provided.
 */
public class SMTPAppenderBase_getPassword_38_SBTest {

    /** Minimal concrete subclass of the abstract {@code SMTPAppenderBase}. */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be instantiable for the getter/setter test.
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // For the purpose of this test a null layout is sufficient.
            return null;
        }
    }

    @Test
    public void testGetPassword() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // 1. By default the password should be null.
        assertNull("Password should be null before it is set", appender.getPassword());

        // 2. After setting a non‑null password, the getter must return the same value.
        String expected = "s3cr3tP@ssw0rd";
        appender.setPassword(expected);
        assertEquals("Getter should return the password that was set", expected, appender.getPassword());

        // 3. Setting the password back to null should be reflected by the getter.
        appender.setPassword(null);
        assertNull("Password should be null after being set to null", appender.getPassword());
    }
}
