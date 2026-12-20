package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Test for {@link AbstractServerSocketAppender#getAddress()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code AbstractServerSocketAppender} defines an additional abstract method {@code getPST()}
 *       that was not implemented.</li>
 *   <li>The {@code address} field is {@code private}, therefore it cannot be accessed
 *       directly from the test class.  The class provides a public {@code setAddress(String)}
 *       method that must be used instead.</li>
 * </ul>
 *
 * This fixed version implements the missing abstract method and uses the public
 * setter to initialise the address.
 */
public class AbstractServerSocketAppender_getAddress_12_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for the test.  All abstract methods are implemented with
     * simple stub behaviour because the test only exercises {@code getAddress()}.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        public String getRemoteHost() {
            // Not relevant for this test
            return "localhost";
        }

        @Override
        public int getPort() {
            // Not relevant for this test
            return 0;
        }

        /**
         * The original abstract method that was missing in the test code.
         * Its exact contract is not needed for the current test, so we
         * provide a harmless implementation.
         */
        @Override
        public String getPST() {
            // Stub implementation – return an empty string.
            return "";
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – we are not testing actual logging behaviour.
        }
    }

    @Test
    public void testGetAddress() {
        // Arrange: create a concrete appender and set its address via the public setter.
        TestAppender appender = new TestAppender();
        appender.setAddress("127.0.0.1:9999");

        // Act: retrieve the address via the public getter.
        String result = appender.getAddress();

        // Assert: the getter must return exactly the value that was set.
        assertEquals("127.0.0.1:9999", result);
    }
}
