package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getRemoteHost_8_SBTest {

    // Minimal concrete implementation of the abstract class
    private static class DummySocketAppender extends AbstractSocketAppender<Object> {

        @Override
        protected OutputStream getOutputStream() {
            // Return a harmless stream – the test does not use it.
            return new ByteArrayOutputStream();
        }

        // The abstract method getPST() must be implemented.  A no‑op
        // PostProcessor is sufficient for the purpose of this test.
        @Override
        protected AbstractSocketAppender.PostProcessor<Object> getPST() {
            return new AbstractSocketAppender.PostProcessor<Object>() {
                @Override
                public void process(Object event) {
                    // no‑op
                }
            };
        }
    }

    @Test
    public void testGetRemoteHost() {
        DummySocketAppender appender = new DummySocketAppender();

        // Define a host name and set it on the appender
        String expectedHost = "example.com";
        appender.setRemoteHost(expectedHost);

        // Verify that getRemoteHost returns the value that was set
        assertEquals(
                "The remote host returned by getRemoteHost() should match the value set via setRemoteHost()",
                expectedHost,
                appender.getRemoteHost()
        );
    }
}
