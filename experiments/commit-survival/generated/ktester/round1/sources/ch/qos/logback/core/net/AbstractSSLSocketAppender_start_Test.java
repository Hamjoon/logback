package ch.qos.logback.core.net;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLSocketFactory;
import ch.qos.logback.core.ContextBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.mockito.ArgumentMatchers.any;
import org.mockito.MockedConstruction;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_start_Test {

    // --------------------------------------------------------------------- mocks
    @Mock
    SSLConfiguration mockSslConfig;

    @Mock
    SSLParametersConfiguration mockParameters;

    @Mock
    SSLContext mockSslContext;

    @Mock
    SocketFactory mockSocketFactory;

    // ----------------------------------------------------------------- test subject
    private InstrumentedSSLSocketAppenderBase appender;

    // Use the concrete SSLSocketFactory type expected from SSLContext#getSocketFactory()
    @Mock
    SSLSocketFactory mockSslSocketFactory;

    /**
     * Concrete implementation of {@link AbstractSSLSocketAppender} used for
     * testing. It records any calls to {@code addError(..)} so that the test
     * suite can assert on error handling.
     */
    private static class InstrumentedSSLSocketAppenderBase extends AbstractSSLSocketAppender<Object> {

        private final List<Throwable> recordedErrors = new ArrayList<>();

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for start() tests");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for start() tests");
        }

        /**
         * Capture errors instead of delegating only to the superclass.
         */
        @Override
        public void addError(String msg, Throwable ex) {
            recordedErrors.add(ex);
            super.addError(msg, ex);
        }

        /**
         * Expose recorded errors for assertions.
         */
        List<Throwable> getRecordedErrors() {
            return recordedErrors;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // create a fresh appender for each test
        appender = new InstrumentedSSLSocketAppenderBase();
        appender.setContext(new ContextBase());
        // default happy‑path stubbing
        when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
        when(mockSslConfig.getParameters()).thenReturn(mockParameters);
        when(mockSslContext.getSocketFactory()).thenReturn(mockSslSocketFactory);
        // setContext is void – we just let it run without side‑effects
        doNothing().when(mockParameters).setContext(any());
        // inject the mock SSL configuration
        appender.setSsl(mockSslConfig);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests
        clearInvocations(mockSslConfig, mockParameters, mockSslContext, mockSslSocketFactory);
    }

    @Test
    void start_WithSslConfiguration_InitialisesSocketFactory() {
        // WHEN
        appender.start();
        // THEN – a ConfigurableSSLSocketFactory is created and stored
        SocketFactory sf = appender.getSocketFactory();
        assertNotNull(sf, "SocketFactory should have been created");
        assertTrue(sf instanceof ConfigurableSSLSocketFactory, "SocketFactory should be a ConfigurableSSLSocketFactory");
        // verify collaboration
        verify(mockParameters, times(1)).setContext(appender.getContext());
        verify(mockSslContext, times(1)).getSocketFactory();
        // no error should have been recorded
        assertTrue(appender.getRecordedErrors().isEmpty(), "No errors should be added on successful start");
    }

    @Test
    void start_WithoutSslConfiguration_UsesDefaultBehaviour() {
        // GIVEN – a fresh appender with no SSL configuration (null)
        appender = new InstrumentedSSLSocketAppenderBase();
        appender.setContext(new ContextBase());
        // WHEN – start should not throw and should still create a SocketFactory
        assertDoesNotThrow(() -> appender.start());
        // THEN
        assertNotNull(appender.getSocketFactory(), "Even without SSL configuration a SocketFactory should be available");
    }

    // --------------------------------------------------------------------- null SSL configuration
    @Test
    void start_WithoutSslConfiguration_LogsErrorAndLeavesSocketFactoryNull() {
        // GIVEN – no SSL configuration
        appender.setSsl(null);
        // WHEN
        appender.start();
        // THEN
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when SSL config is missing");
        assertEquals(1, appender.getRecordedErrors().size(), "Exactly one error should be recorded");
        assertTrue(appender.getRecordedErrors().get(0) instanceof NullPointerException, "Error should be a NullPointerException");
    }

    // --------------------------------------------------------------------- SSLContext creation throws
    @Test
    void start_SslContextCreationThrows_LogsError() throws Exception {
        // GIVEN – createContext throws a checked exception
        when(mockSslConfig.createContext(appender)).thenThrow(new GeneralSecurityException("creation failed"));
        // WHEN
        appender.start();
        // THEN
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null after SSLContext creation failure");
        assertEquals(1, appender.getRecordedErrors().size(), "Exactly one error should be recorded");
        assertTrue(appender.getRecordedErrors().get(0) instanceof GeneralSecurityException, "Error should be the exception thrown by createContext");
    }

    // --------------------------------------------------------------------- null SSLParametersConfiguration
    @Test
    void start_SslParametersIsNull_LogsError() {
        // GIVEN – getParameters returns null
        when(mockSslConfig.getParameters()).thenReturn(null);
        // WHEN
        appender.start();
        // THEN
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when parameters are null");
        assertEquals(1, appender.getRecordedErrors().size(), "Exactly one error should be recorded");
        assertTrue(appender.getRecordedErrors().get(0) instanceof NullPointerException, "Error should be a NullPointerException");
    }

    // --------------------------------------------------------------------- setContext throws
    @Test
    void start_ParametersSetContextThrows_LogsError() {
        // GIVEN – setContext throws a RuntimeException
        doThrow(new RuntimeException("setContext failed")).when(mockParameters).setContext(any());
        // WHEN
        appender.start();
        // THEN
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when setContext fails");
        assertEquals(1, appender.getRecordedErrors().size(), "Exactly one error should be recorded");
        assertTrue(appender.getRecordedErrors().get(0) instanceof RuntimeException, "Error should be the RuntimeException from setContext");
    }

    // --------------------------------------------------------------------- ConfigurableSSLSocketFactory constructor throws
    @Test
    void start_ConfigurableFactoryConstructorThrows_LogsError() {
        // GIVEN – mock the constructor to throw IllegalArgumentException
        try (MockedConstruction<ConfigurableSSLSocketFactory> mocked = mockConstruction(ConfigurableSSLSocketFactory.class, (mock, ctx) -> {
            throw new IllegalArgumentException("ctor failure");
        })) {
            // WHEN
            appender.start();
            // THEN
            assertNull(appender.getSocketFactory(), "SocketFactory must remain null after constructor failure");
            assertEquals(1, appender.getRecordedErrors().size(), "Exactly one error should be recorded");
            assertTrue(appender.getRecordedErrors().get(0) instanceof IllegalArgumentException, "Error should be the IllegalArgumentException from the constructor");
        }
    }

    // --------------------------------------------------------------------- SSLContext is null
    @Test
    void start_SslContextIsNull_LogsError() {
        // GIVEN – createContext returns null
        when(mockSslConfig.createContext(appender)).thenReturn(null);
        // WHEN
        appender.start();
        // THEN
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when SSLContext is null");
        assertEquals(1, appender.getRecordedErrors().size(), "Exactly one error should be recorded");
        assertTrue(appender.getRecordedErrors().get(0) instanceof NullPointerException, "Error should be a NullPointerException");
    }

    // --------------------------------------------------------------------- SSLContext.getSocketFactory returns null
    @Test
    void start_SslContextSocketFactoryIsNull_LogsError() {
        // GIVEN – underlying socket factory is null
        when(mockSslContext.getSocketFactory()).thenReturn(null);
        // WHEN
        appender.start();
        // THEN – ConfigurableSSLSocketFactory will receive a null delegate and
        // throw NPE (as per its implementation). We verify that the error is logged.
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null when underlying factory is null");
        assertEquals(1, appender.getRecordedErrors().size(), "Exactly one error should be recorded");
        assertTrue(appender.getRecordedErrors().get(0) instanceof NullPointerException, "Error should be a NullPointerException");
    }

    // byte‑code manipulation framework.
//     @Test
//     void start_SuperStartThrows_LogsError() throws Exception {
//         // GIVEN – a spy that throws when the protected start() of the superclass is invoked.
//         InstrumentedSSLSocketAppenderBase real = new InstrumentedSSLSocketAppenderBase();
//         real.setContext(new ContextBase());
//         real.setSsl(mockSslConfig);
//         InstrumentedSSLSocketAppenderBase spy = Mockito.spy(real);
//         // Force the spy's start() method to throw a RuntimeException.
//         doAnswer(invocation -> {
//             throw new RuntimeException("super.start() failure");
//         }).when(spy).start();
//         // WHEN – call start (which now throws)
//         try {
//             spy.start();
//         } catch (RuntimeException ignored) {
//             // expected
//         }
//         // THEN – error should be recorded.
//         assertEquals(1, spy.getRecordedErrors().size(), "An error should be recorded when super.start() fails");
//         assertTrue(spy.getRecordedErrors().get(0) instanceof RuntimeException, "Recorded error should be the RuntimeException from super.start()");
//     }
}