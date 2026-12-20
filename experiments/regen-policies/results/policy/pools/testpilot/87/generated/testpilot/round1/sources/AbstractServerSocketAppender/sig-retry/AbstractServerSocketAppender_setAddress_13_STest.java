package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_STest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the instance to call setAddress().
            }

            // The abstract class defines an abstract method named getPST().
            // It is not used by the setAddress() logic, so we can provide a dummy implementation.
            @Override
            protected int getPST() {
                return 0;
            }
        };

        // Access the private 'address' field via reflection.
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);

        // Initially the address should be null.
        assertNull("Address should be null before any call to setAddress()", addressField.get(appender));

        // Set a non‑null address and verify the field is updated.
        String testAddress = "127.0.0.1";
        appender.setAddress(testAddress);
        assertEquals("Address field should contain the value passed to setAddress()", testAddress,
                addressField.get(appender));

        // Set the address to null and verify the field is cleared.
        appender.setAddress(null);
        assertNull("Address should be null after setting null", addressField.get(appender));
    }
}
