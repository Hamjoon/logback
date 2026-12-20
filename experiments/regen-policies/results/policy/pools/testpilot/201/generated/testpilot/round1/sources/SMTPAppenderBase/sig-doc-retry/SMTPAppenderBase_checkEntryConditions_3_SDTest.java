package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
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

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and invoke the real {@code checkEntryConditions()} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override protected String getSubject() { return "test-subject"; }
        @Override protected String getFrom() { return "sender@example.com"; }
        @Override protected String getSMTPHost() { return "localhost"; }
        @Override protected int getSMTPPort() { return 25; }
        @Override protected String getUsername() { return null; }
        @Override protected String getPassword() { return null; }
        @Override protected boolean getSSL() { return false; }
        @Override protected boolean getSTARTTLS() { return false; }
        @Override protected String getSMTPProtocol() { return null; }
    }

    @Test
    public void testCheckEntryConditions() {
        // Create a spy of the concrete test appender so that we can verify
        // interactions with the protected addError method.
        TestSMTPAppender realAppender = new TestSMTPAppender();
        TestSMTPAppender appender = Mockito.spy(realAppender);

        // Basic mandatory configuration – name, evaluator and recipient address.
        appender.setName("SMTPTest");
        appender.setEvaluator(Mockito.mock(EventEvaluator.class));

        // The base class stores the recipient address in a protected field called "to".
        // There is no public setter in the version we are compiling against, so we set
        // the field via reflection.
        try {
            java.lang.reflect.Field toField = SMTPAppenderBase.class.getDeclaredField("to");
            toField.setAccessible(true);
            toField.set(appender, "receiver@example.com");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // --------------------------------------------------------------------
        // 1. Layout is NOT set – the method must return false and log an error.
        // --------------------------------------------------------------------
        appender.setLayout(null);
        assertFalse("checkEntryConditions should be false when layout is null",
                appender.checkEntryConditions());

        // Verify that an appropriate error message was added.
        Mockito.verify(appender).addError(Mockito.argThat(
                msg -> msg != null && msg.contains("No layout")));

        // --------------------------------------------------------------------
        // 2. All required fields are present – the method must return true.
        // --------------------------------------------------------------------
        Layout<Object> dummyLayout = new Layout<Object>() {
            @Override public String doLayout(Object event) { return ""; }
            @Override public String getContentType() { return "text/plain"; }
            @Override public String getFileHeader() { return null; }
            @Override public String getFileFooter() { return null; }
        };
        appender.setLayout(dummyLayout);

        // Now the check should succeed.
        assertTrue("checkEntryConditions should be true when layout and other required fields are set",
                appender.checkEntryConditions());
    }
}
