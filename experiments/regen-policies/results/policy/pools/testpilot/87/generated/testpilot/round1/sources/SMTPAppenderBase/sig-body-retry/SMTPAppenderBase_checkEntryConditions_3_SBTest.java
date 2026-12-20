package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_SBTest {

    /**
     * Verifies the three failure conditions (not started, missing evaluator,
     * missing layout) and the successful case of {@code checkEntryConditions()}.
     */
    @Test
    public void testCheckEntryConditions() {
        // -----------------------------------------------------------------
        // 1. Appender not started – should fail immediately.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("TEST");
        assertFalse("Appender not started – expected false", appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 2. Start the appender – now the first two checks become relevant.
        // -----------------------------------------------------------------
        appender.start();
        // evaluator is still null → failure
        assertFalse("Missing EventEvaluator – expected false", appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 3. Provide an EventEvaluator but no Layout – still fails.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(evaluator);
        assertFalse("Missing Layout – expected false", appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 4. Provide a Layout – all conditions satisfied, should succeed.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        appender.setLayout(layout);
        assertTrue("All conditions satisfied – expected true", appender.checkEntryConditions());
    }

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * All abstract methods are stubbed with harmless defaults.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject(Object event) {
            return null;
        }

        @Override
        public String getFrom() {
            return null;
        }

        @Override
        public String[] getTo() {
            return new String[0];
        }

        @Override
        public String[] getCc() {
            return new String[0];
        }

        @Override
        public String[] getBcc() {
            return new String[0];
        }

        @Override
        public String getReplyTo() {
            return null;
        }

        @Override
        public String getSubjectStr() {
            return null;
        }

        @Override
        public String getSMTPHost() {
            return null;
        }

        @Override
        public int getSMTPPort() {
            return 0;
        }

        @Override
        public String getUsername() {
            return null;
        }

        @Override
        public String getPassword() {
            return null;
        }

        @Override
        public boolean getSSL() {
            return false;
        }

        @Override
        public boolean getSTARTTLS() {
            return false;
        }

        /**
         * The original {@code SMTPAppenderBase} declares this method as abstract.
         * For the purpose of this test a simple {@code null} implementation is sufficient.
         */
        @Override
        public PatternLayout makeNewToPatternLayout(String pattern) {
            // Returning {@code null} is acceptable here because the test never
            // invokes the method.  A real implementation would create and start
            // a {@link PatternLayout} based on the supplied pattern.
            return null;
        }
    }
}
