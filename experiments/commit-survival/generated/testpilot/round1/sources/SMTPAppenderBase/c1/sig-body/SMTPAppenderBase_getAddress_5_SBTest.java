package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.mail.internet.AddressException;
import java.mail.internet.InternetAddress;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getAddress_5_SBTest {

    // Minimal concrete subclass of the abstract SMTPAppenderBase
    private static class DummySMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // no‑op
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @Test
    public void testGetAddress() {
        // Create a spy so we can verify that addError is invoked for bad input
        DummySMTPAppender appender = Mockito.spy(new DummySMTPAppender());

        // ---- valid address -------------------------------------------------
        String good = "test@example.com";
        InternetAddress goodAddr = appender.getAddress(good);
        assertNotNull("Valid address should not return null", goodAddr);
        assertEquals("Returned address should match input", good, goodAddr.getAddress());

        // ---- invalid address ------------------------------------------------
        String bad = "invalid@@example.com";
        InternetAddress badAddr = appender.getAddress(bad);
        assertNull("Invalid address should return null", badAddr);

        // Verify that addError was called with the expected message and exception
        Mockito.verify(appender).addError(
                Mockito.eq("Could not parse address [" + bad + "]."),
                Mockito.any(AddressException.class));
    }
}
