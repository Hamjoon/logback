package ch.qos.logback.core.net;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import javax.mail.MessagingException;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setCharsetEncoding_45_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setCharsetEncoding} method.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) throws MessagingException {
            // No‑op for testing purposes.
        }

        @Override
        protected String makeSubject(Object eventObject) {
            // Simple deterministic subject for the abstract contract.
            return "test-subject";
        }
    }

    @Test
    public void testSetCharsetEncoding() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default charset encoding is the one defined by CoreConstants.
        assertEquals("Default charset should be UTF-8",
                CoreConstants.UTF_8, appender.charsetEncoding);

        // Change the charset encoding to a different, valid value.
        String newEncoding = "ISO-8859-1";
        appender.setCharsetEncoding(newEncoding);

        // The protected field should now reflect the new value.
        assertEquals("Charset encoding should be updated to the supplied value",
                newEncoding, appender.charsetEncoding);
    }
}
