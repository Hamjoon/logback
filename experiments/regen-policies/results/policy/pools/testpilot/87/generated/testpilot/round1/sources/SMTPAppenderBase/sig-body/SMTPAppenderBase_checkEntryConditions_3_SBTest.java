package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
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
        protected String getSubject(Object event) {
            return null;
        }

        @Override
        protected String getFrom() {
            return null;
        }

        @Override
        protected String[] getTo() {
            return new String[0];
        }

        @Override
        protected String[] getCc() {
            return new String[0];
        }

        @Override
        protected String[] getBcc() {
            return new String[0];
        }

        @Override
        protected String getReplyTo() {
            return null;
        }

        @Override
        protected String getSubjectStr() {
            return null;
        }

        @Override
        protected String getSMTPHost() {
            return null;
        }

        @Override
        protected int getSMTPPort() {
            return 0;
        }

        @Override
        protected String getUsername() {
            return null;
        }

        @Override
        protected String getPassword() {
            return null;
        }

        @Override
        protected boolean getSSL() {
            return false;
        }

        @Override
        protected boolean getSTARTTLS() {
            return false;
        }
    }
}
