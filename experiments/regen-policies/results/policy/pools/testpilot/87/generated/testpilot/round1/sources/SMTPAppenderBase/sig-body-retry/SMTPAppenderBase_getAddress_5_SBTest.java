package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getAddress_5_SBTest {

    @Test
    public void testGetAddress() throws Exception {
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

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // no‑op implementation for the abstract method
                return null;
            }
        });

        // ----- valid address -------------------------------------------------
        String valid = "test@example.com";
        Object validAddr = appender.getAddress(valid);
        assertNotNull("Address should be parsed successfully", validAddr);

        // Use reflection to call InternetAddress#getAddress()
        Method getAddressMethod = validAddr.getClass().getMethod("getAddress");
        String parsedAddress = (String) getAddressMethod.invoke(validAddr);
        assertEquals("Parsed address does not match input", valid, parsedAddress);

        // ----- invalid address ------------------------------------------------
        String invalid = "bad@@example..com";
        Object invalidAddr = appender.getAddress(invalid);
        assertNull("Invalid address should result in null", invalidAddr);

        // Verify that addError was called with the expected message and a Throwable
        Mockito.verify(appender).addError(
                Mockito.eq("Could not parse address [" + invalid + "]."),
                Mockito.isA(Throwable.class));
    }
}
