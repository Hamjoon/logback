package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSSL(boolean)}.
 */
public class SMTPAppenderBase_setSSL_34_SBTest {

    /**
     * Verifies that {@code setSSL(boolean)} correctly updates the internal {@code ssl}
     * flag of {@link SMTPAppenderBase}. The test uses reflection to read the private
     * field because the class does not expose a public getter.
     */
    @Test
    public void testSetSSL() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeSubjectLayout(String pattern) {
                // not needed for this test
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // not needed for this test
                return null;
            }
        };

        // Initially the SSL flag should be false (default value).
        assertFalse("SSL should be false by default", getSSLFlag(appender));

        // Enable SSL and verify the flag changes to true.
        appender.setSSL(true);
        assertTrue("SSL should be true after setSSL(true)", getSSLFlag(appender));

        // Disable SSL again and verify the flag reverts to false.
        appender.setSSL(false);
        assertFalse("SSL should be false after setSSL(false)", getSSLFlag(appender));
    }

    /**
     * Retrieves the value of the private {@code ssl} field from the given
     * {@link SMTPAppenderBase} instance via reflection.
     *
     * @param appender the instance to inspect
     * @return the current value of the {@code ssl} flag
     * @throws Exception if reflection fails
     */
    private static boolean getSSLFlag(SMTPAppenderBase<?> appender) throws Exception {
        Field sslField = SMTPAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        return sslField.getBoolean(appender);
    }
}
