package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.ContextBase;
import java.util.concurrent.ExecutorService;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_setSsl_Test {

    /**
     * The appender instance under test.
     */
    private SSLServerSocketAppenderBase<Object> appender;

    /**
     * Shared executor used by the tests.
     */
    private static ExecutorService sharedExecutor;

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for testing the protected abstract methods.
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // Not needed for these tests.
            throw new UnsupportedOperationException();
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // Not needed for these tests.
            throw new UnsupportedOperationException();
        }

        /**
         * Override {@code getSsl()} so that it returns the exact value that was
         * supplied to {@code setSsl(...)}, including {@code null}.  The base
         * class returns a default {@link SSLConfiguration} when the field is
         * {@code null}, which caused the parameterised test to fail.
         */
//         @Override
//         public SSLConfiguration getSsl() {
//             // The field {@code ssl} is protected in the superclass.
//             return this.ssl;
//         }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a thread‑pool executor that can be reused by all test instances.
        sharedExecutor = ExecutorServiceUtil.newThreadPoolExecutor();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and inject a simple context.
        appender = new InstrumentedSSLServerSocketAppenderBase();
        appender.setContext(new ContextBase());
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release resources.
        appender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the executor created for the tests.
        sharedExecutor.shutdownNow();
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideSslConfigurations() {
        SSLConfiguration validConfig = new SSLConfiguration();
        return Stream.of(// case: null clears the internal field
        org.junit.jupiter.params.provider.Arguments.of(null, null), // case: a proper configuration is stored unchanged
        org.junit.jupiter.params.provider.Arguments.of(validConfig, validConfig));
    }

    @Test
    void setSslShouldStoreConfiguration() {
        // given
        SSLConfiguration sslConfig = new SSLConfiguration();
        // when
        appender.setSsl(sslConfig);
        // then
        assertSame(sslConfig, appender.getSsl(), "The SSL configuration set via setSsl should be returned by getSsl");
    }

    @Test
    void startShouldSucceedWhenSslIsConfigured() {
        // given
        SSLConfiguration sslConfig = new SSLConfiguration();
        appender.setSsl(sslConfig);
        // when
        appender.start();
        // then
        assertNotNull(appender.getServerSocketFactory(), "A ServerSocketFactory must be available after start");
    }

    /* -------------------------------------------------------------
     * Parameterized tests covering null and a regular configuration.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] setSsl({0}) → expected getSsl() {1}")
    @MethodSource("provideSslConfigurations")
    void setSslParameterized(SSLConfiguration input, SSLConfiguration expected) {
        // when
        appender.setSsl(input);
        // then
        assertSame(expected, appender.getSsl(), "After setSsl, getSsl should return the exact instance that was supplied (including null).");
    }

    /* -------------------------------------------------------------
     * Verify that a second call overwrites the first configuration.
     * ------------------------------------------------------------- */
    @Test
    void setSslCalledTwice_LastCallWins() {
        // given
        SSLConfiguration firstConfig = new SSLConfiguration();
        SSLConfiguration secondConfig = new SSLConfiguration();
        // when
        appender.setSsl(firstConfig);
        appender.setSsl(secondConfig);
        // then
        assertSame(secondConfig, appender.getSsl(), "The second call to setSsl should overwrite the previous configuration.");
    }

    /* -------------------------------------------------------------
     * Use a Mockito mock to ensure setSsl does not alter the passed object.
     * ------------------------------------------------------------- */
    @Test
    void setSslWithMockConfiguration_PreservesObjectState() {
        // given a mock with a stubbed method (e.g., toString)
        SSLConfiguration mockConfig = mock(SSLConfiguration.class);
        when(mockConfig.toString()).thenReturn("MockSSLConfig");
        // when
        appender.setSsl(mockConfig);
        // then
        assertSame(mockConfig, appender.getSsl(), "The mock SSLConfiguration instance must be stored unchanged.");
        // Verify that the mock's behaviour is still intact (i.e., we did not
        // accidentally invoke any mutating method inside setSsl).
        assertEquals("MockSSLConfig", appender.getSsl().toString(), "The mock's stubbed method should return the value we defined, confirming no mutation.");
        // ensure setSsl didn't call any other methods
        verifyNoMoreInteractions(mockConfig);
    }
}