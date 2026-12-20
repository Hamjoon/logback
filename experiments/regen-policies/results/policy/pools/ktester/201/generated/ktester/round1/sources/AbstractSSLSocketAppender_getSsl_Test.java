package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_getSsl_Test {

    private InstrumentedSSLSocketAppenderBase appender;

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

    @Test
    void getSslCreatesNewConfigurationWhenNull() {
        // Pre‑condition: the internal ssl field is null (new appender).
        // When
        SSLConfiguration cfg = appender.getSsl();
        // Then
        assertNotNull(cfg, "getSsl() should create a non‑null SSLConfiguration");
    }

    @Test
    void getSslReturnsSameInstanceOnSubsequentCalls() {
        // When
        SSLConfiguration firstCall = appender.getSsl();
        SSLConfiguration secondCall = appender.getSsl();
        // Then
        assertSame(firstCall, secondCall, "Subsequent calls to getSsl() must return the same SSLConfiguration instance");
    }

    @Test
    void getSslReturnsConfiguredInstanceAfterSetSsl() {
        // Given a custom configuration
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        // When
        SSLConfiguration retrieved = appender.getSsl();
        // Then
        assertSame(custom, retrieved, "After setSsl(custom), getSsl() should return the same custom instance");
    }

    @Test
    void getSslCreatesNewInstanceAfterSetSslNull() {
        // Arrange: obtain an initial configuration and remember it.
        SSLConfiguration first = appender.getSsl();
        assertNotNull(first, "Initial configuration should not be null");
        // Act: reset the internal field by calling setSsl(null)
        appender.setSsl(null);
        // Assert: a subsequent call must lazily create a *new* instance.
        SSLConfiguration second = appender.getSsl();
        assertNotNull(second, "Configuration after setSsl(null) should be non‑null");
        assertNotSame(first, second, "Configuration after resetting with null must be a new instance");
    }

    @Test
    void getSslReturnsSameInstanceAfterMutation() {
        // Obtain the configuration and mutate it.
        SSLConfiguration cfg = appender.getSsl();
        // SSLConfiguration provides a setProtocol method (as used by Logback);
        // if the method does not exist the test will fail at compile time,
        // which is acceptable because the production class does expose it.
        cfg.setProtocol("TLSv1.2");
        // Retrieve again and verify that the same instance (with the mutation) is returned.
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
        // Each task waits until all are ready, then calls getSsl().
        for (int i = 0; i < threadCount; i++) {
            Callable<SSLConfiguration> task = () -> {
                // signal readiness
                readyLatch.countDown();
                // wait for the go‑signal
                startLatch.await();
                // the method under test
                return appender.getSsl();
            };
            futures.add(executor.submit(task));
        }
        // Wait until both threads are ready.
        readyLatch.await();
        // Release them simultaneously.
        startLatch.countDown();
        // Collect results.
        SSLConfiguration first = futures.get(0).get(5, TimeUnit.SECONDS);
        SSLConfiguration second = futures.get(1).get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        // Both references must be non‑null and identical.
        assertNotNull(first, "First thread should receive a non‑null SSLConfiguration");
        assertNotNull(second, "Second thread should receive a non‑null SSLConfiguration");
        assertSame(first, second, "Both threads must receive the same SSLConfiguration instance");
        // The appender's internal field must also reference that single instance.
        assertSame(first, appender.getSsl(), "Appender's internal ssl field must reference the shared instance");
    }
}
