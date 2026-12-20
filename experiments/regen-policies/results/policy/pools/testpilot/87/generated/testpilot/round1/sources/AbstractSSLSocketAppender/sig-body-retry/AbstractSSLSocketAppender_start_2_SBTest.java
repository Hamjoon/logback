package ch.qos.logback.core.net;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLComponent;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests the {@code start()} method of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppender_start_2_SBTest {

    /**
     * Verifies that {@code start()} creates the SSL context, configures the
     * {@link SSLParametersConfiguration}, builds a {@link ConfigurableSSLSocketFactory},
     * stores it in the {@code socketFactory} field and finally marks the appender as started.
     */
    @Test
    public void testStart() throws Exception {
        // ----- Mocks ---------------------------------------------------------
        SSLComponent sslComponent = mock(SSLComponent.class);
        SSLContext sslContext = mock(SSLContext.class);
        SSLParametersConfiguration parameters = mock(SSLParametersConfiguration.class);
        SocketFactory underlyingFactory = mock(SocketFactory.class);
        Context context = mock(Context.class);

        // The appender will ask the component for an SSLContext; we return null
        // so that it will invoke createSSLContext(...). That method is mocked
        // to return our sslContext.
        when(sslComponent.getSSLContext()).thenReturn(null);
        when(sslComponent.createSSLContext(any(AbstractSSLSocketAppender.class))).thenReturn(sslContext);
        when(sslComponent.getParameters()).thenReturn(parameters);
        when(sslContext.getSocketFactory()).thenReturn(underlyingFactory);

        // ----- Concrete appender --------------------------------------------
        class TestAppender extends AbstractSSLSocketAppender<Object> {
            private final SSLComponent sslComp;
            private final Context ctx;

            TestAppender(SSLComponent sslComp, Context ctx) {
                this.sslComp = sslComp;
                this.ctx = ctx;
            }

            @Override
            public SSLComponent getSsl() {
                return sslComp;
            }

            @Override
            public Context getContext() {
                return ctx;
            }

            // AbstractSocketAppender requires this method; for the purpose of this test
            // a null return value is sufficient.
            @Override
            protected LayoutWrappingEncoder<Object> getPST() {
                return null;
            }
        }

        TestAppender appender = new TestAppender(sslComponent, context);

        // ----- Exercise -------------------------------------------------------
        appender.start();

        // ----- Verify ---------------------------------------------------------
        // 1. parameters.setContext(context) must have been called
        verify(parameters, times(1)).setContext(context);

        // 2. The socketFactory field must contain a ConfigurableSSLSocketFactory
        Field sfField = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object sfObj = sfField.get(appender);
        assertNotNull("socketFactory should not be null after start()", sfObj);
        assertTrue("socketFactory should be a ConfigurableSSLSocketFactory",
                sfObj instanceof ConfigurableSSLSocketFactory);

        ConfigurableSSLSocketFactory csf = (ConfigurableSSLSocketFactory) sfObj;

        // 3. The underlying factory inside ConfigurableSSLSocketFactory must be the one
        //    returned by the mocked SSLContext
        assertSame("Underlying SocketFactory must be the one from SSLContext",
                underlyingFactory, csf.getDelegate());

        // 4. The appender must be marked as started (super.start() was invoked)
        assertTrue("Appender should be started", appender.isStarted());
    }
}
