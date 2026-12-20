package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_setSsl_Test {

//     private MockContext context;

    private SSLServerSocketAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for testing the protected abstract methods.
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh context and appender for each test
        // a simple concrete Context implementation
        context = new ContextBase();
        appender = new InstrumentedSSLServerSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the appender to release any resources it may have acquired
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setSslShouldStoreConfiguration() {
        // given
        SSLConfiguration sslConfig = new SSLConfiguration();
        // when
        appender.setSsl(sslConfig);
        // then
        assertSame(sslConfig, appender.getSsl(), "The SSL configuration set via setSsl should be returned by getSsl");
    }

    @Test
    void testSetSslAllowsNull() {
        // given: first set a non‑null configuration to ensure it is cleared later
        SSLConfiguration first = new SSLConfiguration();
        appender.setSsl(first);
        assertNotNull(appender.getSsl(), "Pre‑condition: ssl should be non‑null");
        // when: set null
        appender.setSsl(null);
        // then: getSsl should return null
        assertNull(appender.getSsl(), "Calling setSsl(null) should clear the stored configuration");
    }

    @Test
    void testSetSslOverridesPreviousValue() {
        // first assignment
        SSLConfiguration firstSslConfig = new SSLConfiguration();
        appender.setSsl(firstSslConfig);
        assertSame(firstSslConfig, appender.getSsl(), "First assignment should be stored correctly");
        // second assignment – should replace the first one
        SSLConfiguration secondSslConfig = new SSLConfiguration();
        appender.setSsl(secondSslConfig);
        assertSame(secondSslConfig, appender.getSsl(), "Second assignment should replace the previous configuration");
        assertNotSame(firstSslConfig, appender.getSsl(), "The original configuration should no longer be referenced");
    }

    @Test
    void testSetSslWithImmutableConfiguration() {
        // An SSLConfiguration instance that we treat as immutable (no mutation performed by setSsl)
        SSLConfiguration immutableSslConfig = new SSLConfiguration();
        // when: set the immutable configuration
        assertDoesNotThrow(() -> appender.setSsl(immutableSslConfig), "setSsl should not attempt to modify the supplied SSLConfiguration");
        // then: the same instance must be returned by getSsl()
        assertSame(immutableSslConfig, appender.getSsl(), "Immutable configuration should be stored unchanged");
    }

    @Test
    void testSetSslThreadSafetySimulation() throws Exception {
        // Two distinct configurations that will be set from separate threads
        SSLConfiguration configFromThread1 = new SSLConfiguration();
        SSLConfiguration configFromThread2 = new SSLConfiguration();
        // Latch to make both threads start the setSsl call at the same time
        CountDownLatch startLatch = new CountDownLatch(1);
        // Latch to wait for both threads to finish
        CountDownLatch doneLatch = new CountDownLatch(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        // Thread 1: sleeps a little longer, therefore finishes *after* thread 2
        executor.submit(() -> {
            try {
                startLatch.await();
                Thread.sleep(50);
                appender.setSsl(configFromThread1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        // Thread 2: sleeps less, finishes earlier
        executor.submit(() -> {
            try {
                startLatch.await();
                Thread.sleep(10);
                appender.setSsl(configFromThread2);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                doneLatch.countDown();
            }
        });
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to complete
        doneLatch.await();
        // Shutdown the executor used for the test
        executor.shutdownNow();
        // The last thread to complete was Thread 1, therefore its configuration should be stored
        assertSame(configFromThread1, appender.getSsl(), "After concurrent setSsl calls, the configuration set by the thread that finishes last should be retained");
    }
}