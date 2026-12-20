package ch.qos.logback.core.net;

import org.junit.Test;
import javax.net.SocketFactory;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBDTest {

    @Test
    public void testGetSocketFactory() {
        // Use a concrete subclass (SocketAppender) that already extends AbstractSocketAppender.
        // Because this test class is in the same package, the protected method is accessible.
        SocketAppender appender = new SocketAppender();

        // Invoke the protected method.
        SocketFactory factory = appender.getSocketFactory();

        // Verify that a non‑null factory is returned and that it is the platform default.
        assertNotNull("SocketFactory should not be null", factory);
        assertSame("SocketFactory should be the default instance",
                SocketFactory.getDefault(), factory);
    }
}
