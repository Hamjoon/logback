package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import org.mockito.Mockito;

import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getAddress_5_SBTest {

    @Test
    public void testGetAddress() {
        // Create a concrete (anonymous) subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = Mockito.spy(new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op
            }

            @Override
            protected String makeSubject(CyclicBuffer<Object> cb) {
                return null;
            }
        });

        // ----- valid address -------------------------------------------------
        String valid = "test@example.com";
        InternetAddress validAddr = appender.getAddress(valid);
        assertNotNull("Address should be parsed successfully", validAddr);
        assertEquals("Parsed address does not match input", valid, validAddr.getAddress());

        // ----- invalid address ------------------------------------------------
        String invalid = "bad@@example..com";
        InternetAddress invalidAddr = appender.getAddress(invalid);
        assertNull("Invalid address should result in null", invalidAddr);

        // Verify that addError was called with the expected message and an AddressException
        Mockito.verify(appender).addError(
                Mockito.eq("Could not parse address [" + invalid + "]."),
                Mockito.isA(AddressException.class));
    }
}
