package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLSocketFactory;
import java.io.OutputStream;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#getSocketFactory()}.
 */
public class AbstractSocketAppender_getSocketFactory_6_STest {

    @Test
    public void testGetSocketFactory() {
        // Create a minimal concrete subclass of the abstract appender.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for the purpose of this test
            }

            @Override
            protected OutputStream getPST() {
                // not needed for this test
                return null;
            }
        };

        // 1. Default case – no custom factory, SSL disabled → javax.net.SocketFactory
        appender.setSsl(false);
        appender.setSocketFactory(null); // ensure the field is cleared
        SocketFactory defaultFactory = appender.getSocketFactory();
        assertNotNull("Default socket factory must not be null", defaultFactory);
        assertThat(defaultFactory, instanceOf(SocketFactory.class));
        // The default implementation returned by Logback is the JDK default.
        assertSame("Should be the JDK default SocketFactory",
                SocketFactory.getDefault(), defaultFactory);

        // 2. SSL enabled – no custom factory → javax.net.ssl.SSLSocketFactory
        appender.setSsl(true);
        appender.setSocketFactory(null); // clear any previous custom factory
        SocketFactory sslFactory = appender.getSocketFactory();
        assertNotNull("SSL socket factory must not be null", sslFactory);
        assertThat(sslFactory, instanceOf(SSLSocketFactory.class));
        assertSame("Should be the JDK default SSLSocketFactory",
                SSLSocketFactory.getDefault(), sslFactory);

        // 3. Custom factory supplied – should be returned unchanged regardless of SSL flag
        SocketFactory customFactory = Mockito.mock(SocketFactory.class);
        appender.setSocketFactory(customFactory);
        // SSL flag should not affect the result when a custom factory is set
        appender.setSsl(false);
        assertSame("Custom factory must be returned when set (SSL false)",
                customFactory, appender.getSocketFactory());

        appender.setSsl(true);
        assertSame("Custom factory must be returned when set (SSL true)",
                customFactory, appender.getSocketFactory());
    }
}
