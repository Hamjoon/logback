package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class AbstractSSLSocketAppender_getSsl_Test {

    private TestableSSLSocketAppender appender;

    /**
     * Concrete subclass used only for testing the protected behaviour of the abstract class.
     */
    private static class TestableSSLSocketAppender extends AbstractSSLSocketAppender<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op – not needed for these tests
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op – not needed for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestableSSLSocketAppender();
    }

    @Test
    void getSslCreatesNewInstanceWhenNull()throws Exception {
        // The appender has just been created, so its internal ssl field is null.
        SSLConfiguration ssl = appender.getSsl();
        assertNotNull(ssl, "getSsl() should never return null");
        assertInstanceOf(SSLConfiguration.class, ssl, "Returned object should be an instance of SSLConfiguration");
        // Verify via reflection that the private field was indeed set.
        Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object fieldValue = sslField.get(appender);
        assertSame(ssl, fieldValue, "Private field 'ssl' must reference the instance returned by getSsl()");
    }

    @Test
    void getSslReturnsSameInstanceOnSubsequentCalls() {
        SSLConfiguration firstCall = appender.getSsl();
        SSLConfiguration secondCall = appender.getSsl();
        assertSame(firstCall, secondCall, "Multiple invocations of getSsl() must return the same instance");
    }

    @Test
    void setSslOverridesExistingConfiguration() {
        // could be a mock, real instance is fine
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        SSLConfiguration returned = appender.getSsl();
        assertSame(custom, returned, "After calling setSsl(custom), getSsl() must return the same custom instance");
    }

    @Test
    void setSslNullFallsBackToDefaultOnNextGet() {
        // Set a custom configuration first.
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        assertSame(custom, appender.getSsl(), "Pre‑condition: custom configuration should be stored.");
        // Now set the field to null via reflection (simulating a null set, as the API does not forbid it).
        // This mimics a scenario where the user clears the configuration.
        try {
            Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
            sslField.setAccessible(true);
            sslField.set(appender, null);
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while clearing ssl field", e);
        }
        // The next call to getSsl() must create a fresh default instance.
        SSLConfiguration afterReset = appender.getSsl();
        assertNotNull(afterReset, "After resetting, getSsl() should create a new instance");
        assertNotSame(custom, afterReset, "The new instance must not be the same as the previously set custom configuration");
    }
}