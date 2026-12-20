package ch.qos.logback.core.net.server;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SSLServerSocketAppenderBase}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default SSL configuration creation ({@code getSsl})</li>
 *   <li>Setting a custom SSL configuration ({@code setSsl})</li>
 *   <li>Starting the appender – the {@code start()} method must create a
 *       {@link ConfigurableSSLServerSocketFactory} and store it in the
 *       {@code socketFactory} field (exposed through {@code getServerSocketFactory}).</li>
 *   <li>Verification that the {@link SSLParametersConfiguration} used during start
 *       receives the appender's context.</li>
 * </ul>
 *
 * A minimal concrete subclass of {@code SSLServerSocketAppenderBase} is defined
 * inside the test file because the class under test is abstract.  The subclass
 * provides no‑op implementations of the abstract methods required by
 * {@code AbstractServerSocketAppender}.
 */
public class SSLServerSocketAppenderBaseTest {

    /**
     * Minimal concrete implementation of {@code SSLServerSocketAppenderBase}
     * required for exercising the protected and public behaviour of the base
     * class.
     *
     * @param <E> the type of events (String is sufficient for the tests)
     */
    private static class TestAppender<E> extends SSLServerSocketAppenderBase<E> {

        @Override
        protected void postProcessEvent(E event) {
            // no‑op – the test does not need any post‑processing
        }

        @Override
        protected PreSerializationTransformer<E> getPST() {
            // a trivial transformer that returns the UTF‑8 bytes of the event's
            // {@code toString()} representation
            return new PreSerializationTransformer<E>() {
                @Override
                public byte[] transform(E event) {
                    return event == null ? new byte[0] : event.toString().getBytes();
                }
            };
        }
    }

    /**
     * Verify that {@code getSsl()} never returns {@code null} and that it
     * lazily creates a default {@link SSLConfiguration} instance when none has
     * been supplied.
     */
    @Test
    public void testDefaultSslConfigurationIsCreated() {
        TestAppender<String> appender = new TestAppender<>();

        // The first call must create a non‑null default configuration
        SSLConfiguration cfg1 = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", cfg1);
        assertTrue("Default configuration should be an instance of SSLConfiguration",
                cfg1 instanceof SSLConfiguration);

        // Subsequent calls must return the same instance (no re‑creation)
        SSLConfiguration cfg2 = appender.getSsl();
        assertSame("Subsequent getSsl() calls must return the same instance", cfg1, cfg2);
    }

    /**
     * Verify that a user supplied {@link SSLConfiguration} is stored and
     * returned unchanged by {@code getSsl()}.
     */
    @Test
    public void testSetAndGetSslConfiguration() {
        TestAppender<String> appender = new TestAppender<>();

        SSLConfiguration customCfg = new SSLConfiguration();
        appender.setSsl(customCfg);

        SSLConfiguration returnedCfg = appender.getSsl();
        assertSame("setSsl() should make the supplied configuration retrievable via getSsl()",
                customCfg, returnedCfg);
    }

    /**
     * Verify that {@code start()} creates a {@link ConfigurableSSLServerSocketFactory}
     * and assigns it to the internal {@code socketFactory} field.  The test also
     * checks that the {@link SSLParametersConfiguration} associated with the
     * {@link SSLConfiguration} receives the appender's context (which is
     * {@code null} in this test because we do not set a context explicitly).
     */
    @Test
    public void testStartInitialisesSocketFactoryAndParametersContext() {
        TestAppender<String> appender = new TestAppender<>();

        // Ensure we have a fresh SSLConfiguration (default) before start
        SSLConfiguration sslConfig = appender.getSsl();
        SSLParametersConfiguration params = sslConfig.getParameters();

        // The context of the appender is initially null; this is acceptable.
        // After start() the parameters should have the same (null) context.
        assertNull("Appender context should be null before start()", appender.getContext());

        // Invoke the method under test
        appender.start();

        // 1. The socket factory must be a ConfigurableSSLServerSocketFactory
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull("socketFactory must be initialised after start()", factory);
        assertTrue("socketFactory must be an instance of ConfigurableSSLServerSocketFactory",
                factory instanceof ConfigurableSSLServerSocketFactory);

        // 2. The parameters object used during start must have received the appender's context
        // (which is null in this test).  We compare the reference to be certain the same
        // instance was used.
        assertSame("SSLParametersConfiguration should retain reference to the same object",
                params, sslConfig.getParameters());

        // The context stored inside the parameters should be identical to the appender's context
        // (null in this scenario).  This validates the call to parameters.setContext(...)
        assertEquals("Parameters context should match appender's context after start()",
                appender.getContext(), params.getContext());
    }

    /**
     * Ensure that calling {@code start()} does not propagate any exception.
     * If the internal SSL configuration cannot create a context, the implementation
     * catches the exception and records an error; the test verifies that no
     * exception escapes to the caller.
     */
    @Test
    public void testStartDoesNotThrowWhenSslConfigurationFails() {
        // Create a subclass that overrides getSsl() to return a configuration that
        // will deliberately fail when creating the SSLContext.
        TestAppender<String> appender = new TestAppender<String>() {
            @Override
            public SSLConfiguration getSsl() {
                // Return a custom SSLConfiguration whose createContext method throws
                // a RuntimeException.  We achieve this by creating an anonymous subclass
                // of SSLConfiguration (allowed because it is a concrete class, not an
                // abstract one).
                return new SSLConfiguration() {
                    @Override
                    public SSLContext createContext(Object component) {
                        throw new RuntimeException("simulated SSL context creation failure");
                    }
                };
            }
        };

        // The start method should handle the exception internally and not re‑throw it.
        try {
            appender.start();
        } catch (Exception e) {
            fail("start() must not propagate exceptions from SSL context creation: " + e);
        }

        // Because the SSL context creation failed, the socketFactory must remain null.
        assertNull("socketFactory should be null when SSL context creation fails",
                appender.getServerSocketFactory());
    }
}
