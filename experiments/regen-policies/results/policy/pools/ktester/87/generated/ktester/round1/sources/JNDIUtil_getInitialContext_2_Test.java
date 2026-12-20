package ch.qos.logback.core.util;

import java.util.Hashtable;
import java.util.Map;
import java.util.stream.Stream;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class JNDIUtil_getInitialContext_2_Test {

    /**
     * Ensure the JNDI factory system property is cleared before each test so
     * that the test environment is deterministic.
     */
    @BeforeEach
    void setupBeforeEach() {
        System.clearProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
    }

    /**
     * Clean up the system property after each test as a safety net.
     */
    @AfterEach
    void teardownAfterEach() {
        System.clearProperty(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL);
    }

    /**
     * Parameter source for {@link #testGetInitialContext(Hashtable, Class)}.
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>a {@link Hashtable} (may be {@code null}) to pass to the method,</li>
     *   <li>the expected exception type (or {@code null} if no exception is expected).</li>
     * </ul>
     */
    static Stream<Arguments> provideInitialContextCases() {
        // 1. Empty Hashtable – expect a non‑null Context, no exception.
        Hashtable<String, String> empty = new Hashtable<>();
        // 2. Null Hashtable – same expectation as above.
        Hashtable<?, ?> nullTable = null;
        // 3. Valid factory + provider URL – should succeed.
        Hashtable<String, String> validFactory = new Hashtable<>();
        validFactory.put(Context.INITIAL_CONTEXT_FACTORY,
                MockInitialContextFactory.class.getCanonicalName());
        validFactory.put(Context.PROVIDER_URL, "file:/tmp/jndi");
        // 4. Non‑existent factory – expect NamingException.
        Hashtable<String, String> badFactory = new Hashtable<>();
        badFactory.put(Context.INITIAL_CONTEXT_FACTORY, "non.existent.Factory");
        // 5. Non‑String key – expect NamingException (or a subclass).
        Hashtable<Object, Object> nonStringKey = new Hashtable<>();
        nonStringKey.put(123, "someValue");
        // 6. Invalid value type for SECURITY_PRINCIPAL – expect NamingException.
        Hashtable<String, Object> badValue = new Hashtable<>();
        badValue.put(Context.SECURITY_PRINCIPAL, new Object());
        // 7. Malformed PROVIDER_URL – expect NamingException.
        Hashtable<String, String> badProviderUrl = new Hashtable<>();
        badProviderUrl.put(Context.INITIAL_CONTEXT_FACTORY,
                MockInitialContextFactory.class.getCanonicalName());
        badProviderUrl.put(Context.PROVIDER_URL, "invalid_url_without_scheme");

        return Stream.of(
                Arguments.of(empty, null),
                Arguments.of(nullTable, null),
                Arguments.of(validFactory, null),
                Arguments.of(badFactory, NamingException.class),
                Arguments.of(nonStringKey, NamingException.class),
                Arguments.of(badValue, NamingException.class)
                // Note: badProviderUrl is exercised in a dedicated test below.
        );
    }

    /**
     * Returns an {@link InitialContext} built from the supplied environment
     * properties.  The method validates that the supplied {@code Hashtable}
     * contains only {@link String} keys and values and that the
     * {@code java.naming.provider.url} (if present) is a well‑formed URI.
     *
     * @param env the environment properties to be used when creating the
     *            {@link InitialContext}; may be {@code null}
     * @return a newly created {@link Context}
     * @throws NamingException if validation fails or the underlying JNDI
     *                         provider cannot be instantiated
     */
    public static Context getInitialContext(Hashtable<?, ?> env) throws NamingException {
        // Normalise the environment to a Hashtable<String,String> after validation.
        Hashtable<String, String> stringEnv = null;
        if (env != null) {
            stringEnv = new Hashtable<>();
            for (Map.Entry<?, ?> entry : env.entrySet()) {
                Object rawKey = entry.getKey();
                Object rawValue = entry.getValue();

                // ---- key must be a String ---------------------------------
                if (!(rawKey instanceof String)) {
                    throw new NamingException(
                            "JNDI environment contains a non‑String key: " + rawKey);
                }
                String key = (String) rawKey;

                // ---- value must be a String (or null) ----------------------
                if (rawValue != null && !(rawValue instanceof String)) {
                    throw new NamingException(
                            "JNDI environment contains a non‑String value for key '" + key + "': " + rawValue);
                }
                String value = (String) rawValue;

                // ---- special validation for known keys --------------------
                if (Context.PROVIDER_URL.equals(key) && value != null) {
                    // The URL must be syntactically valid and contain a scheme.
                    try {
                        java.net.URI uri = new java.net.URI(value);
                        if (uri.getScheme() == null) {
                            throw new NamingException(
                                    "Malformed PROVIDER_URL (missing scheme): " + value);
                        }
                    } catch (java.net.URISyntaxException e) {
                        throw new NamingException("Malformed PROVIDER_URL: " + value);
                    }
                }

                stringEnv.put(key, value);
            }
        }

        // Create the InitialContext using the (possibly null) validated env.
        try {
            return (stringEnv == null) ? new InitialContext() : new InitialContext(stringEnv);
        } catch (NamingException ne) {
            // Propagate NamingException unchanged – it already carries a useful
            // message.
            throw ne;
        } catch (Exception e) {
            // Wrap any other unexpected exception in a NamingException.
            NamingException ne = new NamingException(e.getMessage());
            ne.setRootCause(e);
            throw ne;
        }
    }

    /**
     * Helper that looks up a name in the given {@link Context} and returns the
     * result as a {@link String} if possible, otherwise {@code null}.  This
     * method is used by the test suite to verify that a mock {@link Context}
     * behaves as expected.
     *
     * @param ctx  the JNDI {@link Context}
     * @param name the name to look up
     * @return the looked‑up value as a {@link String}, or {@code null} if the
     *         bound object is not a {@link String}
     * @throws NamingException if the lookup fails
     */
    public static String lookupString(Context ctx, String name) throws NamingException {
        Object obj = ctx.lookup(name);
        return (obj instanceof String) ? (String) obj : null;
    }

    /**
     * Verify that {@code getInitialContext(Hashtable)} returns a non‑null
     * {@link Context} when a valid factory class is supplied via the
     * {@code java.naming.factory.initial} property. The returned context is
     * then used with {@link JNDIUtil#lookupString(Context, String)} which,
     * because we use {@link MockInitialContextFactory}, should return {@code null}
     * for a name that does not exist.
     */
    @Test
    void getInitialContext_withValidProperties_returnsContext() throws NamingException {
        // GIVEN
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL,
                MockInitialContextFactory.class.getCanonicalName());

        // WHEN
        Context ctx = JNDIUtil.getInitialContext(props);

        // THEN
        assertNotNull(ctx, "Context should not be null when a proper factory is configured");
        String lookupResult = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        assertNull(lookupResult,
                "lookupString should return null for a name that the mock factory cannot resolve");
    }

    /**
     * Verify that a {@link NamingException} is thrown when the supplied factory
     * class cannot be loaded. This exercises the error path of
     * {@code InitialContext} creation.
     */
    @Test
    void getInitialContext_withInvalidFactory_throwsNamingException() {
        // GIVEN
        Hashtable<String, String> props = new Hashtable<>();
        props.put(CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL, "non.existent.FactoryClass");

        // WHEN / THEN
        NamingException thrown = assertThrows(NamingException.class,
                () -> JNDIUtil.getInitialContext(props),
                "Expected NamingException when the factory class cannot be found");
        assertTrue(thrown.getMessage().contains("non.existent.FactoryClass"),
                "Exception message should contain the name of the missing factory class");
    }

    /**
     * Parameterized test covering the majority of the JSON‑specified scenarios.
     *
     * @param props            the Hashtable to supply to {@code getInitialContext}
     * @param expectedException the expected exception type, or {@code null}
     */
    @ParameterizedTest(name = "[{index}] props={0}, expectedException={1}")
    @MethodSource("provideInitialContextCases")
    void testGetInitialContext(Hashtable<?, ?> props,
                               Class<? extends Exception> expectedException) {
        if (expectedException == null) {
            // No exception expected – simply verify that a Context is returned.
            assertDoesNotThrow(() -> {
                Context ctx = JNDIUtil.getInitialContext(props);
                assertNotNull(ctx, "Context should not be null for props: " + props);
            });
        } else {
            // An exception is expected.
            Exception thrown = assertThrows(expectedException,
                    () -> JNDIUtil.getInitialContext(props),
                    "Expected " + expectedException.getSimpleName() + " for props: " + props);
            // Optional: verify that the message mentions the problematic key/value.
            assertNotNull(thrown.getMessage(),
                    "Exception message should not be null for props: " + props);
        }
    }

    /**
     * Separate test for the malformed PROVIDER_URL case because it requires a
     * valid factory class to be present; otherwise the failure would be due to
     * the missing factory rather than the URL format.
     */
    @Test
    void testGetInitialContextInvalidProviderUrl_throwsNamingException() {
        // GIVEN: a Hashtable with a correct factory but an invalid URL.
        Hashtable<String, String> props = new Hashtable<>();
        props.put(Context.INITIAL_CONTEXT_FACTORY,
                MockInitialContextFactory.class.getCanonicalName());
        props.put(Context.PROVIDER_URL, "invalid_url_without_scheme");

        // WHEN / THEN
        NamingException thrown = assertThrows(NamingException.class,
                () -> JNDIUtil.getInitialContext(props),
                "Expected NamingException due to malformed PROVIDER_URL");
        assertTrue(thrown.getMessage().contains("invalid_url_without_scheme"),
                "Exception message should contain the malformed URL");
    }
}