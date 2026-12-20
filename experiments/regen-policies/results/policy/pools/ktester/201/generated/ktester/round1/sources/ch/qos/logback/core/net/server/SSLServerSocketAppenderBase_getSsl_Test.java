package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_getSsl_Test {

    /**
     * Shared executor used by the mock context.
     */
    private static java.util.concurrent.ExecutorService executor;

    /**
     * Mock context required by the appender base class.
     */
//     private MockContext context;

    /**
     * Concrete instance of the abstract base class used for testing.
     */
    private SSLServerSocketAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for testing the protected abstract methods.
     */
    @SuppressWarnings("rawtypes")
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for testing – the method is never invoked in these tests.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for testing – the method is never invoked in these tests.
            return null;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Create a thread‑pool executor that mimics the one used in the production tests.
        executor = ExecutorServiceUtil.newThreadPoolExecutor();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh context for each test.
        context = new ContextBase();
        // Instantiate a concrete subclass that provides the required abstract methods.
        appender = new InstrumentedSSLServerSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid thread leakage.
        appender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the shared executor.
        executor.shutdownNow();
    }

    /**
     * Uses reflection to set the private {@code ssl} field of the given appender to {@code null}.
     *
     * @param appender the instance whose field should be cleared
     * @throws Exception if reflection fails
     */
    private static void resetSslFieldToNull(SSLServerSocketAppenderBase<?> appender) throws Exception {
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        sslField.set(appender, null);
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper to get a private field via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    @Test
    void getSslCreatesNewConfigurationWhenNoneSet() {
        // When getSsl() is called for the first time, it should create a non‑null SSLConfiguration.
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull(cfg, "SSLConfiguration should be created lazily");
        // Subsequent calls must return the same instance (identity semantics).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame(cfg, secondCall, "Subsequent getSsl() calls must return the same instance");
    }

    @Test
    void setSslOverridesExistingConfiguration() {
        // Prepare a custom SSLConfiguration instance.
        SSLConfiguration customCfg = new SSLConfiguration();
        // Replace the internal configuration using the public setter.
        appender.setSsl(customCfg);
        // getSsl() must now return the instance we set, not a newly created one.
        SSLConfiguration returned = appender.getSsl();
        assertSame(customCfg, returned, "setSsl should replace the internal SSLConfiguration");
    }

    @Test
    void modificationOfReturnedConfigurationPersists() {
        // Obtain the configuration and modify a private field via reflection.
        SSLConfiguration cfg = appender.getSsl();
        setPrivateField(cfg, "keyStorePassword", "secret");
        // A subsequent call must see the same modification.
        SSLConfiguration again = appender.getSsl();
        assertSame(cfg, again, "Returned configuration should be the same instance");
        assertEquals("secret", getPrivateField(again, "keyStorePassword"), "Changes to the configuration must be reflected on later calls");
    }

    @Test
    void setSslWithNullCreatesNewConfigurationOnNextCall() {
        // Explicitly set the internal field to null.
        appender.setSsl(null);
        // The first call after setting null must lazily create a fresh instance.
        SSLConfiguration first = appender.getSsl();
        assertNotNull(first, "getSsl() should create a new instance after setSsl(null)");
        // Subsequent calls must return the same freshly created instance.
        SSLConfiguration second = appender.getSsl();
        assertSame(first, second, "Subsequent calls must return the same instance");
    }

    @Test
    void setSslOverwritesPreviouslyCreatedConfiguration() {
        // Trigger lazy creation of the default configuration.
        SSLConfiguration defaultCfg = appender.getSsl();
        // Create a custom configuration and replace the default.
        SSLConfiguration customCfg = new SSLConfiguration();
        customCfg.setProtocol("TLSv1.2");
        appender.setSsl(customCfg);
        // getSsl() must now return the custom instance, not the earlier default.
        SSLConfiguration afterSet = appender.getSsl();
        assertSame(customCfg, afterSet, "Custom configuration should replace the default one");
        assertNotSame(defaultCfg, afterSet, "The original default configuration must no longer be reachable");
    }

    @Test
    void concurrentLazyInitializationCreatesSingleInstance() throws Exception {
        // Ensure the internal ssl field is null before the test.
        resetSslFieldToNull(appender);
        int threadCount = 10;
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        List<Future<SSLConfiguration>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            futures.add(pool.submit(() -> {
                readyLatch.countDown();
                startLatch.await();
                return appender.getSsl();
            }));
        }
        readyLatch.await();
        startLatch.countDown();
        List<SSLConfiguration> results = new ArrayList<>();
        for (Future<SSLConfiguration> f : futures) {
            results.add(f.get(5, TimeUnit.SECONDS));
        }
        pool.shutdownNow();
        SSLConfiguration first = results.get(0);
        for (SSLConfiguration cfg : results) {
            assertSame(first, cfg, "All threads must receive the same SSLConfiguration instance");
        }
    }

    @Test
    void reflectionResetOfSslFieldCreatesNewInstance() throws Exception {
        // Set a custom configuration first.
        SSLConfiguration custom = new SSLConfiguration();
        custom.setProtocol("TLSv1.3");
        appender.setSsl(custom);
        assertSame(custom, appender.getSsl(), "Pre‑condition: custom config should be stored");
        // Force the private field to null via reflection.
        resetSslFieldToNull(appender);
        // Now getSsl() must lazily create a brand‑new instance, distinct from the custom one.
        SSLConfiguration newCfg = appender.getSsl();
        assertNotNull(newCfg, "A new SSLConfiguration should be created after reflection reset");
        assertNotSame(custom, newCfg, "The newly created configuration must differ from the previous custom one");
    }

    @Test
    void defaultSslConfigurationPropertySanityCheck() {
        // Fresh appender – no explicit configuration performed.
        SSLConfiguration cfg = appender.getSsl();
        // Verify that the object itself is non‑null.
        assertNotNull(cfg, "SSLConfiguration should not be null");
        // Default values as defined by SSLConfiguration (typically null).
        assertNull(cfg.getProtocol(), "Default protocol should be null");
        assertNull(cfg.getKeyStore(), "Default keystore should be null");
        assertNull(getPrivateField(cfg, "keyStorePassword"), "Default keystore password should be null");
        assertNull(cfg.getTrustStore(), "Default truststore should be null");
        assertNull(getPrivateField(cfg, "trustStorePassword"), "Default truststore password should be null");
    }
}