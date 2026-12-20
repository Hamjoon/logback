package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test class for {@link AbstractSocketAppender#setRemoteHost(String)}.
 * <p>
 * The original test failed because {@link AbstractSocketAppender} declares an
 * additional abstract method {@code getPST()} that was not implemented in the
 * minimal concrete subclass used for testing.  This implementation now provides
 * a stub for that method, allowing the test to compile and run successfully.
 * </p>
 */
public class AbstractSocketAppender_setRemoteHost_7_STest {

    /**
     * Minimal concrete implementation of the abstract class for testing purposes.
     * The {@code getPST()} method is overridden with a simple stub returning {@code null},
     * which is sufficient because the test only exercises {@code setRemoteHost} /
     * {@code getRemoteHost}.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need a concrete class to invoke setRemoteHost / getRemoteHost
        }

        @Override
        protected PostProcessor getPST() {
            // The socket appender uses a PostProcessor for optional post‑processing of
            // the output stream.  For this test we do not need any processing, so we
            // simply return {@code null}.
            return null;
        }
    }

    @Test
    public void testSetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Initially the remote host should be null
        assertNull("Remote host should be null before being set", appender.getRemoteHost());

        // Set a non‑null host and verify it is stored correctly
        String host = "example.com";
        appender.setRemoteHost(host);
        assertEquals("Remote host should match the value set", host, appender.getRemoteHost());

        // Set the host to null and verify the field is cleared
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting null", appender.getRemoteHost());
    }
}
