package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Test for {@link SMTPAppenderBase#setLocalhost(String)}.
 *
 * The original test failed because {@link SMTPAppenderBase} has an additional
 * abstract method {@code makeNewToPatternLayout(String)} that was not
 * implemented in the minimal concrete subclass used for the test.
 *
 * This fixed version provides a simple implementation of that method, allowing
 * the test to compile and run successfully.
 */
public class SMTPAppenderBase_setLocalhost_22_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke {@code setLocalhost(String)}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object eventObject) {
            return "test-subject";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op: we are only interested in the behaviour of setLocalhost().
        }

        /**
         * The original {@code SMTPAppenderBase} declares this method as abstract.
         * For the purpose of this test we can return a very simple {@link PatternLayout}
         * instance; the layout is never used by the test itself.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.start();          // ensure the layout is in a started state
            return layout;
        }
    }

    @Test
    public void testSetLocalhost() {
        // Preserve the original system property (if any) so the test does not
        // leave side‑effects for other tests or the environment.
        String original = System.getProperty("mail.smtp.localhost");
        try {
            TestSMTPAppender appender = new TestSMTPAppender();

            // Initially both the field and the system property should be null.
            assertNull("Initial localhost field should be null", appender.localhost);
            assertNull("Initial mail.smtp.localhost property should be null",
                    System.getProperty("mail.smtp.localhost"));

            // Set a non‑null localhost value.
            String host = "myhost.example.com";
            appender.setLocalhost(host);

            // Verify that the protected field is updated.
            assertEquals("localhost field should be set to the supplied value",
                    host, appender.localhost);
            // Verify that the corresponding system property is also set.
            assertEquals("System property mail.smtp.localhost should reflect the supplied value",
                    host, System.getProperty("mail.smtp.localhost"));

            // Set the value back to null and verify that both the field and the
            // system property are cleared.
            appender.setLocalhost(null);
            assertNull("localhost field should be cleared after setting null",
                    appender.localhost);
            assertNull("System property mail.smtp.localhost should be cleared after setting null",
                    System.getProperty("mail.smtp.localhost"));
        } finally {
            // Restore the original system property state.
            if (original != null) {
                System.setProperty("mail.smtp.localhost", original);
            } else {
                System.clearProperty("mail.smtp.localhost");
            }
        }
    }
}
