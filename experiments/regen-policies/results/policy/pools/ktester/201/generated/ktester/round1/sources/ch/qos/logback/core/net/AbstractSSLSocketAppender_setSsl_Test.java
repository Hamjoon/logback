package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import ch.qos.logback.core.ContextBase;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_setSsl_Test {

//     private MockContext context;

    private InstrumentedSSLSocketAppenderBase appender;

    /**
     * Concrete subclass required only to instantiate the abstract base class.
     * The abstract methods are deliberately left unsupported because they are
     * irrelevant for the {@code setSsl} tests.
     */
    private static class InstrumentedSSLSocketAppenderBase extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            throw new UnsupportedOperationException("Not needed for setSsl tests");
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            throw new UnsupportedOperationException("Not needed for setSsl tests");
        }
    }

    /**
     * Simple subclass of {@link SSLConfiguration} used to verify that
     * {@code setSsl} stores the exact instance supplied, even when it is a
     * subclass.
     */
    private static class MySSLConfiguration extends SSLConfiguration {
        // No additional behaviour – the class exists solely for type‑checking.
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

    // following method source demonstrates how they could be added.
    private static Stream<SSLConfiguration> nonNullSslProvider() {
        return Stream.of(new SSLConfiguration(), new MySSLConfiguration());
    }

    @Test
    void setSsl_assignsConfiguration_and_getSsl_returnsIt(@Mock SSLConfiguration mockSslConfig) {
        // When: we set an SSL configuration
        appender.setSsl(mockSslConfig);
        // Then: the same configuration should be returned by getSsl()
        assertSame(mockSslConfig, appender.getSsl(), "The SSL configuration set via setSsl should be returned by getSsl");
    }

    @Test
    void setSsl_withNonNullConfiguration_returnsSameInstance(@Mock SSLConfiguration mockSslConfig) {
        // When: set a non‑null SSL configuration
        appender.setSsl(mockSslConfig);
        // Then: getSsl() must return the exact same instance
        assertSame(mockSslConfig, appender.getSsl(), "The SSL configuration set via setSsl should be returned by getSsl");
    }

    @Test
    void setSsl_withNull_clearsPreviousConfiguration(@Mock SSLConfiguration mockSslConfig) {
        // Given: a previously set non‑null configuration
        appender.setSsl(mockSslConfig);
        assertNotNull(appender.getSsl(), "Pre‑condition: SSL configuration must be present");
        // When: setSsl(null) is called
        appender.setSsl(null);
        // Then: getSsl() should return null
        assertNull(appender.getSsl(), "Calling setSsl(null) should clear the stored SSL configuration");
    }

    @Test
    void setSsl_multipleCalls_lastOneIsEffective(@Mock SSLConfiguration firstSsl, @Mock SSLConfiguration secondSsl) {
        // First call
        appender.setSsl(firstSsl);
        assertSame(firstSsl, appender.getSsl(), "After first setSsl call, getSsl should return the first instance");
        // Second call overwrites the first
        appender.setSsl(secondSsl);
        assertSame(secondSsl, appender.getSsl(), "After second setSsl call, getSsl should return the second instance");
    }

    @Test
    void setSsl_withSubclass_returnsExactSubclassInstance() {
        // Arrange: a concrete subclass of SSLConfiguration
        SSLConfiguration subclassConfig = new MySSLConfiguration();
        // When: setSsl is invoked with the subclass instance
        appender.setSsl(subclassConfig);
        // Then: getSsl must return the same subclass instance (no casting or copying)
        assertSame(subclassConfig, appender.getSsl(), "setSsl should store and return the exact subclass instance supplied");
        assertTrue(appender.getSsl() instanceof MySSLConfiguration, "Returned configuration should be an instance of MySSLConfiguration");
    }

    @Test
    void setSsl_afterStart_isReflectedInGetSsl(@Mock SSLConfiguration mockSslConfig) {
        // When: the appender is started before setting SSL configuration
        // start may initialise internal state
        appender.start();
        appender.setSsl(mockSslConfig);
        // Then: the configuration must be available via getSsl()
        assertSame(mockSslConfig, appender.getSsl(), "SSL configuration set after start() should be returned by getSsl");
    }
}