package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import javax.net.ServerSocketFactory;
import javax.net.ssl.SSLContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import static org.mockito.ArgumentMatchers.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ssl.SSLServerSocketFactory;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_start_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    SSLConfiguration mockSslConfig;

    @Mock
    SSLParametersConfiguration mockParameters;

    @Mock
    SSLContext mockSslContext;

    @Mock
    ServerSocketFactory mockUnderlyingFactory;

    // ----- System under test ------------------------------------------------
    private SSLServerSocketAppenderBase<Object> appender;

//     private MockContext context;

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for testing the {@code start()} method.
     *
     * <p>The class does not implement any event handling logic – those methods
     * are irrelevant for the start‑up behaviour under test.</p>
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for tests
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // 1. create a concrete instance of the abstract class and spy on it
        InstrumentedSSLServerSocketAppenderBase real = new InstrumentedSSLServerSocketAppenderBase();
        appender = spy(real);
        // 2. initialise a simple Logback context (required by the appender)
        context = new ContextBase();
        appender.setContext(context);
        // 3. inject the mocked SSL configuration
        appender.setSsl(mockSslConfig);
        // 4. default mock behaviour used by the happy‑path start()
        when(mockSslConfig.createContext(any())).thenReturn(mockSslContext);
        when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockUnderlyingFactory);
    }

    @AfterEach
    void teardownAfterEach() {
        // stop the appender to release resources; the ContextBase does not need explicit shutdown here
        if (appender != null) {
            appender.stop();
        }
    }

    // ----- Tests ------------------------------------------------------------
    @Test
    void start_createsConfigurableFactory_andSetsContextOnParameters() throws Exception {
        // WHEN
        appender.start();
        // THEN
        ServerSocketFactory factory = appender.getServerSocketFactory();
        assertNotNull(factory, "ServerSocketFactory should have been created");
        assertTrue(factory instanceof ConfigurableSSLServerSocketFactory, "Factory should be an instance of ConfigurableSSLServerSocketFactory");
        // Verify that SSL parameters received the appender's context
        verify(mockParameters, times(1)).setContext(context);
        // Verify interaction with the underlying SSLContext
        verify(mockSslContext, times(1)).getServerSocketFactory();
    }

    // -----------------------------------------------------------------------
    @Test
    void start_whenCreateContextThrows_addErrorAndAbort() {
        RuntimeException ex = new RuntimeException("createContext failed");
        when(mockSslConfig.createContext(any())).thenThrow(ex);
        appender.start();
        // error should be logged
        verify(appender, times(1)).addError(eq("createContext failed"), same(ex));
        // socketFactory must stay null
        assertNull(appender.getServerSocketFactory(), "socketFactory must be null after failure");
    }

    // -----------------------------------------------------------------------
    @Test
    void start_whenParametersSetContextThrows_addErrorAndAbort() {
        RuntimeException ex = new RuntimeException("setContext failed");
        doThrow(ex).when(mockParameters).setContext(any());
        appender.start();
        verify(appender, times(1)).addError(eq("setContext failed"), same(ex));
        assertNull(appender.getServerSocketFactory(), "socketFactory must be null after failure");
    }

    // -----------------------------------------------------------------------
    @Test
    void start_whenSslIsNull_addErrorAndAbort() {
        // replace the SSL configuration with null
        appender.setSsl(null);
        appender.start();
        // the NPE message may vary, we only assert that addError was called with a NPE
        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(appender, times(1)).addError(anyString(), captor.capture());
        assertTrue(captor.getValue() instanceof NullPointerException, "The captured throwable should be a NullPointerException");
        assertNull(appender.getServerSocketFactory(), "socketFactory must be null after failure");
    }

    // -----------------------------------------------------------------------
    @Test
    void start_whenParametersIsNull_addErrorAndAbort() {
        when(mockSslConfig.getParameters()).thenReturn(null);
        appender.start();
        ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
        verify(appender, times(1)).addError(anyString(), captor.capture());
        assertTrue(captor.getValue() instanceof NullPointerException, "Expected a NullPointerException when parameters are null");
        assertNull(appender.getServerSocketFactory(), "socketFactory must be null after failure");
    }

    // -----------------------------------------------------------------------
    @Test
    void start_whenServerSocketFactoryThrows_addErrorAndAbort() {
        RuntimeException ex = new RuntimeException("factory error");
        when(mockSslContext.getServerSocketFactory()).thenThrow(ex);
        appender.start();
        verify(appender, times(1)).addError(eq("factory error"), same(ex));
        assertNull(appender.getServerSocketFactory(), "socketFactory must be null after failure");
    }

    // -----------------------------------------------------------------------
//     @Test
//     void start_whenConfigurableFactoryConstructionFails_addErrorAndAbort() {
//         // Simulate constructor throwing an IllegalArgumentException
//         try (MockedConstruction<ConfigurableSSLServerSocketFactory> mocked = mockConstruction(ConfigurableSSLServerSocketFactory.class, (mock, ctx) -> {
//             // No additional stubbing needed – the exception is thrown by the constructor itself.
//         })) {
//             // Force the constructor to throw by configuring the mock construction to throw
//             mocked.when(() -> new ConfigurableSSLServerSocketFactory(any(), any())).thenThrow(new IllegalArgumentException("bad parameters"));
//             appender.start();
//             ArgumentCaptor<Throwable> captor = ArgumentCaptor.forClass(Throwable.class);
//             verify(appender, times(1)).addError(anyString(), captor.capture());
//             assertTrue(captor.getValue() instanceof IllegalArgumentException, "Expected IllegalArgumentException from factory construction");
//             assertNull(appender.getServerSocketFactory(), "socketFactory must be null after failure");
//         }
//     }

    // -----------------------------------------------------------------------
//     @Test
//     void start_whenSuperStartThrows_socketFactoryRemainsAndErrorLogged() throws Exception {
//         // Create a subclass that throws after the superclass start logic
//         InstrumentedSSLServerSocketAppenderBase faulty = new InstrumentedSSLServerSocketAppenderBase() {
// 
//             @Override
//             public void start() {
//                 // invoke the original implementation up to socketFactory creation
//                 super.start();
//                 // now simulate failure of the superclass start() by throwing
//                 throw new RuntimeException("super.start failure");
//             }
//         };
//         SSLServerSocketAppenderBase<Object> spy = spy(faulty);
//         spy.setContext(context);
//         spy.setSsl(mockSslConfig);
//         when(mockSslConfig.createContext(any())).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParameters);
//         when(mockSslContext.getServerSocketFactory()).thenReturn(mockUnderlyingFactory);
//         // WHEN
//         spy.start();
//         // THEN – socketFactory should have been created before the exception
//         ServerSocketFactory factory = spy.getServerSocketFactory();
//         assertNotNull(factory, "socketFactory should be created even if super.start() fails");
//         assertTrue(factory instanceof ConfigurableSSLServerSocketFactory, "Factory must be a ConfigurableSSLServerSocketFactory");
//         // error must be logged
//         verify(spy, times(1)).addError(eq("super.start failure"), any(RuntimeException.class));
//     }

    // -----------------------------------------------------------------------
    @Test
    void start_calledTwice_createsNewFactoryEachTime() {
        // first start
        appender.start();
        ServerSocketFactory firstFactory = appender.getServerSocketFactory();
        assertNotNull(firstFactory, "First factory must not be null");
        // reset spy interactions to isolate the second start
        clearInvocations(appender);
        // second start
        appender.start();
        ServerSocketFactory secondFactory = appender.getServerSocketFactory();
        assertNotNull(secondFactory, "Second factory must not be null");
        // The two factories must be distinct instances
        assertNotSame(firstFactory, secondFactory, "Each start() invocation should create a new ConfigurableSSLServerSocketFactory");
        // No error should have been logged in either invocation
        verify(appender, never()).addError(anyString(), any(Throwable.class));
    }
}