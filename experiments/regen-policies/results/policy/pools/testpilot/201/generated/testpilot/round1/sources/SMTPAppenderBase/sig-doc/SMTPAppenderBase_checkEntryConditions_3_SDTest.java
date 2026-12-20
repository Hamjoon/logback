package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * Tests for {@link SMTPAppenderBase#checkEntryConditions()}.
 */
public class SMTPAppenderBase_checkEntryConditions_3_SDTest {

    @Test
    public void testCheckEntryConditions() {
        // Create a real‑method mock of the abstract class.  All concrete methods (including
        // checkEntryConditions) will be executed, while abstract methods are stubbed.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Basic mandatory configuration – name, evaluator and recipient address.
        appender.setName("SMTPTest");
        appender.setEvaluator(Mockito.mock(EventEvaluator.class));
        appender.setTo("receiver@example.com");

        // --------------------------------------------------------------------
        // 1. Layout is NOT set – the method must return false and log an error.
        // --------------------------------------------------------------------
        appender.setLayout(null);
        assertFalse("checkEntryConditions should be false when layout is null", appender.checkEntryConditions());

        // Verify that an appropriate error message was added.
        Mockito.verify(appender).addError(Mockito.argThat(msg -> msg != null && msg.contains("No layout")));

        // --------------------------------------------------------------------
        // 2. All required fields are present – the method must return true.
        // --------------------------------------------------------------------
        Layout<Object> dummyLayout = new Layout<Object>() {
            @Override public String doLayout(Object event) { return ""; }
            @Override public String getContentType() { return CoreConstants.CONTENT_TYPE_PLAIN; }
            @Override public String getHeader() { return null; }
            @Override public String getFooter() { return null; }
        };
        appender.setLayout(dummyLayout);

        // Now the check should succeed.
        assertTrue("checkEntryConditions should be true when layout and other required fields are set",
                appender.checkEntryConditions());
    }
}
