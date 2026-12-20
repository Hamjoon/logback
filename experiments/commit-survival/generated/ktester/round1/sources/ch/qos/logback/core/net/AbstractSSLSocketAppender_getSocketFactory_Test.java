package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.SocketFactory;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.ContextBase;
import org.mockito.*;
import javax.net.ssl.SSLContext;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_getSocketFactory_Test {

//     private MockContext context;

    private InstrumentedSSLSocketAppender appender;

    @Mock
    private SSLConfiguration mockSslConfig;

    @Mock
    private SSLContext mockSslContext;

    /**
     * Minimal concrete implementation of the abstract class.
     */
    private static class InstrumentedSSLSocketAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op – not needed for these tests.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op – not needed for these tests.
            return null;
        }
    }

    /**
     * Simple SSLConfiguration that returns a supplied SSLContext.
     */
    private static class SimpleSSLConfiguration extends SSLConfiguration {

        private final SSLContext ctx;

        SimpleSSLConfiguration(SSLContext ctx) {
            this.ctx = ctx;
        }

//         @Override
//         public SSLContext getSslContext() {
//             return ctx;
//         }
    }

    /**
     * SSLConfiguration that throws an exception when {@code getSslContext()} is invoked.
     */
    private static class FailingSSLConfiguration extends SSLConfiguration {

//         @Override
//         public SSLContext getSslContext() {
//             throw new RuntimeException("Invalid keystore");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new InstrumentedSSLSocketAppender();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
    }

    /* --------------------------------------------------------------------- */
    private static void injectSocketFactory(AbstractSSLSocketAppender<?> appender, SocketFactory factory) throws Exception {
        Field f = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        f.setAccessible(true);
        f.set(appender, factory);
    }

    /**
     * When no SSL configuration is supplied the appender should fall back to
     * the default {@link SocketFactory}. The {@code start()} method must be
     * invoked before {@code getSocketFactory()} is queried.
     */
    @Test
    void testUsingDefaultConfig_returnsDefaultSocketFactory() {
        // given – no SSL configuration is set
        // when
        appender.start();
        SocketFactory sf = appender.getSocketFactory();
        // then
        Assertions.assertNotNull(sf, "SocketFactory should never be null");
        Assertions.assertTrue(sf instanceof SocketFactory, "Returned object must be a SocketFactory");
    }

    /**
     * When a custom {@link SSLConfiguration} is supplied the appender should use
     * a {@link ConfigurableSSLSocketFactory} that is built from the provided
     * SSL context.
     */
    @Test
    void testUsingCustomSslConfiguration_returnsConfigurableFactory() throws Exception {
        // given – a SSLConfiguration that returns the mocked SSLContext
        SimpleSSLConfiguration sslConfig = new SimpleSSLConfiguration(mockSslContext);
        appender.setSsl(sslConfig);
        // when
        appender.start();
        SocketFactory sf = appender.getSocketFactory();
        // then
        assertNotNull(sf, "SocketFactory should be created when SSL is configured");
        assertTrue(sf instanceof ConfigurableSSLSocketFactory, "With SSL configuration a ConfigurableSSLSocketFactory should be used");
        // Verify that the factory was built with the expected SSLContext via reflection
        Field ctxField = ConfigurableSSLSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        SSLContext actualCtx = (SSLContext) ctxField.get(sf);
        assertSame(mockSslContext, actualCtx, "The ConfigurableSSLSocketFactory must be built with the SSLContext from the SSLConfiguration");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetterReturnsNullOnFreshInstance() {
        // No SSL configuration, no manual injection, no start().
        SocketFactory sf = appender.getSocketFactory();
        Assertions.assertNull(sf, "A newly created appender should return null from getSocketFactory()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testGetterReturnsManuallyInjectedFactory() throws Exception {
        // given – a mock SocketFactory injected directly
        SocketFactory mockFactory = mock(SocketFactory.class);
        injectSocketFactory(appender, mockFactory);
        // when
        SocketFactory sf = appender.getSocketFactory();
        // then
        Assertions.assertNotNull(sf, "Injected factory must be returned");
        Assertions.assertSame(mockFactory, sf, "Getter should return the exact injected instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testStartWithNullSslConfiguration_returnsNullFactory() {
        // No SSL configuration is set (default is null)
        appender.start();
        SocketFactory sf = appender.getSocketFactory();
        Assertions.assertNull(sf, "When no SSL configuration is supplied, getSocketFactory() must return null after start()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testStartWithFailingSslConfiguration_returnsNullFactory() {
        // given – SSLConfiguration that throws when getSslContext() is called
        appender.setSsl(new FailingSSLConfiguration());
        // when
        appender.start();
        SocketFactory sf = appender.getSocketFactory();
        // then
        assertNull(sf, "If SSL configuration fails, socketFactory should remain null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testReinitialisingWithNullSslConfiguration_resetsFactory() throws Exception {
        // --- first start with a valid configuration ---
        SimpleSSLConfiguration sslConfig = new SimpleSSLConfiguration(mockSslContext);
        appender.setSsl(sslConfig);
        appender.start();
        SocketFactory firstFactory = appender.getSocketFactory();
        assertNotNull(firstFactory, "First start should produce a non‑null factory");
        // --- now clear SSL configuration and start again ---
        appender.stop();
        appender.setSsl(null);
        appender.start();
        SocketFactory secondFactory = appender.getSocketFactory();
        assertNull(secondFactory, "After clearing SSL configuration and restarting, factory must be null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testManualInjectionPreservedWhenStartHasNoSslConfig() throws Exception {
        // given – inject a mock SocketFactory before start()
        SocketFactory mockFactory = mock(SocketFactory.class);
        injectSocketFactory(appender, mockFactory);
        // when – start without any SSL configuration
        appender.start();
        SocketFactory sf = appender.getSocketFactory();
        // then – the same instance must be returned
        Assertions.assertNotNull(sf, "Factory should still be present after start()");
        Assertions.assertSame(mockFactory, sf, "Manual injection must survive start() when no SSL config is present");
    }
}