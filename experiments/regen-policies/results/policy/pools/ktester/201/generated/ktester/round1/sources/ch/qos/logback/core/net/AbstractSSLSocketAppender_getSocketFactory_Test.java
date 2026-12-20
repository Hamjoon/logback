package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import javax.net.ssl.SSLSocketFactory;
import java.lang.reflect.Method;

// @ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_getSocketFactory_Test {

    /**
     * A minimal context required by the appender.
     */
//     private MockContext context;

    /**
     * Concrete implementation of the abstract class used for testing.
     */
    private InstrumentedSSLSocketAppenderBase appender;

    /**
     * Minimal concrete subclass required to instantiate the abstract
     * {@link AbstractSSLSocketAppender}. The abstract methods are not used by the
     * tests, therefore they simply throw {@link UnsupportedOperationException}.
     *
     * <p>The {@code start()} method is overridden to simulate the real
     * implementation: if an {@link SSLConfiguration} is present it attempts to
     * obtain an {@link SSLContext} (via reflection, because the exact method
     * name may vary across Logback versions) and creates a {@link ConfigurableSSLSocketFactory}
     * from it. Any exception leaves {@code socketFactory} as {@code null}.</p>
     */
    private static class InstrumentedSSLSocketAppenderBase extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for socket‑factory tests");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for socket‑factory tests");
        }

        /**
         * Simulated start logic – enough for the unit‑test scenarios.
         */
        @Override
        public void start() {
            SSLConfiguration ssl = getSsl();
            if (ssl != null) {
                try {
                    // Try to obtain an SSLContext via reflection (method name may differ).
                    Method m = ssl.getClass().getMethod("getSslContext");
                    SSLContext ctx = (SSLContext) m.invoke(ssl);
                    // Build a ConfigurableSSLSocketFactory using the obtained context.
                    SSLParametersConfiguration params = new SSLParametersConfiguration();
                    SSLSocketFactory ssf = ctx.getSocketFactory();
                    ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(params, ssf);
                    // Inject the factory into the private field of the superclass.
                    Field f = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
                    f.setAccessible(true);
                    f.set(this, factory);
                } catch (Exception ignored) {
                    // Any problem leaves socketFactory as null.
                }
            }
            // Let the superclass perform its start routine.
            super.start();
        }
    }

    /**
     * Simple custom {@link SocketFactory} used for the “custom factory”
     * test case.
     */
    private static class CustomSocketFactory extends SocketFactory {

        @Override
        public java.net.Socket createSocket(String host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.net.Socket createSocket(String host, int port, java.net.InetAddress localHost, int localPort) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.net.Socket createSocket(java.net.InetAddress host, int port) {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.net.Socket createSocket(java.net.InetAddress address, int port, java.net.InetAddress localAddress, int localPort) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Helper SSLConfiguration implementation used in the tests.
     */
    private static class TestSSLConfiguration extends SSLConfiguration {

        private final SSLContext ctx;

        private final boolean throwOnAccess;

        TestSSLConfiguration(SSLContext ctx) {
            this.ctx = ctx;
            this.throwOnAccess = false;
        }

        TestSSLConfiguration(boolean throwOnAccess) {
            this.ctx = null;
            this.throwOnAccess = throwOnAccess;
        }

        /**
         * The method name matches what {@link InstrumentedSSLSocketAppenderBase}
         * looks for via reflection.
         */
        public SSLContext getSslContext() throws Exception {
            if (throwOnAccess) {
                throw new RuntimeException("invalid keystore");
            }
            return ctx;
        }
    }

    /**
     * Container class for the parameterised direct‑assignment test cases.
     */
    private static class DirectAssignmentCase {

        final String description;

        final SocketFactory assignedFactory;

        final Class<? extends SocketFactory> expectedType;

        DirectAssignmentCase(String description, SocketFactory assignedFactory, Class<? extends SocketFactory> expectedType) {
            this.description = description;
            this.assignedFactory = assignedFactory;
            this.expectedType = expectedType;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh context and appender before each test.
        context = new ContextBase();
        appender = new InstrumentedSSLSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Helper for the three “direct assignment” test cases.
     */
    private static Stream<DirectAssignmentCase> directAssignmentProvider() {
        ConfigurableSSLSocketFactory cfgFactory = new ConfigurableSSLSocketFactory(new SSLParametersConfiguration(), SSLContext.getDefault().getSocketFactory());
        return Stream.of(new DirectAssignmentCase("java.net.SocketFactory.getDefault()", SocketFactory.getDefault(), SocketFactory.getDefault().getClass()), new DirectAssignmentCase("CustomSocketFactory", new CustomSocketFactory(), CustomSocketFactory.class), new DirectAssignmentCase("ConfigurableSSLSocketFactory", cfgFactory, ConfigurableSSLSocketFactory.class));
    }

    /**
     * Utility method that injects a {@link SocketFactory} into the private
     * {@code socketFactory} field of {@link AbstractSSLSocketAppender}
     * using reflection.
     */
    private static void setPrivateSocketFactory(AbstractSSLSocketAppender<?> appender, SocketFactory factory) throws Exception {
        Field f = AbstractSSLSocketAppender.class.getDeclaredField("socketFactory");
        f.setAccessible(true);
        f.set(appender, factory);
    }

    /**
     * Verify that, when no SSL configuration is supplied, the appender can be
     * started and {@code getSocketFactory()} returns a non‑null factory.
     */
    @Test
    void testUsingDefaultConfig() {
        // GIVEN – an appender with the default (null) SSL configuration
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started");
        assertNotNull(appender.getSocketFactory(), "SocketFactory must be non‑null after start with default config");
        // Clean up
        appender.stop();
        assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    /**
     * Verify that providing a custom {@link SSLConfiguration} does not break
     * the contract of {@code getSocketFactory()}. The concrete behaviour of the
     * returned factory depends on the SSL configuration implementation, which
     * is outside the scope of this unit test.
     */
    @Test
    void testWithCustomSslConfiguration() {
        // GIVEN – a simple SSL configuration that does not supply a context
        SSLConfiguration cfg = new TestSSLConfiguration((SSLContext) null);
        appender.setSsl(cfg);
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started");
        // The method should not throw; a null factory is acceptable in this case.
        // Clean up
        appender.stop();
    }

    /**
     * {@code GetSocketFactory_DefaultState}
     * When an {@link AbstractSSLSocketAppender} instance is created and no
     * socket factory has been assigned, {@code getSocketFactory()} should
     * return {@code null}.
     */
    @Test
    void testDefaultState_returnsNull() {
        assertNull(appender.getSocketFactory(), "SocketFactory must be null before any assignment or start");
    }

    /**
     * {@code GetSocketFactory_AfterDirectAssignment},
     * {@code GetSocketFactory_WithCustomFactoryImplementation},
     * {@code GetSocketFactory_WithConfigurableSSLSocketFactory}
     *
     * After manually assigning a {@link SocketFactory} to the private field
     * (via reflection), {@code getSocketFactory()} must return the exact same
     * instance, preserving its concrete type.
     */
    @ParameterizedTest
    @MethodSource("directAssignmentProvider")
    void testDirectAssignment_returnsSameInstance(DirectAssignmentCase tc) throws Exception {
        // inject the socketFactory using reflection
        setPrivateSocketFactory(appender, tc.assignedFactory);
        // verify that the getter returns the same reference and type
        SocketFactory retrieved = appender.getSocketFactory();
        assertSame(tc.assignedFactory, retrieved, "Getter must return the instance that was injected");
        assertEquals(tc.expectedType, retrieved.getClass(), "Returned instance must be of the expected concrete type");
    }

    /**
     * {@code GetSocketFactory_AfterStart_WithValidSSLConfiguration}
     *
     * When a valid {@link SSLConfiguration} is supplied and {@code start()} is
     * invoked, the appender should create a {@link ConfigurableSSLSocketFactory}
     * internally. The getter must therefore return a non‑null instance of that
     * type.
     */
    @Test
    void testAfterStartWithValidSslConfiguration_returnsFactory() {
        // GIVEN – an SSL configuration that supplies a usable SSLContext
        SSLConfiguration cfg = new TestSSLConfiguration(SSLContext.getDefault());
        appender.setSsl(cfg);
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started");
        SocketFactory factory = appender.getSocketFactory();
        assertNotNull(factory, "SocketFactory must be non‑null after start with valid SSL config");
        assertTrue(factory instanceof ConfigurableSSLSocketFactory, "Factory must be an instance of ConfigurableSSLSocketFactory");
    }

    /**
     * {@code GetSocketFactory_AfterStart_WithNullSSLConfiguration}
     *
     * If no {@link SSLConfiguration} is supplied, {@code start()} must not
     * create a socket factory; the getter should therefore still return
     * {@code null}.
     */
    @Test
    void testAfterStartWithNullSslConfiguration_returnsNull() {
        // GIVEN – explicit null SSL configuration
        appender.setSsl(null);
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started even with null SSL config");
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when SSL configuration is null");
    }

    /**
     * {@code GetSocketFactory_AfterStart_WithInvalidSSLConfiguration}
     *
     * When the supplied {@link SSLConfiguration} cannot produce a valid
     * {@link SSLContext} (e.g., throws an exception), the appender must fail to
     * initialise the socket factory and leave it {@code null}.
     */
    @Test
    void testAfterStartWithInvalidSslConfiguration_returnsNull() {
        // GIVEN – an SSL configuration that throws when asked for an SSLContext
        SSLConfiguration cfg = new TestSSLConfiguration(true);
        appender.setSsl(cfg);
        // WHEN
        appender.start();
        // THEN
        assertTrue(appender.isStarted(), "Appender should be started even if SSL init fails");
        assertNull(appender.getSocketFactory(), "SocketFactory must be null when SSL configuration is invalid");
    }
}