package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.ExecutorServiceUtil;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SSLServerSocketAppenderBase_setSsl_Test {

//     private MockContext context;

    private SSLServerSocketAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation of {@link SSLServerSocketAppenderBase}
     * required for instantiation in the tests.
     */
    private static class InstrumentedSSLServerSocketAppenderBase extends SSLServerSocketAppenderBase<Object> {

        @Override
        protected void postProcessEvent(Object event) {
            // No‑op for testing purposes.
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // No‑op for testing purposes.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh ContextBase and appender before each test.
        context = new ContextBase();
        appender = new InstrumentedSSLServerSocketAppenderBase();
        appender.setContext(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> provideSetSslCases() {
        return Stream.of(// non‑null case
        Arguments.of(new SSLConfiguration()), // null case
        Arguments.of((SSLConfiguration) null));
    }

    /* -------------------------------------------------------------
     *  Helper methods for reflective access to SSLConfiguration internals.
     *  -------------------------------------------------------------
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> current = clazz;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + name + "' not found in class hierarchy of " + clazz);
    }

//     @Test
//     void setSsl_assignsConfiguration_correctly() {
//         // When: the configuration is set on the appender
//         appender.setSsl(ssl);
//         // Then: the getter reflects the value that was set
//         if (ssl == null) {
//             assertNull(appender.getSsl(), "SSL configuration should be null after setSsl(null)");
//         } else {
//             assertNotNull(appender.getSsl(), "SSL configuration should not be null after setSsl(non‑null)");
//             assertSame(ssl, appender.getSsl(), "The SSL configuration returned by getSsl should be the same instance that was set");
//         }
//     }

    @Test
    void getSsl_returnsNull_whenNotSet() {
        // By default, no SSL configuration has been provided
        assertNull(appender.getSsl(), "SSL configuration should be null before setSsl is invoked");
    }

    /* -------------------------------------------------------------
     *  Group: setSsl_overwrite
     *  -------------------------------------------------------------
     *  Verify that a second call to setSsl overwrites the first.
     */
    @Test
    void setSsl_overwrite_lastConfigurationWins() {
        SSLConfiguration first = new SSLConfiguration();
        SSLConfiguration second = new SSLConfiguration();
        appender.setSsl(first);
        assertSame(first, appender.getSsl(), "First configuration should be stored after first setSsl call");
        appender.setSsl(second);
        assertSame(second, appender.getSsl(), "Second configuration should overwrite the first one");
    }

    /* -------------------------------------------------------------
     *  Group: setSsl_sameInstance
     *  -------------------------------------------------------------
     *  Setting the same instance twice must not change the stored reference.
     */
    @Test
    void setSsl_sameInstance_twice_keepsReferenceUnchanged() {
        SSLConfiguration config = new SSLConfiguration();
        appender.setSsl(config);
        assertSame(config, appender.getSsl(), "Configuration should be stored after first setSsl");
        // Call setSsl again with the *same* object reference
        appender.setSsl(config);
        assertSame(config, appender.getSsl(), "Stored reference should remain the same after setting the identical instance again");
    }

    /* -------------------------------------------------------------
     *  Group: setSsl_mutableConfiguration
     *  -------------------------------------------------------------
     *  Because setSsl stores the reference, external mutation of the
     *  configuration object must be observable via getSsl().
     */
    @Test
    void setSsl_mutableConfiguration_mutationsAreVisible() throws Exception {
        SSLConfiguration config = new SSLConfiguration();
        // Store the configuration in the appender
        appender.setSsl(config);
        assertSame(config, appender.getSsl(), "Configuration should be stored correctly before mutation");
        // Mutate a private field (keyStorePassword) via reflection.
        setPrivateField(config, "keyStorePassword", "secret");
        // Verify that the mutation is visible through the appender's view.
        String retrievedPassword = (String) getPrivateField(appender.getSsl(), "keyStorePassword");
        assertEquals("secret", retrievedPassword, "Password mutation on the original SSLConfiguration should be reflected via getSsl()");
    }

    /* -------------------------------------------------------------
     *  Group: setSsl_nullAfterNonNull
     *  -------------------------------------------------------------
     *  After a non‑null configuration, calling setSsl(null) must clear it.
     */
    @Test
    void setSsl_nullAfterNonNull_clearsConfiguration() {
        SSLConfiguration nonNull = new SSLConfiguration();
        appender.setSsl(nonNull);
        assertNotNull(appender.getSsl(), "Configuration should be present after first setSsl(non‑null)");
        appender.setSsl(null);
        assertNull(appender.getSsl(), "Configuration should be null after setSsl(null) following a non‑null value");
    }

    /* -------------------------------------------------------------
     *  Group: setSsl_nonNullAfterNull
     *  -------------------------------------------------------------
     *  Starting from a null state, a subsequent non‑null setSsl must store the value.
     */
    @Test
    void setSsl_nonNullAfterNull_storesNewConfiguration() {
        // Initially no configuration has been set.
        assertNull(appender.getSsl(), "Initial SSL configuration should be null");
        SSLConfiguration newConfig = new SSLConfiguration();
        appender.setSsl(newConfig);
        assertSame(newConfig, appender.getSsl(), "After setting a non‑null configuration, getSsl should return that instance");
    }
}