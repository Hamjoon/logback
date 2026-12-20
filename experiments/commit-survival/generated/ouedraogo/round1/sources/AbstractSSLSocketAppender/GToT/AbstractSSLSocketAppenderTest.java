package ch.qos.logback.core.net;
import ch.qos.logback.core.spi.PreSerializationTransformer;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import java.security.NoSuchAlgorithmException;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AbstractSSLSocketAppender}.
 *
 * The suite covers:
 * <ul>
 *   <li>Public API contract (getSsl, setSsl, start, protected getSocketFactory)</li>
 *   <li>Typical usage – a successful start creates a {@link ConfigurableSSLSocketFactory}</li>
 *   <li>Edge cases – default SSL configuration, setting {@code null}, and a faulty SSL configuration</li>
 *   <li>Exception handling – start must swallow exceptions and leave the appender stopped</li>
 * </ul>
 *
 * No external mocking frameworks are used; concrete subclasses are created only
 * where the abstract class requires it.
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of the abstract class.
     * The abstract methods are no‑ops because the tests focus on the
     * SSL‑related behaviour of the base class.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {
        @Override
        protected void postProcessEvent(String event) {
            // no‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            return null; // not needed for these tests
        }

        /** Expose the protected {@code getSocketFactory()} for assertions. */
        SocketFactory exposeGetSocketFactory() {
            return super.getSocketFactory();
        }
    }

    /**
     * A deliberately broken {@link SSLConfiguration} that throws an exception
     * when {@code createContext(..)} is invoked.  This allows us to verify that
     * {@code AbstractSSLSocketAppender.start()} handles failures correctly.
     */
    private static class FaultySSLConfiguration extends SSLConfiguration {
        @Override
        public SSLContext createContext(Object caller) throws Exception {
            throw new Exception("forced SSL context creation failure");
        }

        /** The default implementation returns a non‑null {@link SSLParametersConfiguration}. */
        @Override
        public SSLParametersConfiguration getParameters() {
            // Use the normal parameters – they are never consulted because
            // createContext() always fails.
            return super.getParameters();
        }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public getter for the SSL configuration – default handling          */
    /* --------------------------------------------------------------------- */
    @Test
    public void getSsl_returnsDefaultWhenNotSet() {
        TestAppender appender = new TestAppender();
        SSLConfiguration cfg = appender.getSsl(); // should lazily create a default config
        assertNotNull("Default SSLConfiguration must not be null", cfg);
        assertTrue("Returned object must be an instance of SSLConfiguration",
                cfg instanceof SSLConfiguration);
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Public setter/getter round‑trip                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void setSsl_thenGetSsl_returnsSameInstance() {
        TestAppender appender = new TestAppender();
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame("Getter must return the same instance that was set", custom, appender.getSsl());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Setting a null SSL configuration should restore the default lazy  */
    /* --------------------------------------------------------------------- */
    @Test
    public void setSsl_null_thenGetSsl_createsNewDefault() {
        TestAppender appender = new TestAppender();
        // first obtain a default instance
        SSLConfiguration first = appender.getSsl();
        // now set null explicitly
        appender.setSsl(null);
        SSLConfiguration after = appender.getSsl();
        assertNotNull("After setting null, getSsl() must create a new default configuration", after);
        assertNotSame("A new default instance must be created after null assignment", first, after);
    }

    /* --------------------------------------------------------------------- */
    /* 4.  Successful start – verifies socket factory creation and started  */
    /* --------------------------------------------------------------------- */
    @Test
    public void start_createsConfigurableSSLSocketFactory_andStartsAppender() throws NoSuchAlgorithmException {
        TestAppender appender = new TestAppender();

        // A real Context is not required for this test, but providing one
        // makes the internal call to parameters.setContext(getContext()) safe.
        Context ctx = new ContextBase();
        appender.setContext(ctx);

        // Ensure no factory exists before start()
        assertNull("SocketFactory must be null before start()", appender.exposeGetSocketFactory());

        appender.start();

        // After a successful start the protected field must hold a ConfigurableSSLSocketFactory
        SocketFactory sf = appender.exposeGetSocketFactory();
        assertNotNull("SocketFactory must be non‑null after start()", sf);
        assertTrue("SocketFactory must be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);
        // The appender's life‑cycle flag should be true
        assertTrue("Appender must report isStarted() == true after successful start", appender.isStarted());
    }

    /* --------------------------------------------------------------------- */
    /* 5.  start() with a faulty SSL configuration – error handling          */
    /* --------------------------------------------------------------------- */
    @Test
    public void start_withFaultySsl_addsError_andLeavesAppenderStopped() {
        TestAppender appender = new TestAppender();

        // Install the faulty configuration
        appender.setSsl(new FaultySSLConfiguration());

        // No factory should exist before start()
        assertNull(appender.exposeGetSocketFactory());

        // Invoke start(); the method catches the exception internally
        appender.start();

        // The socket factory must still be null because creation failed
        assertNull("SocketFactory must remain null after a failed start()", appender.exposeGetSocketFactory());

        // The appender must not be marked as started
        assertFalse("Appender must report isStarted() == false after failed start", appender.isStarted());

        // Verify that an error status was recorded – the concrete StatusManager
        // implementation (ContextBase) stores statuses in a list.
        ContextBase ctx = (ContextBase) appender.getContext();
        assertNotNull("Context must be present (set by the base class)", ctx);
        assertTrue("At least one error status must have been added",
                ctx.getStatusManager().getCopyOfStatusList().stream()
                        .anyMatch(s -> s.getLevel() == ch.qos.logback.core.status.Status.ERROR));
    }

    /* --------------------------------------------------------------------- */
    /* 6.  getSocketFactory() before start() must return null                  */
    /* --------------------------------------------------------------------- */
    @Test
    public void getSocketFactory_beforeStart_returnsNull() {
        TestAppender appender = new TestAppender();
        assertNull("SocketFactory should be null before the appender is started",
                appender.exposeGetSocketFactory());
    }
}
