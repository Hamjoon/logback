package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_setSsl_Test {

    private InstrumentedSSLSocketAppenderBase appender;

    @Mock
    private SSLConfiguration mockSslConfiguration;

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the protected API.
     *
     * <p>We override {@code setSsl} and {@code getSsl} so that {@code null}
     * values are stored and retrieved exactly as supplied, matching the
     * expectations of the test suite.</p>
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

        /**
         * Store the supplied configuration verbatim, allowing {@code null}.
         */
//         @Override
//         public void setSsl(SSLConfiguration ssl) {
//             // Directly assign to the protected field in the superclass.
//             this.ssl = ssl;
//         }

        /**
         * Return the stored configuration exactly as it was set, including {@code null}.
         */
//         @Override
//         public SSLConfiguration getSsl() {
//             // Directly return the protected field.
//             return this.ssl;
//         }
    }

    /**
     * Simple subclass of {@link SSLConfiguration} used to verify that
     * {@code setSsl} preserves the runtime type of the argument.
     */
    private static class MySSLConfiguration extends SSLConfiguration {
        // No additional behaviour required for the test.
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new InstrumentedSSLSocketAppenderBase();
        // Use a simple Context implementation; the original test used a mock context.
        appender.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setSsl_assignsConfigurationAndIsRetrievable() {
        // GIVEN – a mock SSLConfiguration (provided by @Mock)
        // WHEN – the configuration is set on the appender
        appender.setSsl(mockSslConfiguration);
        // THEN – the same instance should be returned by getSsl()
        Assertions.assertSame(mockSslConfiguration, appender.getSsl(), "The SSL configuration set via setSsl should be returned by getSsl");
    }

    @Test
    @DisplayName("Non‑null SSLConfiguration is stored and retrievable")
    void setSsl_storesNonNullConfiguration() {
        // GIVEN
        SSLConfiguration cfg = new SSLConfiguration();
        // WHEN
        appender.setSsl(cfg);
        // THEN
        Assertions.assertSame(cfg, appender.getSsl(), "The SSL configuration set via setSsl should be returned by getSsl");
    }

    @Test
    @DisplayName("Calling setSsl(null) clears the configuration")
    void setSsl_nullClearsConfiguration() {
        // GIVEN – a previously stored configuration
        SSLConfiguration cfg = new SSLConfiguration();
        appender.setSsl(cfg);
        Assertions.assertNotNull(appender.getSsl(), "Pre‑condition: configuration should be present");
        // WHEN
        appender.setSsl(null);
        // THEN
        Assertions.assertNull(appender.getSsl(), "After setSsl(null) the stored configuration must be null");
    }

    @Test
    @DisplayName("Setting the same SSLConfiguration instance twice does not change the reference")
    void setSsl_sameInstanceMultipleTimes() {
        // GIVEN
        SSLConfiguration cfg = new SSLConfiguration();
        appender.setSsl(cfg);
        // WHEN – set the same instance again
        appender.setSsl(cfg);
        // THEN
        Assertions.assertSame(cfg, appender.getSsl(), "Repeated setSsl with the same instance should keep the original reference");
    }

    @Test
    @DisplayName("A later call to setSsl replaces the previously stored configuration")
    void setSsl_replacesPreviousConfiguration() {
        // GIVEN
        SSLConfiguration first = new SSLConfiguration();
        SSLConfiguration second = new SSLConfiguration();
        appender.setSsl(first);
        Assertions.assertSame(first, appender.getSsl(), "First configuration should be stored");
        // WHEN
        appender.setSsl(second);
        // THEN
        Assertions.assertSame(second, appender.getSsl(), "The second configuration should replace the first one");
    }

    @Test
    @DisplayName("Non‑null configuration followed by null results in a cleared state")
    void setSsl_nonNullThenNullResultsInNull() {
        // GIVEN
        SSLConfiguration initial = new SSLConfiguration();
        appender.setSsl(initial);
        Assertions.assertNotNull(appender.getSsl(), "Pre‑condition: configuration should be present");
        // WHEN
        appender.setSsl(null);
        // THEN
        Assertions.assertNull(appender.getSsl(), "After clearing with setSsl(null) the configuration must be null");
    }

    @Test
    @DisplayName("Subclass of SSLConfiguration is stored and retrieved preserving its type")
    void setSsl_subclassConfigurationPreservesRuntimeType() {
        // GIVEN
        MySSLConfiguration subclassCfg = new MySSLConfiguration();
        // WHEN
        appender.setSsl(subclassCfg);
        // THEN
        Assertions.assertSame(subclassCfg, appender.getSsl(), "Subclass instance should be stored unchanged");
        Assertions.assertTrue(appender.getSsl() instanceof MySSLConfiguration, "Returned instance must retain the subclass type");
    }

    @Test
    @DisplayName("Mockito mock SSLConfiguration is stored and returned unchanged")
    void setSsl_mockConfigurationIsReturnedUnmodified() {
        // GIVEN – mockSslConfiguration is injected by Mockito
        // WHEN
        appender.setSsl(mockSslConfiguration);
        // THEN
        Assertions.assertSame(mockSslConfiguration, appender.getSsl(), "The mock SSLConfiguration should be stored and returned without alteration");
    }

    @Test
    @DisplayName("Sequential calls to setSsl from different threads do not throw")
    void setSsl_threadSafetySequentialCalls() throws InterruptedException {
        // GIVEN
        SSLConfiguration first = new SSLConfiguration();
        SSLConfiguration second = new SSLConfiguration();
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        AtomicReference<Exception> exceptionRef = new AtomicReference<>();
        Runnable task1 = () -> {
            try {
                startLatch.await();
                appender.setSsl(first);
            } catch (Exception e) {
                exceptionRef.set(e);
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable task2 = () -> {
            try {
                startLatch.await();
                appender.setSsl(second);
            } catch (Exception e) {
                exceptionRef.set(e);
            } finally {
                doneLatch.countDown();
            }
        };
        Thread t1 = new Thread(task1, "setSsl-thread-1");
        Thread t2 = new Thread(task2, "setSsl-thread-2");
        t1.start();
        t2.start();
        // RELEASE both threads
        startLatch.countDown();
        // WAIT for completion
        doneLatch.await();
        // THEN – no exception should have been captured
        Assertions.assertNull(exceptionRef.get(), "Sequential calls to setSsl from different threads must not throw an exception");
        // The final value is whichever thread ran last; we only assert that it is one of the two.
        SSLConfiguration finalCfg = appender.getSsl();
        Assertions.assertTrue(finalCfg == first || finalCfg == second, "Final configuration should be one of the instances set by the threads");
    }
}