package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.mail.internet.AddressException;
import javax.mail.internet.InternetAddress;

/**
 * Tests for {@link SMTPAppenderBase#getAddress(String)}.
 */
public class SMTPAppenderBase_getAddress_5_SBTest {

    /**
     * A concrete subclass of {@link SMTPAppenderBase} that exposes the protected
     * {@code getAddress} method as {@code publicGetAddress}.
     *
     * The abstract methods required by {@link SMTPAppenderBase} are implemented
     * with dummy bodies because they are irrelevant for this test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected String makeSubject(Object eventObject) {
            return null; // not needed for this test
        }

        // The real SMTPAppenderBase declares this abstract method; a simple stub is enough.
        @Override
        protected ch.qos.logback.core.Layout<Object> makeNewToPatternLayout() {
            return null;
        }

        public InternetAddress publicGetAddress(String addressStr) {
            return super.getAddress(addressStr);
        }
    }

    @Test
    public void testGetAddress() {
        // Spy the appender so we can verify that addError is invoked for bad input
        TestSMTPAppender appender = Mockito.spy(new TestSMTPAppender());

        // ---- valid address -------------------------------------------------
        String valid = "user@example.com";
        InternetAddress validAddr = appender.publicGetAddress(valid);
        assertNotNull("Valid address should not be null", validAddr);
        assertEquals("Valid address string should be preserved", valid, validAddr.getAddress());

        // ---- invalid address ------------------------------------------------
        String invalid = "bad@@example..com";
        InternetAddress invalidAddr = appender.publicGetAddress(invalid);
        assertNull("Invalid address should return null", invalidAddr);

        // Verify that addError was called with the expected message and exception type
        Mockito.verify(appender).addError(
                Mockito.contains("Could not parse address [" + invalid + "]."),
                Mockito.any(AddressException.class));
    }
}
