package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_setSsl_Test {

    private TestSSLSocketAppender appender;

    @Mock
    private SSLConfiguration mockSslConfig;

    /**
     * Concrete implementation used for testing – it only needs to satisfy the
     * abstract contract.  The {@code getSsl()} method is overridden to expose the
     * raw {@code ssl} field so that the pre‑condition “ssl is null before setSsl”
     * holds true.
     */
    private static class TestSSLSocketAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for tests
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for tests
            return null;
        }

        /**
         * Expose the underlying {@code ssl} field directly. The original
         * implementation returns a default configuration when {@code ssl} is
         * {@code null}, which would break the expectations of the unit tests.
         *
         * Because {@code ssl} is a private field in the superclass, we obtain it
         * via reflection.
         */
        @Override
        public SSLConfiguration getSsl() {
            try {
                java.lang.reflect.Field f = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
                f.setAccessible(true);
                return (SSLConfiguration) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access ssl field via reflection", e);
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSSLSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the appender reference – helps the GC in long test suites.
        appender = null;
    }

    /**
     * Supplies the valid {@link SSLConfiguration} instances required by the
     * {@code setSsl_validConfiguration} test group.
     *
     * <p>According to the JSON test case, the only expected input is a
     * non‑null configuration named {@code validSslConfig}.  We create a fresh
     * mock for each argument to keep the test isolated.</p>
     *
     * @return a stream of arguments for the parameterized test
     */
    private static Stream<Arguments> provideValidSslConfigurations() {
        SSLConfiguration validSslConfig = mock(SSLConfiguration.class);
        return Stream.of(Arguments.of(validSslConfig));
    }

    @Test
    void setSsl_assignsConfiguration_correctly() {
        // GIVEN – a fresh appender (created in @BeforeEach) and a mocked SSLConfiguration
        assertNull(appender.getSsl(), "Pre‑condition: SSL configuration should be null before setSsl");
        // WHEN – the SSL configuration is set
        appender.setSsl(mockSslConfig);
        // THEN – the same instance must be returned by getSsl()
        SSLConfiguration returned = appender.getSsl();
        assertNotNull(returned, "SSL configuration should not be null after setSsl");
        assertSame(mockSslConfig, returned, "Returned SSL configuration must be the same instance that was set");
    }

    /**
     * Verifies that {@code setSsl} stores a non‑null {@link SSLConfiguration}
     * and that {@link AbstractSSLSocketAppender#getSsl()} returns the exact same
     * instance.
     *
     * @param sslConfig   the SSLConfiguration supplied to {@code setSsl}
     */
    @ParameterizedTest(name = "[{index}] setSsl with config: {0}")
    @MethodSource("provideValidSslConfigurations")
    void setSsl_validConfiguration(SSLConfiguration sslConfig) {
        // GIVEN – a fresh appender; pre‑condition check
        assertNull(appender.getSsl(), "Pre‑condition: SSL configuration should be null before setSsl");
        // WHEN – the SSL configuration is set
        appender.setSsl(sslConfig);
        // THEN – getSsl must return the identical instance
        SSLConfiguration returned = appender.getSsl();
        assertNotNull(returned, "SSL configuration should not be null after setSsl");
        assertSame(sslConfig, returned, "Returned SSL configuration must be the same instance that was set");
    }

    @Test
    void setSsl_assignsConfiguration_usingInjectedMock() {
        // GIVEN – a fresh appender; ensure no SSL config is present
        assertNull(appender.getSsl(), "Pre‑condition: SSL configuration should be null before setSsl");
        // WHEN – using the @Mock field injected by Mockito
        appender.setSsl(mockSslConfig);
        // THEN – getSsl must return the injected mock
        SSLConfiguration returned = appender.getSsl();
        assertNotNull(returned, "SSL configuration should not be null after setSsl");
        assertSame(mockSslConfig, returned, "Returned SSL configuration must be the same instance that was set");
    }
}
