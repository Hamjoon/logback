package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.OutputStream;

/**
 * Test class for {@link AbstractSocketAppender#getRemoteHost()}.
 * <p>
 * The original test failed because {@link AbstractSocketAppender} defines an
 * additional abstract method {@code getPST()} that must be implemented by any
 * concrete subclass.  This implementation provides a minimal stub that returns
 * {@code null}, which is sufficient for exercising the {@code getRemoteHost()}
 * getter/setter logic.
 * </p>
 */
public class AbstractSocketAppender_getRemoteHost_8_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * required for testing the {@code getRemoteHost()} method.
     */
    private static class TestSocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually send anything.
        }

        /**
         * Stub implementation required by {@link AbstractSocketAppender}.
         * The real socket appender would return the output stream of the
         * underlying socket; for this test we simply return {@code null}.
         */
        @Override
        protected OutputStream getPST() throws IOException {
            return null;
        }
    }

    @Test
    public void testGetRemoteHost() {
        TestSocketAppender appender = new TestSocketAppender();

        // Define a sample remote host and set it via the public setter.
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);

        // Verify that the getter returns the same value that was set.
        assertEquals(
                "The remote host returned by getRemoteHost() should match the value set via setRemoteHost().",
                expectedHost,
                appender.getRemoteHost()
        );
    }
}
