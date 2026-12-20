package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import javax.net.SocketFactory;
import java.io.OutputStream;
import java.io.IOException;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractSocketAppender_getSocketFactory_6_SDTest {

    @Test
    public void testGetSocketFactory() {
        // Create a minimal concrete subclass of AbstractSocketAppender
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op: we are not testing actual logging behaviour
            }

            // AbstractSocketAppender declares an abstract getPST() method.
            // Provide a dummy implementation that is never used in this test.
            @Override
            protected OutputStream getPST() throws IOException {
                return null;
            }

            // Expose the protected getSocketFactory() as a public method for the test
            public SocketFactory exposeGetSocketFactory() {
                return super.getSocketFactory();
            }
        };

        SocketFactory socketFactory = appender.exposeGetSocketFactory();

        // The factory should never be null
        assertNotNull("SocketFactory should not be null", socketFactory);
        // It must be the platform default SocketFactory
        assertSame("SocketFactory should be the default instance",
                SocketFactory.getDefault(),
                socketFactory);
    }
}
