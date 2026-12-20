package ch.qos.logback.core.net;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AbstractSSLSocketAppender}.
 *
 * The tests cover:
 * <ul>
 *   <li>default SSL configuration creation</li>
 *   <li>setting and retrieving a custom SSL configuration</li>
 *   <li>successful {@code start()} – socket factory creation and context propagation</li>
 *   <li>error handling in {@code start()} when SSL context creation fails</li>
 * </ul>
 *
 * A concrete subclass {@code TestAppender} is defined inside the test file
 * to satisfy the abstract contract of {@link AbstractSSLSocketAppender}.
 */
public class AbstractSSLSocketAppenderTest {

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the protected behaviour.
     */
    private static class TestAppender extends AbstractSSLSocketAppender<String> {

        @Override
        protected void postProcessEvent(String event) {
            // No‑op for testing
        }

        @Override
        protected PreSerializationTransformer<String> getPST() {
            // Not needed for the current test suite
            return null;
        }
    }

    private TestAppender appender;
    private Context mockContext;
    private SSLParametersConfiguration parameters;

    @Before
    public void setUp() {
        appender = new TestAppender();
        mockContext = mock(Context.class);
        when(mockContext.getStatusManager()).thenReturn(mock(StatusManager.class));
        appender.setContext(mockContext);

        // a real parameters object – we will inspect its context later
        parameters = new SSLParametersConfiguration();
    }

    /**
     * Verify that when no SSL configuration has been supplied,
     * {@link AbstractSSLSocketAppender#getSsl()} creates a default instance.
     */
    @Test
    public void testDefaultSslConfigurationCreated() {
        // The appender has not been given an SSL configuration yet.
        SSLConfiguration sslConfig = appender.getSsl();
        assertNotNull("Default SSLConfiguration should be created", sslConfig);
        // Subsequent calls must return the same instance (cached)
        assertSame("Subsequent getSsl() calls should return the same object",
                sslConfig, appender.getSsl());
    }

    /**
     * Verify that a custom SSL configuration set via {@code setSsl}
     * is returned unchanged by {@code getSsl}.
     */
    @Test
    public void testSetAndGetSsl() {
        SSLConfiguration customSsl = new SSLConfiguration();
        appender.setSsl(customSsl);
        assertSame("getSsl() should return the configuration that was set",
                customSsl, appender.getSsl());
    }

    /**
     * Successful start:
     * <ul>
     *   <li>SSLConfiguration#createContext returns a mock SSLContext</li>
     *   <li>SSLConfiguration#getParameters returns a real parameters object</li>
     *   <li>After start, the socket factory is a {@link ConfigurableSSLSocketFactory}</li>
     *   <li>The parameters object receives the appender's context</li>
     *   <li>The appender's life‑cycle state is started</li>
     * </ul>
     */
    @Test
    public void testStartInitializesSocketFactoryAndContext() throws Exception {
        // Mock SSLConfiguration to control its behaviour
        SSLConfiguration mockedSsl = mock(SSLConfiguration.class);
        SSLContext mockedContext = mock(SSLContext.class);
        // Mock delegate socket factory from SSLContext
        javax.net.ssl.SSLSocketFactory delegateFactory = mock(javax.net.ssl.SSLSocketFactory.class);
        when(mockedContext.getSocketFactory()).thenReturn(delegateFactory);

        // Stub the methods used in start()
        when(mockedSsl.createContext(appender)).thenReturn(mockedContext);
        when(mockedSsl.getParameters()).thenReturn(parameters);

        // Install the mocked configuration
        appender.setSsl(mockedSsl);

        // Before start, socket factory must be null
        assertNull("SocketFactory should be null before start()", appender.getSocketFactory());

        // Trigger start
        appender.start();

        // Verify that the socket factory is now a ConfigurableSSLSocketFactory
        SocketFactory sf = appender.getSocketFactory();
        assertNotNull("SocketFactory must be created after start()", sf);
        assertTrue("SocketFactory should be an instance of ConfigurableSSLSocketFactory",
                sf instanceof ConfigurableSSLSocketFactory);

        // Verify that the parameters object received the appender's context
        assertSame("SSLParametersConfiguration should have the same Context as the appender",
                mockContext, parameters.getContext());

        // The appender should be marked as started (super.start() was called)
        assertTrue("Appender should be started after successful start()", appender.isStarted());
    }

    /**
     * Error handling during start:
     * <ul>
     *   <li>SSLConfiguration#createContext throws an exception</li>
     *   <li>Appender must not be started</li>
     *   <li>An error must be reported via {@code addError}</li>
     * </ul>
     */
    @Test
    public void testStartHandlesExceptionAndReportsError() throws Exception {
        // Mock SSLConfiguration to throw when createContext is invoked
        SSLConfiguration brokenSsl = mock(SSLConfiguration.class);
        RuntimeException creationException = new RuntimeException("forced failure");
        when(brokenSsl.createContext(appender)).thenThrow(creationException);
        // getParameters will not be called, but we provide a dummy to avoid NPE
        when(brokenSsl.getParameters()).thenReturn(new SSLParametersConfiguration());

        appender.setSsl(brokenSsl);

        // Capture the status manager to verify that addError was called
        StatusManager mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Invoke start – it should catch the exception and call addError
        appender.start();

        // The appender must not be started because super.start() was never reached
        assertFalse("Appender must not be started after exception in start()", appender.isStarted());

        // Verify that addError was invoked with the exception message and the exception itself
        // addError ultimately forwards to the StatusManager; we capture the call via the mock.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, atLeastOnce()).add(statusCaptor.capture());

        // Find a Status that represents the error we expect
        List<Status> captured = statusCaptor.getAllValues();
        boolean found = captured.stream()
                .anyMatch(s -> s.getMessage().contains("forced failure"));
        assertTrue("An error status containing the exception message should be recorded", found);
    }

    /**
     * Verify that {@code getSocketFactory()} returns the same instance that was
     * set during {@code start()}, and that it remains {@code null} if {@code start()}
     * fails.
     */
    @Test
    public void testGetSocketFactoryBehaviour() throws Exception {
        // First, a successful start
        SSLConfiguration sslSuccess = mock(SSLConfiguration.class);
        SSLContext ctxSuccess = mock(SSLContext.class);
        when(ctxSuccess.getSocketFactory()).thenReturn(mock(javax.net.ssl.SSLSocketFactory.class));
        when(sslSuccess.createContext(appender)).thenReturn(ctxSuccess);
        when(sslSuccess.getParameters()).thenReturn(new SSLParametersConfiguration());
        appender.setSsl(sslSuccess);
        appender.start();

        SocketFactory createdFactory = appender.getSocketFactory();
        assertNotNull("Factory should be non‑null after successful start", createdFactory);

        // Now, reset the appender and cause start to fail
        appender.stop(); // ensure clean state
        // replace with a failing configuration
        SSLConfiguration sslFail = mock(SSLConfiguration.class);
        when(sslFail.createContext(appender)).thenThrow(new RuntimeException("boom"));
        when(sslFail.getParameters()).thenReturn(new SSLParametersConfiguration());
        appender.setSsl(sslFail);
        appender.start();

        // After a failing start, the factory must be null again
        assertNull("Factory must be null after a failed start", appender.getSocketFactory());
    }
}
