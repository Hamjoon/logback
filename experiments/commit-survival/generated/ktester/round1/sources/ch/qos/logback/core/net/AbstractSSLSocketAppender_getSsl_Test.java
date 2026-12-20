package ch.qos.logback.core.net;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_getSsl_Test {

//     private MockContext context;

    private InstrumentedSSLSocketAppenderBase appender;

    /**
     * Minimal concrete implementation of {@link AbstractSSLSocketAppender}
     * required for testing the protected {@code getSsl()} method.
     */
    private static class InstrumentedSSLSocketAppenderBase extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for getSsl() tests");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for getSsl() tests");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        context = new ContextBase();
        appender = new InstrumentedSSLSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void getSslCreatesDefaultWhenNull() {
        // At this point the appender has never touched the ssl field.
        // The first call should create a non‑null SSLConfiguration.
        SSLConfiguration sslConfig = appender.getSsl();
        assertNotNull(sslConfig, "getSsl() should return a non‑null SSLConfiguration when none was set");
    }

    @Test
    void getSslReturnsSameInstanceOnSubsequentCalls() {
        SSLConfiguration firstCall = appender.getSsl();
        SSLConfiguration secondCall = appender.getSsl();
        assertSame(firstCall, secondCall, "Subsequent calls to getSsl() must return the same SSLConfiguration instance");
    }

    @Test
    @DisplayName("setSsl(custom) makes getSsl() return that exact instance")
    void getSslReturnsInstanceSetViaSetSsl() {
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        SSLConfiguration retrieved = appender.getSsl();
        assertSame(custom, retrieved, "After setSsl(custom), getSsl() must return the same custom instance");
    }

    @Test
    @DisplayName("setSsl(null) resets the field; next getSsl() creates a new instance")
    void getSslCreatesNewAfterExplicitNullReset() {
        // First, ensure a default instance exists.
        SSLConfiguration defaultInstance = appender.getSsl();
        assertNotNull(defaultInstance);
        // Reset to null.
        appender.setSsl(null);
        // First call after reset should create a fresh instance.
        SSLConfiguration afterReset = appender.getSsl();
        assertNotNull(afterReset, "getSsl() after setSsl(null) should create a new SSLConfiguration");
        assertNotSame(defaultInstance, afterReset, "The new instance must be different from the one created before the reset");
        // Second call must return the same newly created instance (idempotent).
        SSLConfiguration secondCall = appender.getSsl();
        assertSame(afterReset, secondCall, "Subsequent getSsl() calls after a null reset must return the same new instance");
    }

    @Test
    @DisplayName("Lazy creation followed by setSsl(custom) replaces the stored configuration")
    void getSslAfterDefaultThenSetSslReplacement() {
        // Trigger lazy creation of the default configuration (instance A).
        SSLConfiguration defaultA = appender.getSsl();
        assertNotNull(defaultA);
        // Replace with a custom configuration (instance B).
        SSLConfiguration customB = new SSLConfiguration();
        appender.setSsl(customB);
        // getSsl() must now return B, not A.
        SSLConfiguration retrieved = appender.getSsl();
        assertSame(customB, retrieved, "After setSsl(customB), getSsl() should return customB, not the previously created default instance");
    }

    @Test
    @DisplayName("Repeated setSsl with the same instance does not create a new object")
    void setSslRepeatedWithSameInstance() {
        SSLConfiguration custom = new SSLConfiguration();
        // First set.
        appender.setSsl(custom);
        SSLConfiguration afterFirstSet = appender.getSsl();
        assertSame(custom, afterFirstSet);
        // Second set with the same reference.
        appender.setSsl(custom);
        SSLConfiguration afterSecondSet = appender.getSsl();
        assertSame(custom, afterSecondSet, "Calling setSsl with the same instance twice should keep the same reference");
    }

    @Test
    @DisplayName("Sequential setSsl with different instances swaps the stored configuration")
    void setSslSequentialDifferentInstances() {
        SSLConfiguration first = new SSLConfiguration();
        SSLConfiguration second = new SSLConfiguration();
        appender.setSsl(first);
        assertSame(first, appender.getSsl(), "After first setSsl, getSsl should return the first instance");
        appender.setSsl(second);
        assertSame(second, appender.getSsl(), "After second setSsl with a different instance, getSsl should return the second instance");
        assertNotSame(first, appender.getSsl(), "The stored instance must have been replaced; it should not be the first one");
    }

    @Test
    @DisplayName("Idempotent behaviour after explicit null reset (two immediate getSsl calls)")
    void idempotentAfterExplicitNullReset() {
        // Reset to null explicitly.
        appender.setSsl(null);
        // First call creates a new instance (F).
        SSLConfiguration first = appender.getSsl();
        assertNotNull(first, "First getSsl() after null reset must create a non‑null instance");
        // Second immediate call must return the same F instance.
        SSLConfiguration second = appender.getSsl();
        assertSame(first, second, "Second getSsl() after null reset must return the same instance as the first call");
    }
}