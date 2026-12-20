package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- correct import
// <-- needed for mocking
import javax.net.ssl.SSLServerSocketFactory;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_start_Test {

    /**
     * The Logback context used by the appender.
     */
//     private MockContext context;

    /**
     * The concrete appender we are testing.
     */
    private SSLServerSocketAppenderBase<Object> appender;

    /**
     * Mocks used for the SSL‑enabled test case.
     */
    @Mock
    private SSLConfiguration mockSslConfig;

    @Mock
    private SSLParametersConfiguration mockParameters;

    @Mock
    private SSLContext mockSslContext;

    @Mock
    private ServerSocketFactory mockDelegateFactory;

    // ------------------------------------------------------------------------
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // Not needed for these tests
            throw new UnsupportedOperationException();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Concrete implementation of {@link SSLServerSocketAppenderBase} that
     * captures errors for verification.
     */
    private static class TestableSSLServerSocketAppender extends SSLServerSocketAppenderBase<Object> {

        private final List<String> errorMessages = new ArrayList<>();

        private final List<Throwable> errorThrowables = new ArrayList<>();

        @Override
        protected void postProcessEvent(Object event) {
            // Not needed for these tests
            throw new UnsupportedOperationException();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests
            throw new UnsupportedOperationException();
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() {
            try {
                Field f = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
                f.setAccessible(true);
                return (ServerSocketFactory) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errorMessages.add(msg);
            errorThrowables.add(ex);
            super.addError(msg, ex);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<Throwable> getErrorThrowables() {
            return errorThrowables;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // --------------------------------------------------------------------
        // Common test set‑up
        // --------------------------------------------------------------------
        // ContextBase does not need the executor; we just need a concrete Context.
        context = new ContextBase();
        // instantiate testable appender
        appender = new TestableSSLServerSocketAppender();
        appender.setContext(context);
        // Reset mock interactions before each test that uses them.
        reset(mockSslConfig, mockParameters, mockSslContext, mockDelegateFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped so that background threads (if any)
        // are cleaned up before the next test runs.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                f.set(target, value);
                return;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        throw new NoSuchFieldException(fieldName);
    }

    /**
     * Verify that the appender can start when no {@link SSLConfiguration}
     * is supplied. In this situation the base class should fall back to the
     * default {@link ServerSocketFactory}.
     */
//     @Test
//     void testUsingDefaultConfig() {
//         // GIVEN – no SSL configuration (the default state)
//         // WHEN
//         appender.start();
//         // THEN
//         assertNotNull(appender.getServerSocketFactory(), "ServerSocketFactory should be non‑null after start() with default config");
//         assertTrue(appender.getErrorMessages().isEmpty(), "No errors should be recorded when using the default configuration");
//     }

    /**
     * Verify that when an {@link SSLConfiguration} is provided, the
     * {@code start()} method creates a {@link ConfigurableSSLServerSocketFactory}
     * that delegates to the SSL context's server socket factory.
     */
//     @Test
//     void testStartWithSslConfiguration() throws Exception {
//         // GIVEN – a fully mocked SSL configuration hierarchy
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockDelegateFactory);
//         doNothing().when(mockParameters).setContext(any());
//         appender.setSsl(mockSslConfig);
//         // WHEN
//         appender.start();
//         // THEN – the appender should have wrapped the delegate factory
//         ServerSocketFactory resultFactory = appender.getServerSocketFactory();
//         assertNotNull(resultFactory, "Resulting ServerSocketFactory must not be null");
//         assertTrue(resultFactory instanceof ConfigurableSSLServerSocketFactory, "Resulting factory should be a ConfigurableSSLServerSocketFactory");
//         // Verify interaction with the mocked collaborators
//         verify(mockSslConfig, times(1)).createContext(appender);
//         verify(mockSslConfig, times(1)).getParameters();
//         verify(mockParameters, times(1)).setContext(context);
//         verify(mockSslContext, times(1)).getServerSocketFactory();
//         assertTrue(appender.getErrorMessages().isEmpty(), "No errors should be recorded when SSL configuration is valid");
//     }

//     @Test
//     void testStartWhenSslConfigurationIsNull() {
//         // GIVEN – explicit null SSL configuration
//         appender.setSsl(null);
//         // WHEN
//         appender.start();
//         // THEN – a NullPointerException should be recorded and no factory created
//         assertNull(appender.getServerSocketFactory(), "socketFactory must remain null when SSL configuration is null");
//         assertEquals(1, appender.getErrorMessages().size(), "Exactly one error should be recorded");
//         assertTrue(appender.getErrorThrowables().get(0) instanceof NullPointerException, "The recorded throwable must be a NullPointerException");
//     }

//     @Test
//     void testStartWhenSslContextCreationFails() {
//         // GIVEN – createContext throws an exception
//         when(mockSslConfig.createContext(appender)).thenThrow(new RuntimeException("ctx fail"));
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         appender.setSsl(mockSslConfig);
//         // WHEN
//         appender.start();
//         // THEN – error recorded, factory not created
//         assertNull(appender.getServerSocketFactory(), "socketFactory must remain null when SSL context creation fails");
//         assertEquals(1, appender.getErrorMessages().size());
//         assertTrue(appender.getErrorMessages().get(0).contains("ctx fail"));
//         assertTrue(appender.getErrorThrowables().get(0) instanceof RuntimeException);
//     }

//     @Test
//     void testStartWhenSslParametersIsNull() {
//         // GIVEN – getParameters returns null
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(null);
//         appender.setSsl(mockSslConfig);
//         // WHEN
//         appender.start();
//         // THEN – NullPointerException should be recorded
//         assertNull(appender.getServerSocketFactory(), "socketFactory must remain null when SSLParametersConfiguration is null");
//         assertEquals(1, appender.getErrorMessages().size());
//         assertTrue(appender.getErrorThrowables().get(0) instanceof NullPointerException);
//     }

//     @Test
//     void testStartWhenSetContextThrowsException() {
//         // GIVEN – setContext throws an IllegalStateException
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         doThrow(new IllegalStateException("setContext fail")).when(mockParameters).setContext(any());
//         appender.setSsl(mockSslConfig);
//         // WHEN
//         appender.start();
//         // THEN – error recorded, no factory created
//         assertNull(appender.getServerSocketFactory(), "socketFactory must remain null when setContext fails");
//         assertEquals(1, appender.getErrorMessages().size());
//         assertTrue(appender.getErrorMessages().get(0).contains("setContext fail"));
//         assertTrue(appender.getErrorThrowables().get(0) instanceof IllegalStateException);
//     }

//     @Test
//     void testStartWhenDelegateFactoryCreationFails() {
//         // GIVEN – getServerSocketFactory throws an exception
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenThrow(new RuntimeException("factory fail"));
//         doNothing().when(mockParameters).setContext(any());
//         appender.setSsl(mockSslConfig);
//         // WHEN
//         appender.start();
//         // THEN – error recorded, factory not created
//         assertNull(appender.getServerSocketFactory(), "socketFactory must remain null when delegate factory creation fails");
//         assertEquals(1, appender.getErrorMessages().size());
//         assertTrue(appender.getErrorMessages().get(0).contains("factory fail"));
//         assertTrue(appender.getErrorThrowables().get(0) instanceof RuntimeException);
//     }

//     @Test
//     void testStartWhenSslContextIsNull() {
//         // GIVEN – createContext returns null, leading to NPE on the next call
//         when(mockSslConfig.createContext(appender)).thenReturn(null);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         doNothing().when(mockParameters).setContext(any());
//         appender.setSsl(mockSslConfig);
//         // WHEN
//         appender.start();
//         // THEN – NullPointerException should be recorded
//         assertNull(appender.getServerSocketFactory(), "socketFactory must remain null when SSLContext is null");
//         assertEquals(1, appender.getErrorMessages().size());
//         assertTrue(appender.getErrorThrowables().get(0) instanceof NullPointerException);
//     }

//     @Test
//     void testSuperclassStartThrowsException() throws Exception {
//         // GIVEN – a fully mocked SSL configuration that works,
//         //         but the underlying ServerSocketFactory throws when creating a socket.
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockDelegateFactory);
//         doNothing().when(mockParameters).setContext(any());
//         // make the delegate factory throw on createServerSocket(...)
//         when(mockDelegateFactory.createServerSocket(anyInt())).thenThrow(new IOException("socket creation failed"));
//         appender.setSsl(mockSslConfig);
//         // The AbstractServerSocketAppender expects a port; set it via reflection.
//         setPrivateField(appender, "port", Integer.valueOf(0));
//         // WHEN
//         appender.start();
//         // THEN – the socketFactory should be set, but an error must be recorded.
//         ServerSocketFactory resultFactory = appender.getServerSocketFactory();
//         assertNotNull(resultFactory, "socketFactory should be set even if super.start() fails");
//         assertTrue(resultFactory instanceof ConfigurableSSLServerSocketFactory, "Factory must be a ConfigurableSSLServerSocketFactory");
//         assertEquals(1, appender.getErrorMessages().size(), "An error should be recorded when super.start() throws");
//         assertTrue(appender.getErrorMessages().get(0).contains("socket creation failed"));
//         assertTrue(appender.getErrorThrowables().get(0) instanceof IOException);
//     }
}