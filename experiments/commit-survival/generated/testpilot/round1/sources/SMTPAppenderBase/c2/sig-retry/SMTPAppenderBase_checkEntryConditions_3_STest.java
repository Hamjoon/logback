package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.classic.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 *
 * The test verifies that the method returns {@code false} when mandatory
 * configuration properties are missing and {@code true} once all required
 * properties have been supplied.
 */
public class SMTPAppenderBase_checkEntryConditions_3_STest {

    @Test
    public void testCheckEntryConditions() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – not needed for this test.
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple implementation sufficient for the test.
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                // The context is required for PatternLayout.start()
                pl.setContext(getContext());
                pl.start();
                return pl;
            }
        };

        // 1️⃣  No configuration – the entry‑condition check must fail.
        assertFalse("checkEntryConditions should be false when required fields are missing",
                appender.checkEntryConditions());

        // 2️⃣  Populate all mandatory properties.
        appender.setSMTPHost("localhost");
        appender.setFrom("sender@example.com");
        appender.addTo("recipient@example.com");   // use addTo, not setTo
        appender.setSubject("Test mail");

        // Mock a Layout – only the content‑type is queried by the appender.
        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        Mockito.when(layout.getContentType()).thenReturn("text/plain");
        appender.setLayout(layout);

        // Mock an EventEvaluator – the appender only checks for non‑null.
        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        appender.setEvaluator(evaluator);

        // 3️⃣  With all required fields set, the check must succeed.
        assertTrue("checkEntryConditions should be true after all required fields are set",
                appender.checkEntryConditions());
    }
}
