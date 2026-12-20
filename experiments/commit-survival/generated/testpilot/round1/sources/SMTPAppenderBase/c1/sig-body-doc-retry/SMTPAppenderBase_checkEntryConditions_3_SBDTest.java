package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_SBDTest {

    /**
     * Verifies the three failure conditions (not started, missing evaluator,
     * missing layout) and the successful case where all required components are
     * present.
     */
    @Test
    public void testCheckEntryConditions() {
        // --------------------------------------------------------------------
        // 1. Create a concrete test appender that records the last error message.
        // --------------------------------------------------------------------
        class TestSMTPAppender extends SMTPAppenderBase<Object> {
            String lastError;

            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for the test
            }

            @Override
            protected void fillBuffer(Object eventObject) {
                // no‑op for the test
            }

            @Override
            public void addError(String msg) {
                this.lastError = msg;
                super.addError(msg);
            }

            /**
             * The abstract method from {@link SMTPAppenderBase} that creates a
             * {@link Layout} from a pattern string. For the purpose of this test
             * we return a minimal {@link LayoutBase} implementation.
             */
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return new LayoutBase<Object>() {
                    @Override
                    public String doLayout(Object event) {
                        return "";
                    }
                };
            }
        }

        TestSMTPAppender appender = new TestSMTPAppender();
        appender.setName("TEST");

        // --------------------------------------------------------------------
        // 2. Scenario: appender not started → should fail with appropriate error.
        // --------------------------------------------------------------------
        assertFalse("checkEntryConditions must return false when not started",
                appender.checkEntryConditions());
        assertThat("Error message for non‑started appender",
                appender.lastError, containsString("Attempting to append to a non-started appender"));

        // --------------------------------------------------------------------
        // 3. Start the appender (now started == true) but leave evaluator & layout null.
        // --------------------------------------------------------------------
        appender.start(); // now started = true (default layout is created by makeNewToPatternLayout)
        assertFalse("checkEntryConditions must return false when evaluator is missing",
                appender.checkEntryConditions());
        assertThat("Error message for missing evaluator",
                appender.lastError, containsString("No EventEvaluator is set"));

        // --------------------------------------------------------------------
        // 4. Provide a mock evaluator, still no layout → should fail on layout.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(mockEvaluator);
        assertFalse("checkEntryConditions must return false when layout is missing",
                appender.checkEntryConditions());
        assertThat("Error message for missing layout",
                appender.lastError, containsString("No layout set for appender named"));

        // --------------------------------------------------------------------
        // 5. Provide a mock layout as well → all conditions satisfied → true.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);
        assertTrue("checkEntryConditions must return true when started, evaluator and layout are set",
                appender.checkEntryConditions());
        // No new error should have been recorded after the successful call.
        assertThat("No error should be recorded on success", appender.lastError, not(containsString("No layout")));
    }
}
