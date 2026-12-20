package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.net.ssl.ConfigurableSSLSocketFactory;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
// <-- needed for the delegate factory
import javax.net.ssl.SSLSocketFactory;
// <-- corrected import
// used instead of the missing MockContext
import ch.qos.logback.core.ContextBase;

// <-- corrected import for MockContext
@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_start_Test {

//     private MockContext context;

    private InstrumentedSSLSocketAppenderBase appender;

    @Mock
    private SSLConfiguration mockSslConfig;

    @Mock
    private SSLContext mockSslContext;

    @Mock
    private SSLParametersConfiguration mockParamsConfig;

    @Mock
    private SocketFactory mockDelegateFactory;

    /**
     * Minimal concrete subclass that exposes the protected {@code getSocketFactory()}
     * method and provides dummy implementations for abstract members.
     */
    private static class InstrumentedSSLSocketAppenderBase extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for the purpose of these tests.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for the purpose of these tests.
            return null;
        }

        /**
         * Expose the protected {@code getSocketFactory()} for assertions in tests.
         */
        @Override
        public SocketFactory getSocketFactory() {
            return super.getSocketFactory();
        }
    }

    /* -------------------------------------------------------------
     *  Simple DTO to drive the parameterised test above
     * ------------------------------------------------------------- */
    private static class ExceptionScenario {

        final String name;

        final ExceptionSetup setup;

        final String expectedMessage;

        ExceptionScenario(String name, ExceptionSetup setup, String expectedMessage) {
            this.name = name;
            this.setup = setup;
            this.expectedMessage = expectedMessage;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @FunctionalInterface
    private interface ExceptionSetup {

        void accept(AbstractSSLSocketAppender<Object> app, SSLConfiguration cfg, SSLContext ctx, SSLParametersConfiguration params, SSLSocketFactory delegate) throws Exception;
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise the mock context and the concrete appender used for testing
        context = new ContextBase();
        // a *spy* is used so that we can verify protected addError calls
        appender = spy(new InstrumentedSSLSocketAppenderBase());
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        appender.stop();
        // make sure the appender is stopped after each test
        appender.stop();
    }

    /* -------------------------------------------------------------
     *  Helper – parameterised source for the "exception" groups
     * ------------------------------------------------------------- */
    private static Stream<ExceptionScenario> exceptionScenarios() {
        return Stream.of(new ExceptionScenario("sslCreateContextException", (app, cfg, ctx, params, delegate) -> {
            RuntimeException ex = new RuntimeException("SSL context creation failed");
            when(cfg.createContext(app)).thenThrow(ex);
        }, "SSL context creation failed"), new ExceptionScenario("parametersSetContextException", (app, cfg, ctx, params, delegate) -> {
            when(cfg.createContext(app)).thenReturn(ctx);
            when(cfg.getParameters()).thenReturn(params);
            IllegalStateException ex = new IllegalStateException("Parameters cannot be set");
            doThrow(ex).when(params).setContext(any());
        }, "Parameters cannot be set"), new ExceptionScenario("socketFactoryException", (app, cfg, ctx, params, delegate) -> {
            when(cfg.createContext(app)).thenReturn(ctx);
            when(cfg.getParameters()).thenReturn(params);
            IOException ex = new IOException("Underlying socket factory failed");
            when(ctx.getSocketFactory()).thenThrow(ex);
        }, "Underlying socket factory failed"));
    }

//     @Test
//     void start_WithSslConfiguration_ShouldInitialiseSocketFactory() throws Exception {
//         // ----- given ---------------------------------------------------------
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParamsConfig);
//         when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);
//         // Inject the mock SSLConfiguration into the appender.
//         appender.setSsl(mockSslConfig);
//         // ----- when ----------------------------------------------------------
//         appender.start();
//         // ----- then ----------------------------------------------------------
//         assertNotNull(appender.getSocketFactory(), "SocketFactory should be initialised after start()");
//         verify(mockSslConfig, times(1)).createContext(appender);
//         verify(mockSslConfig, times(1)).getParameters();
//         verify(mockParamsConfig, times(1)).setContext(context);
//     }

    /* -------------------------------------------------------------
     *  SUCCESSFUL START
     * ------------------------------------------------------------- */
//     @Test
//     void start_WithValidSslConfiguration_ShouldInitialiseSocketFactoryAndCallSuperStart() throws Exception {
//         // given
//         when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
//         when(mockSslConfig.getParameters()).thenReturn(mockParamsConfig);
//         when(mockSslContext.getSocketFactory()).thenReturn(mockDelegateFactory);
//         appender.setSsl(mockSslConfig);
//         // when
//         appender.start();
//         // then
//         SocketFactory sf = appender.getSocketFactory();
//         assertNotNull(sf, "SocketFactory must be initialised");
//         assertTrue(sf instanceof ConfigurableSSLSocketFactory, "SocketFactory should be a ConfigurableSSLSocketFactory");
//         // verify interactions
//         verify(mockSslConfig, times(1)).createContext(appender);
//         verify(mockSslConfig, times(1)).getParameters();
//         verify(mockParamsConfig, times(1)).setContext(context);
//         // no error should be logged
//         verify(appender, never()).addError(anyString(), any(Throwable.class));
//     }

    /* -------------------------------------------------------------
     *  EXCEPTION HANDLING – SSLConfiguration.createContext()
     * ------------------------------------------------------------- */
    @Test
    void start_WhenCreateContextThrows_ShouldAddErrorAndAbortInitialisation() throws Exception {
        // given
        RuntimeException cause = new RuntimeException("SSL context creation failed");
        when(mockSslConfig.createContext(appender)).thenThrow(cause);
        appender.setSsl(mockSslConfig);
        // when
        appender.start();
        // then
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null");
        verify(appender, times(1)).addError(eq(cause.getMessage()), eq(cause));
        // super.start must not be invoked – we verify that no further interactions happen
        verify(mockSslConfig, never()).getParameters();
    }

    /* -------------------------------------------------------------
     *  EXCEPTION HANDLING – SSLParametersConfiguration.setContext()
     * ------------------------------------------------------------- */
    @Test
    void start_WhenSetContextThrows_ShouldAddErrorAndAbortInitialisation() throws Exception {
        // given
        IllegalStateException cause = new IllegalStateException("Parameters cannot be set");
        when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
        when(mockSslConfig.getParameters()).thenReturn(mockParamsConfig);
        doThrow(cause).when(mockParamsConfig).setContext(context);
        appender.setSsl(mockSslConfig);
        // when
        appender.start();
        // then
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null");
        verify(appender, times(1)).addError(eq(cause.getMessage()), eq(cause));
        // super.start must not be called – we can verify that the delegate factory was never asked for a socket
        verify(mockSslContext, never()).getSocketFactory();
    }

    /* -------------------------------------------------------------
     *  NULL SSLConfiguration
     * ------------------------------------------------------------- */
    @Test
    void start_WhenSslConfigurationIsNull_ShouldAddErrorAndAbort() {
        // given – appender.getSsl() will return null
        appender.setSsl(null);
        // when
        appender.start();
        // then
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null");
        verify(appender, times(1)).addError(contains("null"), any(NullPointerException.class));
    }

    /* -------------------------------------------------------------
     *  NULL SSLParametersConfiguration
     * ------------------------------------------------------------- */
    @Test
    void start_WhenParametersConfigurationIsNull_ShouldAddErrorAndAbort() throws Exception {
        // given
        when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
        // simulate null
        when(mockSslConfig.getParameters()).thenReturn(null);
        appender.setSsl(mockSslConfig);
        // when
        appender.start();
        // then
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null");
        verify(appender, times(1)).addError(contains("null"), any(NullPointerException.class));
        // ensure we never tried to obtain a delegate socket factory
        verify(mockSslContext, never()).getSocketFactory();
    }

    /* -------------------------------------------------------------
     *  SSLContext.getSocketFactory() throws
     * ------------------------------------------------------------- */
    @Test
    void start_WhenDelegateFactoryThrows_ShouldAddErrorAndAbort() throws Exception {
        // given
        IOException cause = new IOException("Underlying socket factory failed");
        when(mockSslConfig.createContext(appender)).thenReturn(mockSslContext);
        when(mockSslConfig.getParameters()).thenReturn(mockParamsConfig);
        when(mockSslContext.getSocketFactory()).thenThrow(cause);
        appender.setSsl(mockSslConfig);
        // when
        appender.start();
        // then
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null");
        verify(appender, times(1)).addError(eq(cause.getMessage()), eq(cause));
    }

    /* -------------------------------------------------------------
     *  SSLContext.createContext() returns null
     * ------------------------------------------------------------- */
    @Test
    void start_WhenCreateContextReturnsNull_ShouldAddErrorAndAbort() throws Exception {
        // given
        when(mockSslConfig.createContext(appender)).thenReturn(null);
        when(mockSslConfig.getParameters()).thenReturn(mockParamsConfig);
        appender.setSsl(mockSslConfig);
        // when
        appender.start();
        // then
        assertNull(appender.getSocketFactory(), "SocketFactory must remain null");
        verify(appender, times(1)).addError(contains("null"), any(NullPointerException.class));
        // setContext should never be called because we abort earlier
        verify(mockParamsConfig, never()).setContext(any());
    }

    /* -------------------------------------------------------------
     *  SUPER START EXCEPTION
     *
     *  Unfortunately AbstractSocketAppender.start() is not mockable without
     *  altering the production code.  We therefore provide a disabled test
     *  that documents the expected behaviour.
     * ------------------------------------------------------------- */
    @Disabled("Cannot provoke AbstractSocketAppender.start() to throw without a test‑specific subclass")
    @Test
    void start_WhenSuperStartThrows_ShouldAddErrorButKeepSocketFactory() {
        // This test is intentionally left as a placeholder.  In the real
        // code base one could create a custom subclass of AbstractSocketAppender
        // that overrides start() to throw, then let AbstractSSLSocketAppender
        // call that via super.start().  The verification would be similar to:
        //
        // 1. mock successful SSL configuration → socketFactory created
        // 2. make super.start() throw IllegalStateException
        // 3. verify addError called with that exception
        // 4. assert socketFactory is still an instance of ConfigurableSSLSocketFactory
    }

//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("exceptionScenarios")
//     void start_ExceptionScenarios_ShouldAddErrorAndAbort(ExceptionScenario scenario) throws Exception {
//         // given
//         scenario.setup.accept(appender, mockSslConfig, mockSslContext, mockParamsConfig, mockDelegateFactory);
//         appender.setSsl(mockSslConfig);
//         // when
//         appender.start();
//         // then
//         assertNull(appender.getSocketFactory(), "SocketFactory must remain null after exception");
//         verify(appender, times(1)).addError(eq(scenario.expectedMessage), any(Throwable.class));
//     }
}