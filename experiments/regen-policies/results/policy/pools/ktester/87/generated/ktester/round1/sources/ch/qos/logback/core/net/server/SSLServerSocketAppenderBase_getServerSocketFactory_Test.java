package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.net.ServerSocketFactory;
import java.util.concurrent.ExecutorService;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import java.net.ServerSocket;
import java.net.InetAddress;
import java.io.IOException;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_getServerSocketFactory_Test {

    /**
     * shared executor used by the mock context
     */
    private static ExecutorService executor;

//     private MockContext context;

    @SuppressWarnings("rawtypes")
    private SSLServerSocketAppenderBase appender;

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for exercising the protected {@code getServerSocketFactory()}
     * method.
     *
     * <p>The abstract methods are deliberately left unsupported because they are
     * irrelevant for the current test scenario.
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for this test");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for this test");
        }
    }

    /* --------------------------------------------------- */
    @BeforeAll
    static void setupBeforeAll() {
        // one thread‑pool is enough for all tests in this class
        executor = ExecutorServiceUtil.newThreadPoolExecutor();
    }

    @BeforeEach
    void setupBeforeEach() {
        // initialise a fresh context and appender for each test
        context = new ContextBase();
        appender = new InstrumentedSSLServerSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // ensure the appender is stopped even if a test fails
        appender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        if (executor != null) {
            executor.shutdownNow();
        }
    }

    /* --------------------------------------------------- */
    @Test
    void shouldReturnNonNullFactoryWhenStartedWithDefaultConfig() throws Exception {
        // given – no SSL configuration is supplied
        // when
        appender.start();
        ServerSocketFactory factory = appender.getServerSocketFactory();
        // then
        assertNotNull(factory, "ServerSocketFactory must be non‑null after start()");
    }

    /**
     * When a custom {@link ServerSocketFactory} is injected directly into the
     * private {@code socketFactory} field (simulating a configuration step that
     * would normally happen inside {@code start()}), the protected accessor must
     * return exactly that instance.
     *
     * @param useMock whether to inject a Mockito mock or a concrete subclass.
     */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void shouldReturnInjectedFactory(boolean useMock) throws Exception {
        // given – a custom factory (mock or real)
        ServerSocketFactory customFactory = useMock ? mock(ServerSocketFactory.class) : new ServerSocketFactory() {

            @Override
            public ServerSocket createServerSocket(int port) throws IOException {
                return null;
            }

            @Override
            public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                return null;
            }

            @Override
            public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                return null;
            }
        };
        // inject the custom factory via reflection
        Field socketFactoryField = SSLServerSocketAppenderBase.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        socketFactoryField.set(appender, customFactory);
        // when – we call the protected accessor (no need to start the appender)
        ServerSocketFactory returnedFactory = appender.getServerSocketFactory();
        // then – the same instance must be returned
        assertSame(customFactory, returnedFactory, "getServerSocketFactory() should return the injected factory");
    }
}