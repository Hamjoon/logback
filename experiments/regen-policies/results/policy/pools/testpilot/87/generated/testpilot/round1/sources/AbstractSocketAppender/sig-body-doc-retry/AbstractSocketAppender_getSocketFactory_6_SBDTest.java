package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.net.InetAddress;
import javax.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBDTest {

    /**
     * Concrete subclass that simply exposes the protected {@code getSocketFactory()}
     * method for testing.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {

        // --------------------------------------------------------------------
        // AbstractSocketAppender requires a remote host and port.  The values
        // are irrelevant for this test, so we return harmless defaults.
        // --------------------------------------------------------------------
        @Override
        public String getRemoteHost() {
            return "localhost";
        }

        @Override
        public int getPort() {
            return 0;
        }

        @Override
        public InetAddress getRemoteAddress() {
            return null;
        }

        @Override
        public int getRemotePort() {
            return 0;
        }

        // Some Logback versions also declare this abstract; providing a trivial
        // implementation keeps the class compile‑time compatible with both the
        // older and newer APIs.
        @Override
        protected SocketFactory getPST() {
            return null; // no custom socket factory – use the default
        }

        // --------------------------------------------------------------------
        // Helper that makes the protected method visible to the test.
        // --------------------------------------------------------------------
        public SocketFactory getSocketFactoryPublic() {
            return super.getSocketFactory();
        }

        // The remaining abstract methods from AppenderBase are already
        // implemented (no‑op) by AppenderBase, so no further overrides are needed.
    }

    @Test
    public void testGetSocketFactory() {
        TestAppender appender = new TestAppender();

        // Invoke the method under test.
        SocketFactory socketFactory = appender.getSocketFactoryPublic();

        // Verify that a non‑null factory is returned.
        assertNotNull("SocketFactory should not be null", socketFactory);

        // Verify that the returned factory is the platform default.
        assertSame("SocketFactory should be the default instance",
                SocketFactory.getDefault(),
                socketFactory);
    }
}
