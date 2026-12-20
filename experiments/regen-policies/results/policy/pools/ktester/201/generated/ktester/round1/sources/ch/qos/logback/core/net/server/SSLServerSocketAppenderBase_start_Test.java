package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.ArrayList;
import java.util.List;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.mockito.junit.jupiter.MockitoExtension;
// <-- corrected import
// needed for mocking
import javax.net.ssl.SSLServerSocketFactory;
// replaced MockContext with ContextBase
import ch.qos.logback.core.ContextBase;

// corrected import
@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_start_Test {

    /**
     * Context used by the appender
     */
//     private MockContext context;

    /**
     * The concrete appender we are testing
     */
    private SSLServerSocketAppenderBase<Object> appender;

    /**
     * Mocked SSL configuration supplied to the appender
     */
    @Mock
    private SSLConfiguration mockSslConfig;

    /**
     * Mocked SSL parameters
     */
    @Mock
    private SSLParametersConfiguration mockParameters;

    /**
     * Mocked SSL context returned by the configuration
     */
    @Mock
    private SSLContext mockSslContext;

    /**
     * Mocked underlying ServerSocketFactory
     */
    @Mock
    private ServerSocketFactory mockUnderlyingFactory;

    /**
     * Minimal concrete subclass required to instantiate the abstract base class.
     */
    private static class InstrumentedSSLServerSocketAppenderBase<E> extends SSLServerSocketAppenderBase<E> {

        @Override
        protected void postProcessEvent(E event) {
            // not needed for these tests
        }

        @Override
        protected PreSerializationTransformer<E> getPST() {
            // not needed for these tests
            return null;
        }
    }

    /**
     * Concrete implementation used only for testing. It overrides {@code addError}
     * to keep a record of error messages and associated throwables.
     */
    private static class TestSSLServerSocketAppenderBase<E> extends SSLServerSocketAppenderBase<E> {

        private final List<String> errorMessages = new ArrayList<>();

        private final List<Throwable> errors = new ArrayList<>();

        @Override
        protected void postProcessEvent(E event) {
            // not needed for these tests
        }

        @Override
        protected PreSerializationTransformer<E> getPST() {
            // not needed for these tests
            return null;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // keep the original behaviour (so the internal status manager is still updated)
            super.addError(msg, ex);
            errorMessages.add(msg);
            errors.add(ex);
        }

        List<String> getErrorMessages() {
            return errorMessages;
        }

        List<Throwable> getErrors() {
            return errors;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh context for every test
        context = new ContextBase();
        // concrete implementation that records errors
        appender = new TestSSLServerSocketAppenderBase<>();
        appender.setContext(context);
        // inject the mocked SSL configuration
        appender.setSsl(mockSslConfig);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the appender is stopped after each test to release resources
        appender.stop();
    }

//     @Test
//     void start_WithSslConfiguration_ShouldCreateConfigurableFactory() throws Exception {
//         // ----- given -----------------------------------------------------------
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockUnderlyingFactory);
//         doNothing().when(mockParameters).setContext(any());
//         // ----- when ------------------------------------------------------------
//         appender.start();
//         // ----- then ------------------------------------------------------------
//         verify(mockParameters, times(1)).setContext(context);
//         ServerSocketFactory factory = appender.getServerSocketFactory();
//         assertNotNull(factory, "ServerSocketFactory should not be null after start()");
//         assertTrue(factory instanceof ConfigurableSSLServerSocketFactory, "Factory should be an instance of ConfigurableSSLServerSocketFactory");
//     }

    /* --------------------------------------------------------------
     *  Exception during SSLContext creation
     * -------------------------------------------------------------- */
//     @Test
//     void start_WhenCreateContextThrows_ShouldLogErrorAndAbort() throws Exception {
//         // given
//         RuntimeException cause = new RuntimeException("SSL context creation failed");
//         when(mockSslConfig.createContext(appender)).thenThrow(cause);
//         // when
//         appender.start();
//         // then
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//         assertEquals(1, appender.getErrors().size(), "Exactly one error should be logged");
//         assertSame(cause, appender.getErrors().get(0), "Logged exception should be the original one");
//     }

    /* --------------------------------------------------------------
     *  Null SSLConfiguration
     * -------------------------------------------------------------- */
//     @Test
//     void start_WithNullSslConfiguration_ShouldLogNullPointerException() {
//         // given
//         appender.setSsl(null);
//         // when
//         appender.start();
//         // then
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//         assertEquals(1, appender.getErrors().size(), "One error should be logged");
//         assertTrue(appender.getErrors().get(0) instanceof NullPointerException, "Logged exception should be a NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  Null SSLParameters
     * -------------------------------------------------------------- */
//     @Test
//     void start_WithNullSslParameters_ShouldLogNullPointerException() throws Exception {
//         // given
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(null);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockUnderlyingFactory);
//         // when
//         appender.start();
//         // then
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//         assertEquals(1, appender.getErrors().size(), "One error should be logged");
//         assertTrue(appender.getErrors().get(0) instanceof NullPointerException, "Logged exception should be a NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  Exception during parameters configuration
     * -------------------------------------------------------------- */
//     @Test
//     void start_WhenParametersSetContextThrows_ShouldLogErrorAndAbort() throws Exception {
//         // given
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockUnderlyingFactory);
//         RuntimeException cause = new RuntimeException("setContext failed");
//         doThrow(cause).when(mockParameters).setContext(any());
//         // when
//         appender.start();
//         // then
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//         assertEquals(1, appender.getErrors().size(), "One error should be logged");
//         assertSame(cause, appender.getErrors().get(0), "Logged exception should be the original one");
//     }

    /* --------------------------------------------------------------
     *  Exception during ConfigurableSSLServerSocketFactory construction
     * -------------------------------------------------------------- */
//     @Test
//     void start_WhenFactoryConstructionThrows_ShouldLogErrorAndAbort() throws Exception {
//         // given
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockUnderlyingFactory);
//         doNothing().when(mockParameters).setContext(any());
//         RuntimeException cause = new RuntimeException("factory construction failed");
//         try (MockedConstruction<ConfigurableSSLServerSocketFactory> mocked = mockConstruction(ConfigurableSSLServerSocketFactory.class, (mock, ctx) -> {
//             throw cause;
//         })) {
//             // when
//             appender.start();
//             // then
//             assertFalse(appender.isStarted(), "Appender must not be started");
//             assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//             assertEquals(1, appender.getErrors().size(), "One error should be logged");
//             assertSame(cause, appender.getErrors().get(0), "Logged exception should be the original one");
//         }
//     }

    /* --------------------------------------------------------------
     *  SSLContext provides null ServerSocketFactory
     * -------------------------------------------------------------- */
//     @Test
//     void start_WhenSslContextReturnsNullFactory_ShouldLogErrorAndAbort() throws Exception {
//         // given
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(null);
//         doNothing().when(mockParameters).setContext(any());
//         // when
//         appender.start();
//         // then
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//         assertEquals(1, appender.getErrors().size(), "One error should be logged");
//         assertTrue(appender.getErrors().get(0) instanceof NullPointerException, "Logged exception should be a NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  Null SSLContext returned from createContext
     * -------------------------------------------------------------- */
//     @Test
//     void start_WhenCreateContextReturnsNull_ShouldLogErrorAndAbort() throws Exception {
//         // given
//         when(mockSslConfig.createContext(appender)).thenReturn(null);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         doNothing().when(mockParameters).setContext(any());
//         // when
//         appender.start();
//         // then
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//         assertEquals(1, appender.getErrors().size(), "One error should be logged");
//         assertTrue(appender.getErrors().get(0) instanceof NullPointerException, "Logged exception should be a NullPointerException");
//     }

    /* --------------------------------------------------------------
     *  Exception thrown by SSLContext.getServerSocketFactory()
     * -------------------------------------------------------------- */
//     @Test
//     void start_WhenSslContextFactoryThrows_ShouldLogErrorAndAbort() throws Exception {
//         // given
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         RuntimeException cause = new RuntimeException("factory method failed");
//         when(mockSslContext.getServerSocketFactory()).thenThrow(cause);
//         doNothing().when(mockParameters).setContext(any());
//         // when
//         appender.start();
//         // then
//         assertFalse(appender.isStarted(), "Appender must not be started");
//         assertNull(appender.getServerSocketFactory(), "SocketFactory must remain null");
//         assertEquals(1, appender.getErrors().size(), "One error should be logged");
//         assertSame(cause, appender.getErrors().get(0), "Logged exception should be the original one");
//     }
}