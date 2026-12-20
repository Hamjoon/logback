package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;

import javax.net.ServerSocketFactory;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getAddress_12_STest {

    // Minimal concrete implementation of the abstract class just to expose getAddress()/setAddress()
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            // Not needed for this test
            return null;
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for this test
            return null;
        }
    }

    @Test
    public void testGetAddress() {
        TestAppender appender = new TestAppender();

        // By default the address should be null
        assertNull("Address should be null before it is set", appender.getAddress());

        // Set a concrete address and verify that getAddress returns it
        String expected = "127.0.0.1";
        appender.setAddress(expected);
        assertEquals("Address returned by getAddress() should match the value set via setAddress()", expected, appender.getAddress());

        // Change the address to another value and verify again
        String another = "192.168.1.100";
        appender.setAddress(another);
        assertEquals("Address should reflect the most recent value set", another, appender.getAddress());
    }
}
