package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.ContextBase;
import javax.net.ssl.SSLSocketFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
// import ch.qos.logback.core.net.mock.MockContext;
// import ch.qos.logback.core.net.mock.MockContext;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_start_Test {

    @Mock
    SSLConfiguration mockSslConfig;

    @Mock
    SSLContext mockSslContext;

    @Mock
    SSLParametersConfiguration mockParameters;

    @Mock
    SocketFactory mockUnderlyingFactory;

//     private MockContext mockContext;

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * that exposes the protected {@code getSocketFactory()} for assertions
     * and captures error information.
     *
     * <p>The {@code startAppender()} method is protected in {@link AbstractSocketAppender}
     * and is invoked by {@code super.start()}. By providing a no‑op implementation
     * we can later stub it in tests that need to simulate a failure in the
     * superclass start logic.</p>
     */
    private static class TestAppender extends AbstractSSLSocketAppender<Object> {

        private final SSLConfiguration sslConfig;

        private String capturedErrorMessage;

        private Throwable capturedErrorThrowable;

        TestAppender(SSLConfiguration sslConfig) {
            this.sslConfig = sslConfig;
        }

        // ----------------------------------------------------------------- //
        // Required abstract members
        // ----------------------------------------------------------------- //
        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        // ----------------------------------------------------------------- //
        // SSLComponent contract
        // ----------------------------------------------------------------- //
        @Override
        public SSLConfiguration getSsl() {
            return sslConfig;
        }

        @Override
        public void setSsl(SSLConfiguration ssl) {
            // not used in these tests
        }

        // ----------------------------------------------------------------- //
        // Error handling – capture for verification
        // ----------------------------------------------------------------- //
        @Override
        public void addError(String msg, Throwable ex) {
            // must be public to match ContextAware
            this.capturedErrorMessage = msg;
            this.capturedErrorThrowable = ex;
            super.addError(msg, ex);
        }

        String getCapturedErrorMessage() {
            return capturedErrorMessage;
        }

        Throwable getCapturedErrorThrowable() {
            return capturedErrorThrowable;
        }

        // ----------------------------------------------------------------- //
        // Hook used by AbstractSocketAppender.start()
        // ----------------------------------------------------------------- //
        /**
         * In the real Logback hierarchy {@code AbstractSocketAppender.start()}
         * eventually calls a protected method named {@code startAppender()}.
         * Providing a no‑op implementation allows us to stub it in the
         * {@code start_superStartException} test.
         */
        protected void startAppender() {
            // default behaviour – do nothing
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        mockContext = new ContextBase();
        // Default stubbing – can be overridden in individual tests
        when(mockSslConfig.createContext(any(AbstractSSLSocketAppender.class))).thenReturn(mockSslContext);
        when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getSocketFactory()).thenReturn(mockUnderlyingFactory);
        // setContext on parameters does nothing – just avoid NPE
        doNothing().when(mockParameters).setContext(any());
        appender = new TestAppender(mockSslConfig);
        appender.setContext(mockContext);
    }

    @Test
    void startCreatesConfigurableSocketFactory() {
        // WHEN
        appender.start();
        // THEN
        SocketFactory sf = appender.getSocketFactory();
        assertNotNull(sf, "SocketFactory should have been created");
        assertTrue(sf instanceof ConfigurableSSLSocketFactory, "SocketFactory should be an instance of ConfigurableSSLSocketFactory");
    }

    @Test
    void startHandlesExceptionAndLeavesFactoryNull() {
        // GIVEN – make the SSL configuration blow up
        RuntimeException boom = new RuntimeException("boom");
        when(mockSslConfig.createContext(any(AbstractSSLSocketAppender.class))).thenThrow(boom);
        // WHEN
        appender.start();
        // THEN
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null after failure");
        assertEquals("boom", appender.getCapturedErrorMessage(), "The error message should be propagated");
        assertSame(boom, appender.getCapturedErrorThrowable(), "The original exception should be stored");
    }

    @Test
    void start_normal() {
        // WHEN
        appender.start();
        // THEN – a ConfigurableSSLSocketFactory must be created
        SocketFactory sf = appender.getSocketFactory();
        assertNotNull(sf, "SocketFactory should have been created");
        assertTrue(sf instanceof ConfigurableSSLSocketFactory, "SocketFactory should be an instance of ConfigurableSSLSocketFactory");
        // No error must have been recorded
        assertNull(appender.getCapturedErrorMessage(), "No error should be logged on successful start");
        assertNull(appender.getCapturedErrorThrowable(), "No throwable should be captured on successful start");
    }

    @Test
    void start_sslContextCreationException() {
        RuntimeException boom = new RuntimeException("boom");
        when(mockSslConfig.createContext(any(AbstractSSLSocketAppender.class))).thenThrow(boom);
        appender.start();
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null after SSL context creation failure");
        assertEquals("boom", appender.getCapturedErrorMessage(), "The error message should be propagated");
        assertSame(boom, appender.getCapturedErrorThrowable(), "The original exception should be stored");
    }

    @Test
    void start_parametersException() {
        IllegalStateException ex = new IllegalStateException("bad parameters");
        when(mockSslConfig.getParameters()).thenThrow(ex);
        appender.start();
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when parameters cannot be obtained");
        assertEquals("bad parameters", appender.getCapturedErrorMessage(), "Error message must match the thrown exception");
        assertSame(ex, appender.getCapturedErrorThrowable(), "Throwable must be the one thrown by getParameters()");
    }

    @Test
    void start_setContextException() {
        NullPointerException npe = new NullPointerException("null context");
        doThrow(npe).when(mockParameters).setContext(any());
        appender.start();
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when setContext fails");
        assertEquals("null context", appender.getCapturedErrorMessage(), "Error message must be the exception message");
        assertSame(npe, appender.getCapturedErrorThrowable(), "Captured throwable must be the one thrown by setContext");
    }

    @Test
    void start_nullSslConfiguration() {
        // Create an appender with a null SSL configuration
        TestAppender nullSslAppender = new TestAppender(null);
        nullSslAppender.setContext(mockContext);
        nullSslAppender.start();
        assertNull(nullSslAppender.getSocketFactory(), "SocketFactory must be null when SSL configuration is null");
        assertNotNull(nullSslAppender.getCapturedErrorMessage(), "An error message must be recorded");
        assertTrue(nullSslAppender.getCapturedErrorMessage().contains("null"), "Error message should indicate a null reference");
        assertTrue(nullSslAppender.getCapturedErrorThrowable() instanceof NullPointerException, "The captured throwable should be a NullPointerException");
    }

    @Test
    void start_nullAppenderContext() {
        // Force the appender's context to be null
        appender.setContext(null);
        // Simulate setContext throwing a NPE when a null context is passed
        NullPointerException npe = new NullPointerException("context is null");
        doThrow(npe).when(mockParameters).setContext(null);
        appender.start();
        assertNull(appender.getSocketFactory(), "SocketFactory must be null when the appender context is null");
        assertEquals("context is null", appender.getCapturedErrorMessage(), "Error message must reflect the exception from setContext");
        assertSame(npe, appender.getCapturedErrorThrowable(), "Captured throwable must be the NPE from setContext");
    }

    @Test
    void start_superStartException() throws Exception {
        // We cannot directly make AbstractSocketAppender.start() throw,
        // but we can subclass AbstractSSLSocketAppender and override a
        // protected hook that AbstractSocketAppender.start() calls.
        // In Logback's source, AbstractSocketAppender.start() eventually
        // invokes {@code startAppender()} – we mock that method via a spy.
        // Create a spy of the concrete TestAppender
        TestAppender spyAppender = Mockito.spy(new TestAppender(mockSslConfig));
        spyAppender.setContext(mockContext);
        // Stub the protected method that is called by super.start()
        doThrow(new RuntimeException("super start failure")).when(spyAppender).startAppender();
        // WHEN
        spyAppender.start();
        // THEN – socketFactory should have been created before the exception
        SocketFactory sf = spyAppender.getSocketFactory();
        assertNotNull(sf, "SocketFactory must be created even if super.start() fails");
        assertTrue(sf instanceof ConfigurableSSLSocketFactory, "Factory must be a ConfigurableSSLSocketFactory");
        // The exception from super.start() must be captured
        assertNotNull(spyAppender.getCapturedErrorMessage(), "An error message must be recorded when super.start() fails");
        assertTrue(spyAppender.getCapturedErrorMessage().contains("super start failure"));
        assertNotNull(spyAppender.getCapturedErrorThrowable(), "The throwable from super.start() must be captured");
        assertEquals("super start failure", spyAppender.getCapturedErrorThrowable().getMessage(), "Captured throwable message must match the simulated exception");
    }
}