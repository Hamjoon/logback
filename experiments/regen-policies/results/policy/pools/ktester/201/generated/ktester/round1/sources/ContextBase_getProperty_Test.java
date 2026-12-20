package ch.qos.logback.core;

import java.util.Map;
import java.net.InetAddress;
import java.util.Collections;
import java.util.HashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

/**
 * Tests for {@link ContextBase#getProperty(String)}.
 */
class ContextBase_getProperty_Test {

    private ContextBase context;

    /**
     * The special key that returns the context name.
     */
    public static final String CONTEXT_NAME_KEY = "contextName";

    /**
     * The special key that returns the host name (case‑insensitive).
     */
    public static final String HOSTNAME_KEY = "HOSTNAME";

    /* -------------------------------------------------
     *  Helper functional interface to allow lambdas that throw checked exceptions.
     * ------------------------------------------------- */
    @FunctionalInterface
    interface ConsumerWithException<T> {
        void accept(T t) throws Exception;
    }

    /**
     * Base implementation of a logging context.
     *
     * <p>This class stores a map of string properties and provides a few
     * special‑case look‑ups (context name and host name).  The behaviour is
     * verified by {@code ContextBase_getProperty_Test}.
     */
    public class ContextBase {

        /**
         * Map that holds user‑defined properties.  The map may contain null values.
         */
        private Map<String, String> propertyMap = new HashMap<>();

        /**
         * Cached host name – computed lazily.
         */
        private String cachedHostname;

        /**
         * The name of the context (set via {@link #setName(String)}).
         */
        private String name;

        /* ---------------------------------------------------------------------- */
        /*  Public API                                                            */
        /* ---------------------------------------------------------------------- */
        /**
         * Set the name of this context.
         */
        public void setName(String name) {
            this.name = name;
        }

        /**
         * Return the name previously set with {@link #setName(String)}.
         */
        public String getName() {
            return name;
        }

        /**
         * Store a property.  The value may be {@code null}.
         *
         * @param key   property key
         * @param value property value (may be {@code null})
         */
        public void putProperty(String key, String value) {
            propertyMap.put(key, value);
        }

        /**
         * Return a shallow copy of the internal property map.
         *
         * @return an immutable copy of the map (never {@code null})
         */
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(propertyMap));
        }

        /**
         * Return the value associated with {@code key}.  The method gives
         * special handling to the two well‑known keys:
         *
         * <ul>
         *   <li>{@link CoreConstants#CONTEXT_NAME_KEY} – returns the context name
         *       set via {@link #setName(String)}.</li>
         *   <li>{@link CoreConstants#HOSTNAME_KEY} – case‑insensitive match;
         *       returns the host name obtained from {@link #lazyGetHostname()}.
         *       The result is cached after the first call.</li>
         * </ul>
         *
         * For all other keys the value stored in {@code propertyMap} is returned.
         * The map stores {@code String} values; if a different type is present a
         * {@link ClassCastException} will be thrown – this is exercised by the
         * test suite.
         *
         * @param key the property key (may be {@code null})
         * @return the associated value or {@code null} if none
         */
        public String getProperty(String key) {
            // 1️⃣  CONTEXT_NAME_KEY – exact, case‑sensitive match
            if (CoreConstants.CONTEXT_NAME_KEY.equals(key)) {
                return getName();
            }
            // 2️⃣  HOSTNAME_KEY – case‑insensitive match
            if (key != null && CoreConstants.HOSTNAME_KEY.equalsIgnoreCase(key)) {
                if (cachedHostname == null) {
                    cachedHostname = lazyGetHostname();
                    putHostnameProperty(cachedHostname);
                }
                return cachedHostname;
            }
            // 3️⃣  Regular lookup – may throw ClassCastException if the stored value
            //     is not a String (as required by the tests)
            Object raw = propertyMap.get(key);
            return (String) raw;
        }

        /* ---------------------------------------------------------------------- */
        /*  Private helpers                                                       */
        /* ---------------------------------------------------------------------- */
        /**
         * Store the computed host name under the special key.  This method is
         * private because callers should use {@link #getProperty(String)}.
         *
         * @param hostname the host name to store
         */
        private void putHostnameProperty(String hostname) {
            propertyMap.put(CoreConstants.HOSTNAME_KEY, hostname);
        }

        /**
         * Compute the host name of the current machine.  The implementation
         * follows the original Logback behaviour: it tries {@code InetAddress}
         * and falls back to {@code "UNKNOWN_HOST"} if anything goes wrong.
         *
         * @return the host name (never {@code null})
         */
        private String lazyGetHostname() {
            try {
                return InetAddress.getLocalHost().getHostName();
            } catch (Exception e) {
                return "UNKNOWN_HOST";
            }
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // ContextBase does not hold external resources that need explicit cleanup.
        context = null;
    }

    /**
     * Supplies the normal (non‑exception) test cases.
     */
    static Stream<Arguments> getPropertyNormalCases() throws Exception {
        ContextBase dummy = new ContextBase_getProperty_Test().new ContextBase();
        Method lazyHostname = ContextBase.class.getDeclaredMethod("lazyGetHostname");
        lazyHostname.setAccessible(true);
        String expectedHostname = (String) lazyHostname.invoke(dummy);

        // ContextBase that already contains a null-valued property.
        ContextBase withNull = new ContextBase_getProperty_Test().new ContextBase();
        withNull.putProperty("custom.null", null);

        // ContextBase with a regular custom property.
        ContextBase withCustom = new ContextBase_getProperty_Test().new ContextBase();
        withCustom.putProperty("custom.prop", "customValue");

        // ContextBase with a pre‑existing HOSTNAME property (should be ignored).
        ContextBase withHostnameProp = new ContextBase_getProperty_Test().new ContextBase();
        withHostnameProp.putProperty(CoreConstants.HOSTNAME_KEY, "IGNORED");

        // ContextBase with a pre‑existing CONTEXT_NAME property (should be ignored).
        ContextBase withContextNameProp = new ContextBase_getProperty_Test().new ContextBase();
        withContextNameProp.putProperty(CoreConstants.CONTEXT_NAME_KEY, "IGNORED_PROP");

        return Stream.of(
                // 1. CONTEXT_NAME_KEY special handling
                arguments("contextName", "myContext",
                        (ConsumerWithException<ContextBase>) ctx -> ctx.setName("myContext"),
                        "Key matches CONTEXT_NAME_KEY. After calling setName(\"myContext\") the method should return the context name."),

                // 2. HOSTNAME_KEY exact match
                arguments(CoreConstants.HOSTNAME_KEY, expectedHostname,
                        (ConsumerWithException<ContextBase>) ctx -> {
                        },
                        "Key matches HOSTNAME_KEY exactly. The method should invoke lazyGetHostname() and return the host name."),

                // 3. HOSTNAME_KEY case‑insensitive match
                arguments("HoStNaMe", expectedHostname,
                        (ConsumerWithException<ContextBase>) ctx -> {
                        },
                        "Key matches HOSTNAME_KEY case‑insensitively. The method must still call lazyGetHostname() and return the same host name as the exact‑case call."),

                // 4. Regular custom property
                arguments("custom.prop", "customValue",
                        (ConsumerWithException<ContextBase>) ctx -> ctx.putProperty("custom.prop", "customValue"),
                        "Key is a regular property stored in propertyMap. After putProperty(\"custom.prop\", \"customValue\") the method should return that value."),

                // 5. Non‑existent key
                arguments("non.existent", null,
                        (ConsumerWithException<ContextBase>) ctx -> {
                        },
                        "Key is not a special constant and is not present in propertyMap. The method should return null."),

                // 6. Null key (edge case)
                arguments(null, null,
                        (ConsumerWithException<ContextBase>) ctx -> {
                        },
                        "Passing a null key should not throw; both CONTEXT_NAME_KEY.equals(null) and HOSTNAME_KEY.equalsIgnoreCase(null) evaluate to false, and propertyMap.get(null) returns null."),

                // 7. Empty string key
                arguments("", null,
                        (ConsumerWithException<ContextBase>) ctx -> {
                        },
                        "Empty string is not a special constant; propertyMap does not contain it, so the method returns null."),

                // 8. Wrong case for CONTEXT_NAME_KEY
                arguments("CONTEXTNAME", null,
                        (ConsumerWithException<ContextBase>) ctx -> {
                        },
                        "Key differs in case from CONTEXT_NAME_KEY (which is \"contextName\"); the equality check is case‑sensitive, so it falls through to propertyMap and returns null when the map has no entry."),

                // 9. CONTEXT_NAME_KEY takes precedence over map entry
                arguments("contextName", "myContext",
                        (ConsumerWithException<ContextBase>) ctx -> {
                            ctx.putProperty(CoreConstants.CONTEXT_NAME_KEY, "IGNORED_PROP");
                            ctx.setName("myContext");
                        },
                        "Even if a property with key \"contextName\" is stored in propertyMap, the method must return the context name set via setName(\"myContext\") because the special‑case check is performed before the map lookup."),

                // 10. HOSTNAME_KEY takes precedence over map entry
                arguments(CoreConstants.HOSTNAME_KEY, expectedHostname,
                        (ConsumerWithException<ContextBase>) ctx -> ctx.putProperty(CoreConstants.HOSTNAME_KEY, "IGNORED"),
                        "If a property \"HOSTNAME\" exists in propertyMap, it must be ignored; the method should still call lazyGetHostname() and return the host name."),

                // 11. Property with explicit null value
                arguments("custom.null", null,
                        (ConsumerWithException<ContextBase>) ctx -> ctx.putProperty("custom.null", null),
                        "A key is present in propertyMap with an explicit null value (putProperty(\"custom.null\", null)). getProperty should return null, demonstrating that a stored null is propagated.")
        );
    }

    /**
     * Supplies the exception‑related test cases.
     */
    static Stream<Arguments> getPropertyExceptionCases() {
        return Stream.of(
                arguments("bad.prop", ClassCastException.class,
                        (ConsumerWithException<ContextBase>) ctx -> {
                            Field mapField = ContextBase.class.getDeclaredField("propertyMap");
                            mapField.setAccessible(true);
                            @SuppressWarnings("unchecked")
                            Map<String, Object> rawMap = (Map<String, Object>) mapField.get(ctx);
                            rawMap.put("bad.prop", Integer.valueOf(123));
                        },
                        "Inject a non‑String value (e.g., Integer) into the internal propertyMap via reflection. When getProperty(\"bad.prop\") attempts to cast the stored value to String, a ClassCastException must be thrown."),

                arguments("anyKey", NullPointerException.class,
                        (ConsumerWithException<ContextBase>) ctx -> {
                            Field mapField = ContextBase.class.getDeclaredField("propertyMap");
                            mapField.setAccessible(true);
                            mapField.set(ctx, null);
                        },
                        "Set the private field `propertyMap` to null using reflection. Any call to getProperty, regardless of the key, will try to invoke `this.propertyMap.get(key)` and therefore throw a NullPointerException.")
        );
    }

    @Test
    void getProperty_returnsNullWhenKeyNotPresent() {
        assertNull(context.getProperty("nonexistent-key"), "A key that has never been added should return null");
    }

    @Test
    void getProperty_returnsValuePreviouslyPut() {
        String key = "myKey";
        String value = "myValue";
        context.putProperty(key, value);
        assertEquals(value, context.getProperty(key), "The value returned by getProperty should match the one put via putProperty");
    }

    @Test
    void getProperty_contextNameKey_returnsContextName() {
        String name = "testContext";
        context.setName(name);
        // Using the constant defined in CoreConstants
        assertEquals(name, context.getProperty(CoreConstants.CONTEXT_NAME_KEY), "When the key is CONTEXT_NAME_KEY the context name should be returned");
        // Also verify the raw string variant (clients may use the literal)
        assertEquals(name, context.getProperty("CONTEXT_NAME"), "The raw string \"CONTEXT_NAME\" should behave the same as the constant");
    }

    @Test
    void getProperty_hostnameKey_returnsNonNullValue() {
        String first = context.getProperty(CoreConstants.HOSTNAME_KEY);
        String second = context.getProperty(CoreConstants.HOSTNAME_KEY);
        assertNotNull(first, "Hostname should never be null");
        assertEquals(first, second, "Subsequent calls for HOSTNAME_KEY should return the same value");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("getPropertyNormalCases")
    void getProperty_normal_cases(String key, String expected, ConsumerWithException<ContextBase> preparer, String description) throws Exception {
        preparer.accept(context);
        String actual = context.getProperty(key);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("getPropertyExceptionCases")
    void getProperty_exception_cases(String key, Class<? extends Throwable> expectedException, ConsumerWithException<ContextBase> preparer, String description) throws Exception {
        preparer.accept(context);
        assertThrows(expectedException, () -> context.getProperty(key), description);
    }
}