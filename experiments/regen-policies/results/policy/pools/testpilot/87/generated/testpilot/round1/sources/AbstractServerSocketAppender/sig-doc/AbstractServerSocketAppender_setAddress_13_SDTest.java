package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.io.IOException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setAddress_13_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op for testing
        }

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // Not used in this test
            return null;
        }
    }

    @Test
    public void testSetAddress() throws Exception {
        TestAppender appender = new TestAppender();

        // Access the private 'address' field via reflection
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);

        // Initially the address should be null
        assertNull("Address should be null before any call to setAddress()", addressField.get(appender));

        // Set a valid address and verify the field is updated
        String testAddress = "127.0.0.1";
        appender.setAddress(testAddress);
        assertEquals("Address field should contain the value passed to setAddress()", testAddress,
                addressField.get(appender));

        // Set the address to null and verify the field is cleared
        appender.setAddress(null);
        assertNull("Address field should be null after calling setAddress(null)", addressField.get(appender));
    }
}
