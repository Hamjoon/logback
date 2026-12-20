package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 * The test covers all branches of the method:
 * <ul>
 *   <li>appender not started</li>
 *   <li>event evaluator not set</li>
 *   <li>layout not set</li>
 *   <li>all required fields set (successful case)</li>
 * </ul>
 */
public class SMTPAppenderBase_checkEntryConditions_3_SBDTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * provides no‑op implementations for the abstract methods. This allows us
     * to exercise {@code checkEntryConditions()} without dealing with the
     * actual SMTP sending logic.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        protected void startInternal() {
            // no‑op
        }

        @Override
        protected void stopInternal() {
            // no‑op
        }

        @Override
        protected void sendBuffer() {
            // no‑op
        }
    }

    @Test
    public void testCheckEntryConditions() {
        // -----------------------------------------------------------------
        // 1. Not started – both evaluator and layout are present.
        // -----------------------------------------------------------------
        TestSMTPAppender appender = new TestSMTPAppender();

        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);

        // set required fields but do NOT start the appender
        appender.setEvaluator(evaluator);
        appender.setLayout(layout);
        assertFalse("Appender should not be started", appender.isStarted());
        assertFalse("checkEntryConditions() must return false when not started",
                appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 2. Started but evaluator is missing.
        // -----------------------------------------------------------------
        appender.start(); // now started = true
        assertTrue("Appender should be started", appender.isStarted());

        appender.setEvaluator(null); // remove evaluator
        appender.setLayout(layout);   // layout is still present
        assertFalse("checkEntryConditions() must return false when evaluator is null",
                appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 3. Started, evaluator present, but layout is missing.
        // -----------------------------------------------------------------
        appender.setEvaluator(evaluator); // restore evaluator
        appender.setLayout(null);          // remove layout
        assertFalse("checkEntryConditions() must return false when layout is null",
                appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 4. All required fields are set – should succeed.
        // -----------------------------------------------------------------
        appender.setLayout(layout); // both evaluator and layout are now non‑null
        assertTrue("checkEntryConditions() must return true when all conditions are met",
                appender.checkEntryConditions());
    }
}
