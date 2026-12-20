package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import java.io.OutputStream;
import javax.net.SocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getSocketFactory()}.
 */
public class AbstractSocketAppender_getSocketFactory_6_STest {

    @Test
    public void testGetSocketFactory() {
        // Create a concrete instance of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected OutputStream getPST() {
                // no‑op for testing – the socket output stream is not needed here
                return null;
            }
        };

        // 1. When no SocketFactory is set, the default factory should be returned
        SocketFactory defaultFactory = SocketFactory.getDefault();
        SocketFactory returnedDefault = appender.getSocketFactory();
        assertSame("Expected the default SocketFactory when none is configured",
                defaultFactory, returnedDefault);

        // 2. When a custom SocketFactory is set, getSocketFactory() must return it
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        appender.setSocketFactory(mockFactory);
        SocketFactory returnedCustom = appender.getSocketFactory();
        assertSame("Expected the custom SocketFactory after it has been set",
                mockFactory, returnedCustom);
    }
}
