package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractServerSocketAppender#setAddress(String)}.
 */
public class AbstractServerSocketAppender_setAddress_13_SDTest {

    @Test
    public void testSetAddress() throws Exception {
        // Create a minimal concrete implementation of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }
        };

        // Initially the address field should be null.
        assertNull(getAddressField(appender));

        // Set a test address.
        String testAddress = "127.0.0.1";
        appender.setAddress(testAddress);

        // Verify that the internal 'address' field now holds the supplied value.
        assertEquals(testAddress, getAddressField(appender));
    }

    /**
     * Helper that uses reflection to read the private {@code address} field from
     * {@link AbstractServerSocketAppender}.
     */
    private String getAddressField(AbstractServerSocketAppender<?> appender) throws Exception {
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        return (String) addressField.get(appender);
    }
}
