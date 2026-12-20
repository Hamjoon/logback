package ch.qos.logback.core.net.server;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.ServerSocket;
import java.io.IOException;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_setAddress_13_SDTest {

    /**
     * Use the concrete {@link ServerSocketAppender} provided by Logback.
     * It extends {@link AbstractServerSocketAppender} and therefore
     * gives us a ready‑to‑use instance without having to implement any
     * abstract methods ourselves.
     */
    @Test
    public void testSetAddress() throws Exception {
        ServerSocketAppender appender = new ServerSocketAppender();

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

    // The following methods are only needed to satisfy the compiler for the
    // abstract methods that ServerSocketAppender inherits but are not used in
    // this test. They delegate to the default implementations provided by the
    // superclass.
    private static abstract class DummyAppender extends AbstractServerSocketAppender<ILoggingEvent> {
        @Override
        protected void append(ILoggingEvent eventObject) {
            // no‑op
        }

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // not used in this test
            return null;
        }
    }
}
