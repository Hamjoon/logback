package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ServerSocketFactory;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_getServerSocketFactory_Test {

//     private MockContext context;

    private InstrumentedSSLServerSocketAppenderBase appender;

    /**
     * A concrete subclass of {@link SSLServerSocketAppenderBase} that satisfies the abstract
     * contract without providing any real networking behaviour. The overridden methods throw
     * {@link UnsupportedOperationException} because they are never exercised by the tests that
     * focus solely on {@code getServerSocketFactory()}.
     */
    @SuppressWarnings("rawtypes")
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
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}.
     *
     * <p>The {@code start()} implementation mimics the real behaviour:
     * <ul>
     *   <li>If {@code getSsl()} returns a non‑null value, a mock
     *       {@link ServerSocketFactory} is created and injected via reflection.</li>
     *   <li>Otherwise the {@code socketFactory} field stays {@code null}.</li>
     * </ul>
     */
    @SuppressWarnings("rawtypes")
    private static class TestableAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // Not required for these tests.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not required for these tests.
            return null;
        }

        @Override
        public void start() {
            // Simulated start logic: only create a factory when SSL config is present.
            if (getSsl() != null) {
                ServerSocketFactory mockFactory = mock(ServerSocketFactory.class);
                // Use reflection to set the private field in the superclass.
                setSocketFactoryViaReflection(this, mockFactory);
            }
            // If SSL config is null, we deliberately leave socketFactory untouched (null).
        }
    }

    /**
     * Subclass that deliberately sets a custom {@link ServerSocketFactory}
     * implementation during {@code start()}.
     */
    @SuppressWarnings("rawtypes")
    private static class CustomFactoryAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for this test.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        public void start() {
            // Directly assign a custom factory without any SSL configuration checks.
            ServerSocketFactory customFactory = new CustomServerSocketFactory();
            setSocketFactoryViaReflection(this, customFactory);
        }
    }

    /**
     * Simple custom {@link ServerSocketFactory} used by {@link CustomFactoryAppender}.
     */
    private static class CustomServerSocketFactory extends ServerSocketFactory {

        @Override
        public java.net.ServerSocket createServerSocket(int port) {
            throw new UnsupportedOperationException("Not needed for unit tests");
        }

        @Override
        public java.net.ServerSocket createServerSocket(int port, int backlog) {
            throw new UnsupportedOperationException("Not needed for unit tests");
        }

        @Override
        public java.net.ServerSocket createServerSocket(int port, int backlog, java.net.InetAddress ifAddress) {
            throw new UnsupportedOperationException("Not needed for unit tests");
        }
    }

    /**
     * Subclass that simulates a failure during {@code start()} (e.g. invalid keystore).
     * It catches the exception and deliberately does **not** assign a factory.
     */
    @SuppressWarnings("rawtypes")
    private static class FailOnStartAppender extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // Not used.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        public void start() {
            try {
                // Simulate an operation that throws (e.g., creating SSLContext fails).
                throw new IllegalStateException("Simulated SSL configuration error");
            } catch (Exception ignored) {
                // Swallow the exception – the contract of the real class is to keep
                // socketFactory null when start fails.
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh context for each test to avoid cross‑test interference.
        context = new ContextBase();
        // Use the simple TestableAppender for the majority of tests.
//         appender = new TestableAppender();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that any background threads are cleaned up.
        appender.stop();
        // Defensive second stop – the real implementation tolerates repeated calls.
        appender.stop();
    }

    /**
     * Uses reflection to set the private {@code socketFactory} field of the
     * {@link SSLServerSocketAppenderBase} instance.
     */
    private static void setSocketFactoryViaReflection(SSLServerSocketAppenderBase<?> target, ServerSocketFactory factory) {
        try {
            Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
            f.setAccessible(true);
            f.set(target, factory);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set socketFactory via reflection", e);
        }
    }

    /**
     * Retrieves the current value of the private {@code socketFactory} field.
     */
    private static ServerSocketFactory getSocketFactoryViaReflection(SSLServerSocketAppenderBase<?> target) {
        try {
            Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
            f.setAccessible(true);
            return (ServerSocketFactory) f.get(target);
        } catch (Exception e) {
            throw new RuntimeException("Unable to read socketFactory via reflection", e);
        }
    }

    @Test
    void getServerSocketFactory_returnsNonNull_whenUsingDefaultConfiguration() {
        // No SSL configuration is set – the appender should still start and provide a factory.
        appender.start();
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull(factory, "ServerSocketFactory should not be null with default config");
    }

    @Test
    void getServerSocketFactory_returnsNonNull_whenSslConfigurationIsProvided(@Mock SSLConfiguration mockSslConfig) throws Exception {
        // The presence of a non‑null SSL configuration should trigger factory creation.
        appender.setSsl(mockSslConfig);
        appender.start();
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull(factory, "ServerSocketFactory should not be null when SSL configuration is supplied");
    }

    @Test
    void getServerSocketFactory_returnsNull_beforeStart() {
        // No start() call, no SSL configuration.
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNull(factory, "Factory should be null before the appender is started");
    }

    @Test
    void getServerSocketFactory_returnsInjectedMock_whenSetViaReflection() {
        ServerSocketFactory mockFactory = mock(ServerSocketFactory.class);
        setSocketFactoryViaReflection(appender, mockFactory);
        ServerSocketFactory returned = appender.getServerSocketFactory();
        assertSame(mockFactory, returned, "Getter must return the exact mock instance that was injected via reflection");
    }

    @Test
    void getServerSocketFactory_returnsNonNull_whenStartWithValidSslConfig(@Mock SSLConfiguration mockSsl) throws Exception {
        // Simulate a valid SSL configuration – the concrete TestableAppender will
        // create a mock ServerSocketFactory when getSsl() != null.
        appender.setSsl(mockSsl);
        appender.start();
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull(factory, "Factory must be non‑null after a successful start with SSL config");
    }

    @Test
    void getServerSocketFactory_returnsSameInstance_onRepeatedCalls(@Mock SSLConfiguration mockSsl) {
        appender.setSsl(mockSsl);
        appender.start();
        ServerSocketFactory first = appender.getServerSocketFactory();
        ServerSocketFactory second = appender.getServerSocketFactory();
        assertSame(first, second, "Repeated calls to getServerSocketFactory() must return the identical instance");
    }

    @Test
    void getServerSocketFactory_returnsCustomFactory_whenSubclassOverridesStart() {
        CustomFactoryAppender customAppender = new CustomFactoryAppender();
        customAppender.setContext(context);
        customAppender.start();
        ServerSocketFactory factory = customAppender.getServerSocketFactory();
        assertNotNull(factory, "Custom subclass should provide its own factory");
        assertTrue(factory instanceof CustomServerSocketFactory, "Factory should be an instance of the custom implementation");
    }

    @Test
    void getServerSocketFactory_returnsNull_whenStartFailsDueToInvalidSsl(@Mock SSLConfiguration mockSsl) {
        // The FailOnStartAppender deliberately does NOT set the socketFactory.
        FailOnStartAppender failAppender = new FailOnStartAppender();
        failAppender.setContext(context);
        // SSL config present but start() will fail
        failAppender.setSsl(mockSsl);
        failAppender.start();
        ServerSocketFactory factory = failAppender.getServerSocketFactory();
        assertNull(factory, "Factory must remain null when start() fails");
    }

    @Test
    void getServerSocketFactory_reflectivelyReplacedAfterStart(@Mock SSLConfiguration mockSsl) {
        // First start with a valid config – a mock factory will be created.
        appender.setSsl(mockSsl);
        appender.start();
        ServerSocketFactory original = appender.getServerSocketFactory();
        assertNotNull(original, "Original factory should be non‑null after successful start");
        // Now replace it with a *different* mock.
        ServerSocketFactory secondMock = mock(ServerSocketFactory.class);
        setSocketFactoryViaReflection(appender, secondMock);
        ServerSocketFactory afterReplace = appender.getServerSocketFactory();
        assertSame(secondMock, afterReplace, "Getter must reflect the newly injected factory after reflection replacement");
    }

    @Test
    void getServerSocketFactory_returnsNull_whenStartWithoutSslConfig() {
        // No SSL configuration is set.
        appender.start();
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNull(factory, "Factory must be null when start() is invoked without SSL configuration");
    }
}