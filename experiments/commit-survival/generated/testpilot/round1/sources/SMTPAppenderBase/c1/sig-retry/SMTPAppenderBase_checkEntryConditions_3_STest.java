package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_STest {

    @Test
    public void testCheckEntryConditions() {
        // ---------- happy path: all required properties are set ----------
        SMTPAppenderBase<Object> happyAppender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String toPattern) {
                // The concrete implementation is not needed for this test;
                // return a simple mock Layout.
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = Mockito.mock(Layout.class);
                return mockLayout;
            }
        };
        happyAppender.setSMTPHost("localhost");
        happyAppender.setFrom("from@example.com");
        happyAppender.addTo("to@example.com");
        happyAppender.setSubject("Test subject");

        @SuppressWarnings("unchecked")
        Layout<Object> layout = Mockito.mock(Layout.class);
        happyAppender.setLayout(layout);

        @SuppressWarnings("unchecked")
        EventEvaluator<Object> evaluator = Mockito.mock(EventEvaluator.class);
        Mockito.when(evaluator.evaluate(Mockito.any())).thenReturn(true);
        happyAppender.setEvaluator(evaluator);

        assertTrue("checkEntryConditions should return true when all required fields are set",
                happyAppender.checkEntryConditions());

        // ---------- negative path: missing required 'from' address ----------
        SMTPAppenderBase<Object> missingFromAppender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String toPattern) {
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = Mockito.mock(Layout.class);
                return mockLayout;
            }
        };
        missingFromAppender.setSMTPHost("localhost");
        // deliberately do NOT set the 'from' address
        missingFromAppender.addTo("to@example.com");
        missingFromAppender.setSubject("Test subject");
        missingFromAppender.setLayout(layout);
        missingFromAppender.setEvaluator(evaluator);

        assertFalse("checkEntryConditions should return false when the 'from' address is missing",
                missingFromAppender.checkEntryConditions());

        // ---------- negative path: missing SMTP host ----------
        SMTPAppenderBase<Object> missingHostAppender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for test
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String toPattern) {
                @SuppressWarnings("unchecked")
                Layout<Object> mockLayout = Mockito.mock(Layout.class);
                return mockLayout;
            }
        };
        // deliberately do NOT set SMTP host
        missingHostAppender.setFrom("from@example.com");
        missingHostAppender.addTo("to@example.com");
        missingHostAppender.setSubject("Test subject");
        missingHostAppender.setLayout(layout);
        missingHostAppender.setEvaluator(evaluator);

        assertFalse("checkEntryConditions should return false when the SMTP host is missing",
                missingHostAppender.checkEntryConditions());
    }
}
