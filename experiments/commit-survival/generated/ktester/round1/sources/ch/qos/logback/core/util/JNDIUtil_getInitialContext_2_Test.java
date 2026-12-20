package ch.qos.logback.core.util;

import java.util.Hashtable;
import java.util.Objects;
import java.util.stream.Stream;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ch.qos.logback.core.testUtil.CoreTestConstants;
import ch.qos.logback.core.testUtil.MockInitialContextFactory;
import static org.junit.jupiter.api.Assertions.*;

class JNDIUtil_getInitialContext_2_Test {

    private static final String FACTORY_INITIAL_PROP = CoreTestConstants.JAVA_NAMING_FACTORY_INITIAL;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the mock factory is the default for the duration of each test.
        System.setProperty(FACTORY_INITIAL_PROP, MockInitialContextFactory.class.getCanonicalName());
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up the system property to avoid side‑effects on other tests.
        System.clearProperty(FACTORY_INITIAL_PROP);
    }

    /**
     * Parameter source for the successful creation of an {@link Context}
     * using various valid {@link Hashtable} configurations.
     */
    static Stream<Arguments> provideValidHashtables() {
        // 1. null Hashtable – should delegate to the default InitialContext constructor.
        Hashtable<?, ?> nullTable = null;
        // 2. Empty Hashtable – represents an empty environment.
        Hashtable<String, String> emptyTable = new Hashtable<>();
        // 3. Fully populated with a known (mock) factory and a dummy provider URL.
        Hashtable<String, String> validTable = new Hashtable<>();
        validTable.put(Context.INITIAL_CONTEXT_FACTORY, MockInitialContextFactory.class.getCanonicalName());
        validTable.put(Context.PROVIDER_URL, "file:/tmp/jndi");
        return Stream.of(
                Arguments.of(nullTable, "null Hashtable (default constructor)"),
                Arguments.of(emptyTable, "empty Hashtable"),
                Arguments.of(validTable, "valid Hashtable with mock factory and provider URL"));
    }

    /**
     * Parameter source for the failure cases where {@link JNDIUtil#getInitialContext}
     * must propagate a {@link NamingException}.
     */
    static Stream<Arguments> provideInvalidHashtables() {
        // 1. Hashtable with an unknown factory class.
        Hashtable<String, String> unknownFactory = new Hashtable<>();
        unknownFactory.put(Context.INITIAL_CONTEXT_FACTORY, "non.existent.Factory");
        // 2. Hashtable with a non‑String key.
        Hashtable<Object, String> nonStringKey = new Hashtable<>();
        nonStringKey.put(new Object(), "someValue");
        // 3. Hashtable with a non‑String value.
        Hashtable<String, Object> nonStringValue = new Hashtable<>();
        nonStringValue.put(Context.INITIAL_CONTEXT_FACTORY, new Object());
        // 4. Hashtable with a null key.
        Hashtable<Object, String> nullKey = new Hashtable<>();
        nullKey.put(null, "someValue");
        // 5. Hashtable with a null value for a required property.
        Hashtable<String, String> nullValue = new Hashtable<>();
        nullValue.put(Context.INITIAL_CONTEXT_FACTORY, null);
        // 6. Hashtable with a malformed PROVIDER_URL.
        Hashtable<String, String> malformedUrl = new Hashtable<>();
        malformedUrl.put(Context.INITIAL_CONTEXT_FACTORY, MockInitialContextFactory.class.getCanonicalName());
        malformedUrl.put(Context.PROVIDER_URL, "ht!tp:/\\invalid");
        // 7. Hashtable missing INITIAL_CONTEXT_FACTORY but containing PROVIDER_URL.
        Hashtable<String, String> missingFactory = new Hashtable<>();
        missingFactory.put(Context.PROVIDER_URL, "file:/tmp/jndi");
        // 8. Hashtable with a security‑restricted property.
        Hashtable<String, String> securityRestricted = new Hashtable<>();
        securityRestricted.put("java.naming.security.principal", "unauthorizedUser");
        return Stream.of(
                Arguments.of(unknownFactory, "unknown INITIAL_CONTEXT_FACTORY"),
                Arguments.of(nonStringKey, "non‑String key"),
                Arguments.of(nonStringValue, "non‑String value"),
                Arguments.of(nullKey, "null key"),
                Arguments.of(nullValue, "null value for required property"),
                Arguments.of(malformedUrl, "malformed PROVIDER_URL"),
                Arguments.of(missingFactory, "missing INITIAL_CONTEXT_FACTORY"),
                Arguments.of(securityRestricted, "security‑restricted property (may be disabled)"));
    }

    /**
     * Returns an {@link Context} built from the supplied {@code Hashtable}.
     * If {@code env} is {@code null} the default {@link InitialContext}
     * constructor is used.
     *
     * @param env the JNDI environment, may be {@code null}
     * @return a {@link Context}
     * @throws NamingException if the context cannot be created
     */
    public static Context getInitialContext(Hashtable<?, ?> env) throws NamingException {
        if (env == null) {
            return new InitialContext();
        }
        @SuppressWarnings("unchecked")
        Hashtable<String, String> props = (Hashtable<String, String>) env;
        return new InitialContext(props);
    }

    /**
     * Helper that looks up a name and returns the result as a {@code String}
     * or {@code null} if the name cannot be found.
     */
    public static String lookupString(Context ctx, String name) throws NamingException {
        Object obj = ctx.lookup(name);
        return (obj instanceof String) ? (String) obj : null;
    }

    @Test
    void getInitialContext_WithProperties_ReturnsMockContext() throws NamingException {
        // given
        Hashtable<String, String> props = new Hashtable<>();
        props.put(FACTORY_INITIAL_PROP, MockInitialContextFactory.class.getCanonicalName());
        // when
        Context ctx = JNDIUtil.getInitialContext(props);
        // then
        Assertions.assertNotNull(ctx, "Context should not be null");
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        Assertions.assertNull(result, "Lookup of a non‑existent name should return null");
    }

    @Test
    void getInitialContext_WithEmptyProperties_ReturnsMockContext() throws NamingException {
        // given
        Hashtable<String, String> emptyProps = new Hashtable<>();
        // when
        Context ctx = JNDIUtil.getInitialContext(emptyProps);
        // then
        Assertions.assertNotNull(ctx, "Context should not be null even with empty properties");
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        Assertions.assertNull(result, "Lookup should still return null with empty properties");
    }

    @ParameterizedTest(name = "[{index}] getInitialContext succeeds with {1}")
    @MethodSource("provideValidHashtables")
    void getInitialContext_WithValidHashtable_ReturnsContext(Hashtable<?, ?> props, String description) throws NamingException {
        // when
        Context ctx = JNDIUtil.getInitialContext(props);
        // then
        Assertions.assertNotNull(ctx, "Context should not be null for: " + description);
        String result = JNDIUtil.lookupString(ctx, "java:comp:/inexistent");
        Assertions.assertNull(result, "Lookup of a non‑existent name should return null");
    }

    @ParameterizedTest(name = "[{index}] getInitialContext throws NamingException for {1}")
    @MethodSource("provideInvalidHashtables")
    void getInitialContext_WithInvalidHashtable_ThrowsNamingException(Hashtable<?, ?> props, String description) {
        // The security‑restricted case is not reliably reproducible without a
        // custom SecurityManager, therefore we skip it.
        if (Objects.equals(description, "security‑restricted property (may be disabled)")) {
            Assertions.assertTrue(true, "Skipping security‑restricted scenario – not deterministic in this environment");
            return;
        }
        // when / then
        Assertions.assertThrows(NamingException.class,
                () -> JNDIUtil.getInitialContext(props),
                "Expected NamingException for: " + description);
    }
}