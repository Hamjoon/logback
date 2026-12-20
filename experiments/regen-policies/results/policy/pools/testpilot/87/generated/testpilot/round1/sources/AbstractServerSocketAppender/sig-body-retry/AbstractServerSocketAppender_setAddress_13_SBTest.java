package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AbstractServerSocketAppender#setAddress(String)}.
 *
 * The original test failed because {@link AbstractServerSocketAppender} has an
 * additional abstract method {@code getPST()} that was not overridden in the
 * test subclass.  The subclass below now implements all abstract methods with
 * no‑op bodies, allowing the test to compile and run.
 */
public class AbstractServerSocketAppender_setAddress_13_SBTest {

    /**
     * Concrete subclass of {@link AbstractServerSocketAppender} that provides
     * no‑op implementations of the abstract methods so that we can instantiate
     * it and test the {@code setAddress(String)} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for testing
        }

        @Override
        protected void stopServer() {
            // no‑op for testing
        }

        @Override
        public int getServerPort() {
            return 0; // dummy value
        }

        @Override
        protected void append(Object eventObject) {
            // not needed for this test
        }

        /**
         * The {@code getPST()} method is abstract in {@link AbstractServerSocketAppender}
         * and must be implemented.  For the purpose of this test we simply return
         * {@code null} because the server thread is never started.
         */
        @Override
        protected ProtocolServerThread getPST() {
            return null;
        }
    }

    @Test
    public void testSetAddress() throws Exception {
        // Arrange
        TestAppender appender = new TestAppender();
        String expectedAddress = "192.168.1.100";

        // Act
        appender.setAddress(expectedAddress);

        // Use reflection to read the private 'address' field
        Field addressField = AbstractServerSocketAppender.class.getDeclaredField("address");
        addressField.setAccessible(true);
        String actualAddress = (String) addressField.get(appender);

        // Assert
        assertEquals("The address field should be set to the value passed to setAddress()",
                expectedAddress, actualAddress);
    }
}
