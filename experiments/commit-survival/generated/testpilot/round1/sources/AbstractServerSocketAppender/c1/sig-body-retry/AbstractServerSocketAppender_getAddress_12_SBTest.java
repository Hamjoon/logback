package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_SBTest {

    @Test
    public void testGetAddress() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing
            }

            // The abstract class defines an additional abstract method (named getPST in the
            // version used for the test).  Provide a trivial implementation so the class can
            // be instantiated.  The concrete value is irrelevant for this test.
            @Override
            protected int getPST() {
                return 0;
            }
        };

        // By default the address should be null.
        assertNull("Address should be null before it is set", appender.getAddress());

        // Set a test address and verify that the getter returns the same value.
        String testAddress = "127.0.0.1:9999";
        appender.setAddress(testAddress);
        assertEquals("Getter should return the address that was set", testAddress, appender.getAddress());
    }
}
