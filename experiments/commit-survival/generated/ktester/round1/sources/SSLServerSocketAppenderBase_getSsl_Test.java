package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_getSsl_Test {

    private SSLServerSocketAppenderBase<Object> appender;

    /**
     * Simple concrete implementation required to instantiate the abstract base class.
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for testing
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for testing
            return null;
        }
    }

    /**
     * Sub‑class of {@link SSLConfiguration} used to verify type preservation.
     */
    private static class MySSLConfig extends SSLConfiguration {
        // No extra behaviour; the class exists solely for type‑checking tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new InstrumentedSSLServerSocketAppenderBase();
    }

    @Test
    void getSsl_createsNewInstanceWhenNull() {
        // First call should create a new SSLConfiguration
        SSLConfiguration cfg1 = appender.getSsl();
        assertNotNull(cfg1, "getSsl() should never return null");
        // Second call should return the same instance (no new object created)
        SSLConfiguration cfg2 = appender.getSsl();
        assertSame(cfg1, cfg2, "Subsequent calls must return the same SSLConfiguration instance");
    }

    @Test
    void getSsl_returnsInjectedInstance() {
        SSLConfiguration customConfig = new SSLConfiguration();
        appender.setSsl(customConfig);
        SSLConfiguration retrieved = appender.getSsl();
        assertSame(customConfig, retrieved, "When a configuration is set via setSsl(), getSsl() must return that exact instance");
    }

    @Test
    void sslField_isNullBeforeFirstCall_andNonNullAfter() throws Exception {
        // Verify initial state via reflection
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        assertNull(sslField.get(appender), "ssl field must be null before first getSsl()");
        // Trigger lazy initialization
        SSLConfiguration cfg = appender.getSsl();
        assertNotNull(cfg, "getSsl() must return a non‑null configuration");
        // Verify the field is now populated
        Object fieldValue = sslField.get(appender);
        assertSame(cfg, fieldValue, "ssl field should hold the instance returned by getSsl()");
    }

    @Test
    void sslField_referenceRemainsStableAfterMultipleCalls() throws Exception {
        // initialise
        SSLConfiguration first = appender.getSsl();
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        Object afterFirst = sslField.get(appender);
        // second call
        SSLConfiguration second = appender.getSsl();
        Object afterSecond = sslField.get(appender);
        assertSame(first, second, "Both getSsl() calls must return the same instance");
        assertSame(afterFirst, afterSecond, "The private ssl field must keep the same reference");
    }

    @Test
    void setSsl_null_clearsField_andSubsequentCallCreatesNewInstance() throws Exception {
        // Initialise with default instance
        SSLConfiguration original = appender.getSsl();
        // Clear the field
        appender.setSsl(null);
        Field sslField = SSLServerSocketAppenderBase.class.getDeclaredField("ssl");
        sslField.setAccessible(true);
        assertNull(sslField.get(appender), "ssl field should be null after setSsl(null)");
        // Next call must create a fresh instance
        SSLConfiguration fresh = appender.getSsl();
        assertNotNull(fresh, "A new SSLConfiguration must be created after clearing");
        assertNotSame(original, fresh, "The new instance must be different from the original");
    }

    @Test
    void setSsl_null_multipleGetSslCallsReturnSameFreshInstance() {
        // Set a custom config first
        SSLConfiguration custom = new SSLConfiguration();
        appender.setSsl(custom);
        // Clear it
        appender.setSsl(null);
        // First call after clearing creates a new instance
        SSLConfiguration first = appender.getSsl();
        // Second call must return the same instance
        SSLConfiguration second = appender.getSsl();
        assertNotNull(first);
        assertSame(first, second, "After setSsl(null), subsequent getSsl() calls must return the same new instance");
    }

    @Test
    void eachAppenderMaintainsItsOwnSslConfiguration() {
        SSLServerSocketAppenderBase<Object> appenderA = new InstrumentedSSLServerSocketAppenderBase();
        SSLServerSocketAppenderBase<Object> appenderB = new InstrumentedSSLServerSocketAppenderBase();
        SSLConfiguration cfgA = appenderA.getSsl();
        SSLConfiguration cfgB = appenderB.getSsl();
        assertNotSame(cfgA, cfgB, "Two distinct appender instances must not share the same SSLConfiguration");
    }

    @Test
    void settingCustomConfigOnOneInstanceDoesNotAffectAnother() {
        SSLServerSocketAppenderBase<Object> appenderA = new InstrumentedSSLServerSocketAppenderBase();
        SSLServerSocketAppenderBase<Object> appenderB = new InstrumentedSSLServerSocketAppenderBase();
        SSLConfiguration custom = new SSLConfiguration();
        appenderA.setSsl(custom);
        // appenderB should still get a freshly created config, not the custom one
        SSLConfiguration cfgB = appenderB.getSsl();
        assertNotSame(custom, cfgB, "Custom config set on one instance must not leak to another");
    }

//     @Test
//     void customSslConfiguration_propertiesArePreservedAfterRetrieval() {
//         SSLConfiguration custom = new SSLConfiguration();
//         // Assume SSLConfiguration has a setter/getter for keystore (real API may differ)
//         custom.setKeyStore("myKeystore");
//         custom.setKeyStorePassword("secret");
//         appender.setSsl(custom);
//         SSLConfiguration retrieved = appender.getSsl();
//         assertSame(custom, retrieved, "Retrieved configuration must be the same instance that was set");
//         assertEquals("myKeystore", retrieved.getKeyStore(), "Keystore property must be preserved");
//         assertEquals("secret", retrieved.getKeyStorePassword(), "Keystore password must be preserved");
//     }

    @Test
    void setSsl_withSubclass_preservesExactType() {
        MySSLConfig myConfig = new MySSLConfig();
        appender.setSsl(myConfig);
        SSLConfiguration result = appender.getSsl();
        assertSame(myConfig, result, "Returned instance must be the exact object injected");
        assertTrue(result instanceof MySSLConfig, "Returned instance must retain subclass type");
    }

    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 5, 10 })
    void repeatedGetSsl_callsDoNotCreateNewInstances(int repetitions) {
        SSLConfiguration first = appender.getSsl();
        for (int i = 0; i < repetitions; i++) {
            SSLConfiguration next = appender.getSsl();
            assertSame(first, next, "All getSsl() calls must return the same instance");
        }
    }
}