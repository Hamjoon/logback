package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_SBDTest {

    /**
     * Verifies the three distinct failure conditions (not started, missing
     * EventEvaluator, missing Layout) and the successful case where all
     * prerequisites are satisfied.
     */
    @Test
    public void testCheckEntryConditions() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a minimal concrete subclass of the abstract
        //    SMTPAppenderBase so that we can instantiate it.
        // -----------------------------------------------------------------
        class TestSMTPAppender extends SMTPAppenderBase<Object> {
            @Override
            protected Layout<Object> getSubjectLayout() {
                return null;
            }

            @Override
            protected Layout<Object> getBodyLayout() {
                return null;
            }

            // The abstract method introduced in newer Logback versions.
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // For the purpose of this test we do not need a real layout.
                return null;
            }
        }

        TestSMTPAppender appender = new TestSMTPAppender();

        // -----------------------------------------------------------------
        // Helper to flip the protected 'started' flag via reflection.
        // -----------------------------------------------------------------
        java.lang.reflect.Field startedField = AppenderBase.class
                .getDeclaredField("started");
        startedField.setAccessible(true);

        // -----------------------------------------------------------------
        // 2. Scenario: appender not started → should return false.
        // -----------------------------------------------------------------
        startedField.set(appender, false);
        assertFalse("Appender not started should fail", appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 3. Scenario: started but EventEvaluator missing → false.
        // -----------------------------------------------------------------
        startedField.set(appender, true);
        // ensure evaluator is null
        appender.setEvaluator(null);
        assertFalse("Missing EventEvaluator should fail", appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 4. Scenario: started, evaluator present, but Layout missing → false.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> mockEvaluator = Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(mockEvaluator);
        // layout still null
        assertFalse("Missing Layout should fail", appender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 5. Scenario: all required components present → true.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Layout<Object> mockLayout = (Layout<Object>) Mockito.mock(Layout.class);
        appender.setLayout(mockLayout);
        assertTrue("All conditions satisfied should succeed", appender.checkEntryConditions());
    }
}
