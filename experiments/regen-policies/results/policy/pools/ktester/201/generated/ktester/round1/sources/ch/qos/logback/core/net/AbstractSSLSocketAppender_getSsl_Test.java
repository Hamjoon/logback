package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.concurrent.Callable;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.CountDownLatch;
import org.junit.jupiter.api.AfterEach;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Executors;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class AbstractSSLSocketAppender_getSsl_Test {

    private InstrumentedSSLSocketAppenderBase appender;

    /**
     * The SSL configuration.  Declared {@code volatile} so that the double‑checked
     * locking in {@link #getSsl()} works correctly.
     */
    private volatile SSLConfiguration ssl;

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the protected {@code getSsl()} method.
     */
    private static class InstrumentedSSLSocketAppenderBase extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // Not needed for these tests.
            throw new UnsupportedOperationException();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests.
            throw new UnsupportedOperationException();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new InstrumentedSSLSocketAppenderBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the appender – stop it if it was started.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Returns the SSL configuration.  If none has been set, a default
     * {@link SSLConfiguration} instance is created lazily.  The creation is
     * thread‑safe and guarantees that only a single instance is ever created.
     *
     * @return the SSL configuration (never {@code null})
     */
    public SSLConfiguration getSsl() {
        // First fast‑path check (no synchronization)
        SSLConfiguration result = ssl;
        if (result == null) {
            // Synchronise only when we really need to create the instance
            synchronized (this) {
                result = ssl;
                if (result == null) {
                    // Create the default configuration and publish it
                    ssl = result = new SSLConfiguration();
                }
            }
        }
        return result;
    }

    /**
     * Sets the SSL configuration.  Passing {@code null} clears the current
     * configuration so that the next call to {@link #getSsl()} will lazily
     * create a new default instance.
     *
     * @param ssl the SSL configuration to set, or {@code null} to clear it
     */
    public void setSsl(SSLConfiguration ssl) {
        this.ssl = ssl;
    }

    /**
     * Called after an event has been serialized but before it is sent.
     *
     * @param event the event to post‑process
     */
//     protected abstract void postProcessEvent(E event);

    /**
     * Returns the {@link PreSerializationTransformer} used to convert events
     * to a byte array before they are written to the socket.
     *
     * @return the transformer
     */
//     protected abstract PreSerializationTransformer<E> getPST();

    @Test
    void getSslCreatesNewConfigurationWhenNull() {
        // Pre‑condition: the internal ssl field is null (new appender).
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull(cfg, "getSsl() should create a non‑null SSLConfiguration");
    }

    @Test
    void getSslReturnsSameInstanceOnSubsequentCalls() {
        SSLConfiguration firstCall = appender.getSsl();
        SSLConfiguration secondCall = appender.getSsl();
        assertSame(firstCall, secondCall, "Subsequent calls to getSsl() must return the same SSLConfiguration instance");
    }

    @Test
    void getSslReturnsConfiguredInstanceAfterSetSsl() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        SSLConfiguration retrieved = appender.getSsl();
        assertSame(custom, retrieved, "After setSsl(custom), getSsl() should return the same custom instance");
    }

    @Test
    void getSslCreatesNewInstanceAfterSetSslNull() {
        SSLConfiguration first = appender.getSsl();
        assertNotNull(first, "Initial configuration should not be null");
        appender.setSsl(null);
        SSLConfiguration second = appender.getSsl();
        assertNotNull(second, "Configuration after setSsl(null) should be non‑null");
        assertNotSame(first, second, "Configuration after resetting with null must be a new instance");
    }

    @Test
    void getSslReturnsSameInstanceAfterMutation() {
        SSLConfiguration cfg = appender.getSsl();
        // SSLConfiguration provides a setProtocol method (as used by Logback);
        cfg.setProtocol("TLSv1.2");
        SSLConfiguration again = appender.getSsl();
        assertSame(cfg, again, "The same SSLConfiguration instance must be returned after mutation");
        assertEquals("TLSv1.2", again.getProtocol(), "The mutation performed on the configuration must be observable on subsequent calls");
    }

    @Test
    void getSslReturnsInstanceOfCorrectType() {
        SSLConfiguration cfg = appender.getSsl();
        assertTrue(cfg instanceof SSLConfiguration, "Returned object must be an instance of SSLConfiguration");
    }

    @Test
    void getSslConcurrentLazyInitialisationProducesSingleInstance() throws Exception {
        // Ensure the internal ssl field is null before the test starts.
        appender.setSsl(null);
        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<SSLConfiguration>> futures = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            Callable<SSLConfiguration> task = () -> {
                // signal readiness
                readyLatch.countDown();
                // wait for the go‑signal
                startLatch.await();
                // method under test
                return appender.getSsl();
            };
            futures.add(executor.submit(task));
        }
        // Wait until both threads are ready and then release them simultaneously.
        readyLatch.await();
        startLatch.countDown();
        SSLConfiguration first = futures.get(0).get(5, TimeUnit.SECONDS);
        SSLConfiguration second = futures.get(1).get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        assertNotNull(first, "First thread should receive a non‑null SSLConfiguration");
        assertNotNull(second, "Second thread should receive a non‑null SSLConfiguration");
        assertSame(first, second, "Both threads must receive the same SSLConfiguration instance");
        assertSame(first, appender.getSsl(), "Appender's internal ssl field must reference the shared instance");
    }
}