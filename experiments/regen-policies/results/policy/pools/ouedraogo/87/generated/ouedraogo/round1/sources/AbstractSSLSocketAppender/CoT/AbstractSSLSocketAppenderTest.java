package ch.qos.logback.core.net;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AbstractSSLSocketAppender}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public API extraction and basic sanity checks.</li>
 *   <li>Edge‑case handling, especially error handling in {@code start()}.</li>
 *   <li>Correct lazy initialisation of the {@code SSLConfiguration}.</li>
 *   <li>Behaviour of {@code setSsl(..)} / {@code getSsl()}.</li>
 * </ul>
 *
 * A tiny concrete subclass is created inside the test because {@code AbstractSSLSocketAppender}
 * is abstract. The subclass provides no‑op implementations for the abstract methods.
 */
public class AbstractSSLSocketAppenderTest {

    /** Simple concrete implementation used for testing. */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op – not needed for these tests
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not used in the current test suite
        }
    }

    /** A deliberately broken SSLConfiguration that throws from {@code createContext}. */
    private static class BadSSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object component) throws Exception {
            throw new Exception("simulated SSL context creation failure");
        }

        @Override
        public SSLParametersConfiguration getParameters() {
            // return a minimal parameters object – it will never be used because
            // createContext already throws.
            return new SSLParametersConfiguration();
        }
    }

    private TestAppender appender;
    private Context testContext;

    @Before
    public void setUp() {
        // a real Context implementation from Logback core – it provides a
        // functional StatusManager that the appender can use.
        testContext = new ContextBase();

        appender = new TestAppender();
        appender.setContext(testContext);
    }

    @After
    public void tearDown() {
        if (appender.isStarted()) {
            appender.stop();
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public API extraction – basic sanity checks                        */
    /* --------------------------------------------------------------------- */

    /**
     * Verifies that {@code getSsl()} returns a non‑null default configuration
     * when none has been set.
     */
    @Test
    public void testGetSslCreatesDefaultWhenNull() {
        // At this point no configuration has been supplied.
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created lazily", cfg);
    }

    /**
     * Checks that a configuration supplied via {@code setSsl(..)} is the same
     * instance returned by {@code getSsl()}.
     */
    @Test
    public void testSetAndGetSsl() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Getter must return the instance set by setter", custom, appender.getSsl());
    }

    /**
     * After a successful {@code start()}, the socket factory must be a
     * {@link ConfigurableSSLSocketFactory} and the appender must be marked as
     * started.
     */
    @Test
    public void testStartInitialisesSocketFactory() {
        // No explicit SSLConfiguration – the default one will be used.
        appender.start();

        assertTrue("Appender should be started after successful start()", appender.isStarted());

        SocketFactory sf = appender.getSocketFactory();
        assertNotNull("SocketFactory must be initialised", sf);
        assertTrue("SocketFactory must be a ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Edge‑case / exception handling tests                              */
    /* --------------------------------------------------------------------- */

    /**
     * When the SSL configuration cannot create an {@link SSLContext},
     * the appender must handle the exception, not start, and leave the
     * socket factory unset.
     */
    @Test
    public void testStartHandlesSslConfigurationException() {
        appender.setSsl(new BadSSLConfiguration());

        appender.start();

        // The exception is caught inside start(); the appender should not be started.
        assertFalse("Appender must not be started after SSL failure", appender.isStarted());

        // The socket factory should remain null because creation never succeeded.
        assertNull("SocketFactory must stay null after failure", appender.getSocketFactory());

        // The error should have been recorded in the status manager.
        // We simply verify that at least one status entry exists.
        assertTrue("An error status should have been added",
                testContext.getStatusManager().getCount() > 0);
    }

    /**
     * Verify that calling {@code start()} twice does not recreate a new
     * socket factory – the same instance is retained.
     */
    @Test
    public void testStartIdempotence() {
        appender.start();
        SocketFactory firstFactory = appender.getSocketFactory();
        assertNotNull(firstFactory);

        // second start – should be a no‑op because the appender is already started
        appender.start();
        SocketFactory secondFactory = appender.getSocketFactory();

        assertSame("SocketFactory instance must be unchanged after a second start()", firstFactory, secondFactory);
    }

    /**
     * Ensure that {@code getSsl()} always returns a non‑null object even after
     * {@code start()} has been called (i.e. the lazy initialisation does not break
     * after the lifecycle has begun).
     */
    @Test
    public void testGetSslAfterStart() {
        appender.start();
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull("SSLConfiguration must still be non‑null after start()", cfg);
    }
}
