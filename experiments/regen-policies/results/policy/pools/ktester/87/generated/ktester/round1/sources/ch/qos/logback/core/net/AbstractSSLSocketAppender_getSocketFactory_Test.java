package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_getSocketFactory_Test {

    /**
     * Minimal mock context required by the appender.
     */
//     private MockContext context;

    /**
     * Concrete instance of the abstract class under test.
     */
    private InstrumentedSSLSocketAppenderBase appender;

    /**
     * Concrete subclass required to instantiate the abstract {@link AbstractSSLSocketAppender}.
     * The abstract methods are deliberately left unsupported because they are not
     * relevant for the {@code getSocketFactory()} tests.
     */
    private static class InstrumentedSSLSocketAppenderBase extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for socket factory tests");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for socket factory tests");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use ContextBase as a lightweight stand‑in for a real Context.
        context = new ContextBase();
        appender = new InstrumentedSSLSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /**
     * Verify that, with the default (no SSL configuration), the appender can be
     * started and a non‑null {@link javax.net.SocketFactory} is returned.
     */
    @Test
    void getSocketFactory_returnsNonNullWithDefaultConfig() {
        // When
        appender.start();
        // Then
        Assertions.assertTrue(appender.isStarted(), "Appender should be started");
        Assertions.assertNotNull(appender.getSocketFactory(), "SocketFactory must not be null after start with default config");
        // Clean up
        appender.stop();
        Assertions.assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    /**
     * Verify that providing an explicit {@link SSLConfiguration} does not break
     * the contract of {@code getSocketFactory()}. The concrete SSL configuration
     * implementation is not exercised – we only ensure that the method still
     * returns a non‑null factory after start.
     */
    @Test
    void getSocketFactory_returnsNonNullWhenSslConfigured() {
        // Given: a minimal SSLConfiguration (the real class is part of Logback;
        // we use the concrete implementation because it has a no‑arg constructor).
        SSLConfiguration sslConfig = new SSLConfiguration();
        appender.setSsl(sslConfig);
        // When
        appender.start();
        // Then
        Assertions.assertTrue(appender.isStarted(), "Appender should be started");
        Assertions.assertNotNull(appender.getSocketFactory(), "SocketFactory must not be null after start with SSL configuration");
        // Clean up
        appender.stop();
        Assertions.assertFalse(appender.isStarted(), "Appender should be stopped");
    }

    /**
     * Verify the initial state: before {@code start()} is called the
     * {@code socketFactory} field has never been set, therefore
     * {@link #getSocketFactory()} must return {@code null}.
     */
    @Test
    void getSocketFactory_returnsNullBeforeStart() {
        // No start() invocation – we are checking the freshly created appender.
        Assertions.assertFalse(appender.isStarted(), "Appender should not be started before explicit start()");
        Assertions.assertNull(appender.getSocketFactory(), "SocketFactory must be null before the appender is started");
    }
}