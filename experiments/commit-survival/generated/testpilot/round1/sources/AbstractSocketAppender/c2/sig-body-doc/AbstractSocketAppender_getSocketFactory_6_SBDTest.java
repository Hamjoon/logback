package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.net.SocketFactory;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SBDTest {

    @Test
    public void testGetSocketFactory() {
        // Create a minimal concrete instance of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            // No additional behaviour required for this test.
        };

        // Invoke the protected method (accessible because we are in the same package).
        SocketFactory factory = appender.getSocketFactory();

        // Verify that a non‑null factory is returned and that it is the platform default.
        assertNotNull("SocketFactory should not be null", factory);
        assertSame("SocketFactory should be the default instance",
                SocketFactory.getDefault(), factory);
    }
}
