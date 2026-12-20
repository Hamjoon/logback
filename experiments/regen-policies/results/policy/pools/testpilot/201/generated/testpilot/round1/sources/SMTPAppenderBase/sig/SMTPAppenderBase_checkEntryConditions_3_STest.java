package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 *
 * The test creates a minimal concrete subclass of {@link SMTPAppenderBase}
 * (the class is abstract) and verifies that the method returns {@code true}
 * when all mandatory properties are supplied and {@code false} when any of
 * them is missing.
 */
public class SMTPAppenderBase_checkEntryConditions_3_STest {

    @Test
    public void testCheckEntryConditions() {
        // -----------------------------------------------------------------
        // Helper: a tiny concrete implementation of the abstract class.
        // -----------------------------------------------------------------
        class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {
            @Override
            protected void append(ILoggingEvent eventObject) {
                // no‑op for the test
            }

            @Override
            protected String makeSubject(ILoggingEvent eventObject) {
                return "test-subject";
            }
        }

        // -----------------------------------------------------------------
        // 1. All required properties are set → should succeed.
        // -----------------------------------------------------------------
        TestSMTPAppender okAppender = new TestSMTPAppender();
        okAppender.setName("OK");
        okAppender.setSMTPHost("localhost");
        okAppender.setFrom("from@example.com");
        okAppender.setTo("to@example.com");
        @SuppressWarnings("unchecked")
        Layout<ILoggingEvent> layout = Mockito.mock(Layout.class);
        okAppender.setLayout(layout);
        // (evaluator, cyclic buffer, etc. are optional for this check)

        assertTrue("checkEntryConditions should return true when everything is configured",
                okAppender.checkEntryConditions());

        // -----------------------------------------------------------------
        // 2. Missing SMTP host → should fail.
        // -----------------------------------------------------------------
        TestSMTPAppender noHost = new TestSMTPAppender();
        noHost.setName("NO_HOST");
        // noHost.setSMTPHost(...);   // deliberately omitted
        noHost.setFrom("from@example.com");
        noHost.setTo("to@example.com");
        noHost.setLayout(layout);

        assertFalse("checkEntryConditions must fail when SMTP host is not set",
                noHost.checkEntryConditions());

        // -----------------------------------------------------------------
        // 3. Missing 'from' address → should fail.
        // -----------------------------------------------------------------
        TestSMTPAppender noFrom = new TestSMTPAppender();
        noFrom.setName("NO_FROM");
        noFrom.setSMTPHost("localhost");
        // noFrom.setFrom(...);       // deliberately omitted
        noFrom.setTo("to@example.com");
        noFrom.setLayout(layout);

        assertFalse("checkEntryConditions must fail when 'from' address is not set",
                noFrom.checkEntryConditions());

        // -----------------------------------------------------------------
        // 4. Missing 'to' address → should fail.
        // -----------------------------------------------------------------
        TestSMTPAppender noTo = new TestSMTPAppender();
        noTo.setName("NO_TO");
        noTo.setSMTPHost("localhost");
        noTo.setFrom("from@example.com");
        // noTo.setTo(...);           // deliberately omitted
        noTo.setLayout(layout);

        assertFalse("checkEntryConditions must fail when 'to' address is not set",
                noTo.checkEntryConditions());

        // -----------------------------------------------------------------
        // 5. Missing layout → should fail.
        // -----------------------------------------------------------------
        TestSMTPAppender noLayout = new TestSMTPAppender();
        noLayout.setName("NO_LAYOUT");
        noLayout.setSMTPHost("localhost");
        noLayout.setFrom("from@example.com");
        noLayout.setTo("to@example.com");
        // noLayout.setLayout(...);   // deliberately omitted

        assertFalse("checkEntryConditions must fail when layout is not set",
                noLayout.checkEntryConditions());

        // -----------------------------------------------------------------
        // Optional sanity check: the error messages are recorded in the
        // StatusManager of the failing appenders.
        // -----------------------------------------------------------------
        StatusManager sm = noHost.getStatusManager();
        boolean hasHostError = sm.getCopyOfStatusList().stream()
                .anyMatch(s -> s.getMessage().contains("No SMTP host"));
        assertTrue("Missing host should have produced an error status", hasHostError);
    }
}
