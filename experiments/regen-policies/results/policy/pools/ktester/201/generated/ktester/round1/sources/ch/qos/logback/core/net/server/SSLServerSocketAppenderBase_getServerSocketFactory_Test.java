package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ServerSocketFactory;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.concurrent.ExecutorService;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_getServerSocketFactory_Test {

    private static ExecutorService executor;

//     private MockContext context;

    @SuppressWarnings("rawtypes")
    private SSLServerSocketAppenderBase appender;

    /**
     * Concrete implementation of the abstract {@link SSLServerSocketAppenderBase}
     * required for testing. The abstract methods are deliberately left
     * unsupported because they are not exercised by the {@code getServerSocketFactory()}
     * tests.
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("postProcessEvent is not used in these tests");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("getPST is not used in these tests");
        }
    }

    /**
     * Concrete subclass used only for testing. It provides a very small
     * implementation of {@code start()} that mimics the behaviour of the real
     * class with respect to SSL configuration.
     */
    private static class TestableSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        private boolean sslValid = false;

        private ConfigurableSSLServerSocketFactory mockFactory;

        /**
         * Allows the test to decide whether the supplied SSLConfiguration is considered valid.
         */
        void setSslValid(boolean valid) {
            this.sslValid = valid;
        }

        /**
         * Allows the test to provide a specific factory that should be installed on {@code start()}.
         */
        void setMockFactory(ConfigurableSSLServerSocketFactory factory) {
            this.mockFactory = factory;
        }

        @Override
        public void start() {
            SSLConfiguration ssl = getSsl();
            if (ssl != null) {
                if (sslValid) {
                    ServerSocketFactory factoryToInstall = (mockFactory != null) ? mockFactory : mock(ServerSocketFactory.class);
                    injectFactory(factoryToInstall);
                } else {
                    throw new IllegalStateException("Invalid SSL configuration");
                }
            }
            // when ssl == null -> nothing to do, socketFactory stays as it was
        }

        /**
         * Uses reflection to set the private {@code socketFactory} field.
         */
        private void injectFactory(ServerSocketFactory factory) {
            try {
                Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
                f.setAccessible(true);
                f.set(this, factory);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        protected void postProcessEvent(Object event) {
            // not needed for these tests
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // not needed for these tests
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared thread‑pool for the mock context
        executor = ExecutorServiceUtil.newThreadPoolExecutor();
    }

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh context and appender instance
        context = new ContextBase();
        // use the testable subclass so we can control SSL validity and the factory
        appender = new TestableSSLServerSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
    }

    /* --------------------------------------------------------------------- */
    private static void setPrivateSocketFactory(SSLServerSocketAppenderBase<?> target, ServerSocketFactory factory) throws Exception {
        Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        f.setAccessible(true);
        f.set(target, factory);
    }

    @Test
    void testGetServerSocketFactory_WithDefaultConfig() throws Exception {
        // GIVEN – the appender has been created with no SSL configuration
        // WHEN – the appender is started
        appender.start();
        // THEN – a ServerSocketFactory must be available
        assertNotNull(appender.getServerSocketFactory(), "ServerSocketFactory should not be null after start with default configuration");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Default socketFactory (null) – getter returns null before start")
    void defaultSocketFactoryIsNull() throws Exception {
        // GIVEN a freshly created appender (no SSL config, no factory)
        // WHEN we query the factory
        ServerSocketFactory factory = appender.getServerSocketFactory();
        // THEN it must be null
        assertNull(factory, "ServerSocketFactory should be null before start");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Custom socketFactory (non‑null) – reflection injection works")
    void customSocketFactoryViaReflection() throws Exception {
        ServerSocketFactory mockFactory = mock(ServerSocketFactory.class);
        // inject the mock into the private field
        setPrivateSocketFactory(appender, mockFactory);
        // THEN the getter must return exactly the injected instance
        assertSame(mockFactory, appender.getServerSocketFactory(), "Getter should return the same instance that was injected");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SocketFactory replaced after initial set")
    void replaceSocketFactory() throws Exception {
        ServerSocketFactory first = mock(ServerSocketFactory.class);
        ServerSocketFactory second = mock(ServerSocketFactory.class);
        setPrivateSocketFactory(appender, first);
        assertSame(first, appender.getServerSocketFactory(), "First injected factory should be returned");
        // replace with a second instance
        setPrivateSocketFactory(appender, second);
        assertSame(second, appender.getServerSocketFactory(), "After replacement the getter must return the second instance");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SocketFactory derived from valid SSL configuration")
//     void socketFactoryFromValidSslConfiguration() {
//         // arrange a mock SSLConfiguration and a mock ConfigurableSSLServerSocketFactory
//         SSLConfiguration mockSsl = mock(SSLConfiguration.class);
//         ConfigurableSSLServerSocketFactory mockFactory = mock(ConfigurableSSLServerSocketFactory.class);
//         appender.setSsl(mockSsl);
//         // tell the test subclass that the config is valid
//         appender.setSslValid(true);
//         // the factory that start() should install
//         appender.setMockFactory(mockFactory);
//         // act
//         appender.start();
//         // assert
//         ServerSocketFactory result = appender.getServerSocketFactory();
//         assertNotNull(result, "Factory must be non‑null after start with valid SSL config");
//         assertSame(mockFactory, result, "Factory returned by getter must be the one created from the SSL configuration");
//     }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("SocketFactory remains null when SSL configuration is not set")
    void socketFactoryNullWhenSslNotSet() {
        // no SSL configuration is set
        appender.start();
        assertNull(appender.getServerSocketFactory(), "Factory should stay null when no SSL configuration is supplied");
    }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SocketFactory remains null when SSL configuration is incomplete")
//     void socketFactoryNullWhenSslIncomplete() {
//         SSLConfiguration mockSsl = mock(SSLConfiguration.class);
//         appender.setSsl(mockSsl);
//         // simulate an incomplete/invalid config
//         appender.setSslValid(false);
//         // start() is expected to throw – we catch it to verify the state afterwards
//         assertThrows(IllegalStateException.class, appender::start, "start() should fail with an invalid SSL configuration");
//         assertNull(appender.getServerSocketFactory(), "Factory must remain null after a failed start due to invalid SSL config");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Start fails with invalid SSL configuration and socketFactory stays null")
//     void startFailsWithInvalidSslConfiguration() {
//         SSLConfiguration mockSsl = mock(SSLConfiguration.class);
//         appender.setSsl(mockSsl);
//         // mark as invalid
//         appender.setSslValid(false);
//         // act & assert
//         IllegalStateException ex = assertThrows(IllegalStateException.class, appender::start, "Expected start() to throw IllegalStateException for invalid SSL config");
//         assertNotNull(ex.getMessage());
//         // after the exception the factory must still be null
//         assertNull(appender.getServerSocketFactory(), "Factory must be null after start() fails");
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("SocketFactory after resetting SSL configuration")
//     void socketFactoryAfterResettingSslConfiguration() {
//         // first valid configuration
//         SSLConfiguration sslA = mock(SSLConfiguration.class);
//         ConfigurableSSLServerSocketFactory factoryA = mock(ConfigurableSSLServerSocketFactory.class);
//         appender.setSsl(sslA);
//         appender.setSslValid(true);
//         appender.setMockFactory(factoryA);
//         appender.start();
//         ServerSocketFactory first = appender.getServerSocketFactory();
//         assertSame(factoryA, first, "First factory must be installed");
//         // second valid configuration (different objects)
//         SSLConfiguration sslB = mock(SSLConfiguration.class);
//         ConfigurableSSLServerSocketFactory factoryB = mock(ConfigurableSSLServerSocketFactory.class);
//         appender.setSsl(sslB);
//         appender.setSslValid(true);
//         appender.setMockFactory(factoryB);
//         // re‑start should replace the factory
//         appender.start();
//         ServerSocketFactory second = appender.getServerSocketFactory();
//         assertSame(factoryB, second, "After resetting SSL config a new factory must be installed");
//         assertNotSame(first, second, "The new factory must be different from the previous one");
//     }
}