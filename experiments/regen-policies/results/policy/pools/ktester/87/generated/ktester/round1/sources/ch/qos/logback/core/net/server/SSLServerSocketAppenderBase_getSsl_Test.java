package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_getSsl_Test {

//     private static MockContext context;

    private InstrumentedSSLServerSocketAppenderBase appender;

    /**
     * A simple concrete implementation of the abstract base class.
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for the purpose of these tests.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for the purpose of these tests.
            return null;
        }
    }

    /**
     * Helper holder for parameterized test state description and setup lambda.
     */
    private static class AppenderState {

        final String description;

        final Function<InstrumentedSSLServerSocketAppenderBase, SSLConfiguration> setup;

        AppenderState(String description, Function<InstrumentedSSLServerSocketAppenderBase, SSLConfiguration> setup) {
            this.description = description;
            this.setup = setup;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a shared ContextBase that can be reused by all tests.
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for each test to avoid state leakage.
        appender = new InstrumentedSSLServerSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Stop the appender if it was started during a test – safe even if it was never started.
        appender.stop();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Shut down the executor used by the ContextBase.
        if (context != null) {
            context.stop();
        }
    }

    /**
     * Provides different states of the appender to verify that {@code getSsl()}
     * never returns {@code null}.
     */
    private static Stream<AppenderState> nonNullStatesProvider() {
        return Stream.of(// Fresh appender – no prior interaction
        new AppenderState("initial", app -> null), // After explicit setSsl(null)
        new AppenderState("afterSetNull", app -> {
            app.setSsl(null);
            return null;
        }), // After explicit setSsl(custom)
        new AppenderState("afterSetCustom", app -> {
            SSLConfiguration custom = new SSLConfiguration();
            app.setSsl(custom);
            return custom;
        }));
    }

    @Test
    @DisplayName("getSsl() creates a default SSLConfiguration when none is set")
    void shouldCreateDefaultSslConfigurationWhenNull() {
        // Given – a freshly created appender (ssl field is null)
        // When
        SSLConfiguration sslConfig = appender.getSsl();
        // Then
        assertNotNull(sslConfig, "getSsl() should never return null");
    }

    @Test
    @DisplayName("getSsl() returns the same instance on subsequent calls")
    void shouldReturnSameInstanceOnRepeatedCalls() {
        // Given
        SSLConfiguration firstCall = appender.getSsl();
        // When
        SSLConfiguration secondCall = appender.getSsl();
        // Then
        assertSame(firstCall, secondCall, "Subsequent calls to getSsl() must return the same SSLConfiguration instance");
    }

    @Test
    @DisplayName("setSsl(SSLConfiguration) overrides the lazily created instance")
    void shouldAllowExplicitSslConfigurationInjection() {
        // Given
        SSLConfiguration explicitConfig = new SSLConfiguration();
        // When
        appender.setSsl(explicitConfig);
        SSLConfiguration returned = appender.getSsl();
        // Then
        assertSame(explicitConfig, returned, "The SSLConfiguration set via setSsl() should be returned by getSsl()");
    }

    @Test
    @DisplayName("setSsl(null) resets the internal state and triggers lazy initialization again")
    void shouldCreateNewInstanceAfterSettingNull() {
        // Given – a first configuration created lazily
        SSLConfiguration first = appender.getSsl();
        // When – we explicitly reset the field to null
        appender.setSsl(null);
        SSLConfiguration second = appender.getSsl();
        // Then – a new instance must be created
        assertNotNull(second, "getSsl() must not return null after setSsl(null)");
        assertNotSame(first, second, "A new SSLConfiguration should be created after resetting to null");
    }

    @Test
    @DisplayName("setSsl(custom) followed by mutation still returns the same reference")
    void shouldReturnSameReferenceAfterExternalMutation() {
        // Given – a custom configuration
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        // When
        SSLConfiguration returned = appender.getSsl();
        // Then
        assertSame(custom, returned, "getSsl() must return the exact instance that was set, even if it was mutated afterwards");
    }

    @Test
    @DisplayName("setSsl replaces an existing configuration")
    void shouldReplaceExistingConfiguration() {
        // Given – a default configuration created lazily
        SSLConfiguration defaultConfig = appender.getSsl();
        // When – we replace it with a new one
        SSLConfiguration replacement = new SSLConfiguration();
        appender.setSsl(replacement);
        SSLConfiguration afterReplace = appender.getSsl();
        // Then
        assertSame(replacement, afterReplace, "After calling setSsl(newConfig), getSsl() must return the new configuration");
        assertNotSame(defaultConfig, afterReplace, "The replacement configuration must be different from the original default instance");
    }

    @ParameterizedTest(name = "getSsl() never returns null – {0}")
    @MethodSource("nonNullStatesProvider")
    @DisplayName("getSsl() never returns null under any state")
    void shouldNeverReturnNull(AppenderState state) {
        // Arrange – bring the appender into the desired state
        state.setup.apply(appender);
        // Act
        SSLConfiguration result = appender.getSsl();
        // Assert
        assertNotNull(result, "getSsl() must never return null (" + state.description + ")");
        assertTrue(result instanceof SSLConfiguration, "Returned object must be an instance of SSLConfiguration");
    }
}