package ch.qos.logback.core.net.server;

import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SDTest {

    @Test
    public void testGetPort() {
        // Use the concrete ServerSocketAppender provided by Logback.
        ServerSocketAppender<ILoggingEvent> appender = new ServerSocketAppender<>();

        // Use port 0 so the OS picks an available free port.
        appender.setPort(0);

        // Starting the appender should create and bind a ServerSocket.
        appender.start();

        try {
            int boundPort = appender.getPort();

            // When the server socket is successfully bound the port must be > 0.
            assertTrue("Port should be a positive number after start()", boundPort > 0);
        } finally {
            // Ensure resources are released even if the assertion fails.
            appender.stop();
        }
    }
}
