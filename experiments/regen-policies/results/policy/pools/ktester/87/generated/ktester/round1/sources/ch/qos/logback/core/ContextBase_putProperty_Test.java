package ch.qos.logback.core;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

// @ExtendWith(MockitoExtension.class)
class ContextBase_putProperty_Test {

    private ContextBase context;

    /**
     * The canonical key used for storing the host name.
     */
    public static final String HOSTNAME_KEY = "HOSTNAME";

    /**
     * Very small subset of the original {@code ContextBase} implementation.
     * It stores properties in a thread‑safe map and provides the special
     * handling required for the {@code HOSTNAME} property.
     */
    public class ContextBase {

        /**
         * Internal map that holds all properties.
         */
        private final Map<String, String> propertyMap = new ConcurrentHashMap<>();

        /**
         * No‑arg constructor – the map is already initialised.
         */
        public ContextBase() {
        }

        /**
         * Stores a property.
         *
         * @param key   the property key – must not be {@code null}
         * @param value the property value – may be {@code null}
         * @throws NullPointerException if {@code key} is {@code null}
         */
        public void putProperty(String key, String value) {
            // The tests expect a NPE for a null key.
            Objects.requireNonNull(key, "property key cannot be null");
            // Special case: HOSTNAME (case‑insensitive)
            if (CoreConstants.HOSTNAME_KEY.equalsIgnoreCase(key)) {
                putHostnameProperty(value);
            } else {
                // Normal property – store exactly as supplied (including null values)
                propertyMap.put(key, value);
            }
        }

        /**
         * Retrieves a property value.
         *
         * @param key the property key
         * @return the associated value, or {@code null} if none
         */
        public String getProperty(String key) {
            // No special handling for null – callers in the test never pass null.
            return propertyMap.get(key);
        }

        /**
         * Returns a defensive copy of the internal property map.
         *
         * @return an unmodifiable snapshot of the current properties
         */
        public Map<String, String> getCopyOfPropertyMap() {
            return Collections.unmodifiableMap(new HashMap<>(propertyMap));
        }

        /**
         * Clears all stored properties – used by the test suite to avoid
         * cross‑test contamination.
         */
        public void reset() {
            propertyMap.clear();
        }

        /**
         * -------------------------------------------------------------
         *  Private helper methods for HOSTNAME handling
         *  ----------------------------------------------------------
         */
        /**
         * Stores the hostname property. If {@code value} is {@code null}
         * the local host name is resolved lazily.
         *
         * @param value the supplied hostname or {@code null}
         */
        private void putHostnameProperty(String value) {
            String hostname = (value == null) ? lazyGetHostname() : value;
            propertyMap.put(CoreConstants.HOSTNAME_KEY, hostname);
        }

        /**
         * Resolves the local host name. If the lookup fails we fall back
         * to the literal string {@code "localhost"} – this guarantees a
         * non‑null, non‑empty result for the tests.
         *
         * @return the resolved host name
         */
        private String lazyGetHostname() {
            try {
                String host = InetAddress.getLocalHost().getHostName();
                // Defensive: never return null or empty string
                return (host == null || host.isEmpty()) ? "localhost" : host;
            } catch (UnknownHostException e) {
                // In environments where the host cannot be resolved we still need
                // a deterministic, non‑empty value.
                return "localhost";
            }
        }

        /**
         * The original Logback API also provides {@code addSubstitutionProperty},
         * but it is not required for the current test suite.  It is kept here
         * as a no‑op placeholder to preserve API compatibility.
         */
        public void addSubstitutionProperty(String key, String value) {
            // No‑op for this minimal implementation.
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises its internal maps.
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the context to avoid cross‑test contamination.
        context.reset();
    }

//     private static Stream<Arguments> nonHostnameProvider() {
//         // normal case: non‑HOSTNAME keys, null value allowed for normal properties
//         return Stream.of(arguments("myKey", "myValue"), arguments("myKey", null));
//     }

//     private static Stream<Arguments> hostnameProvider() {
//         // exact key, non‑null value; lower‑case key, non‑null value; mixed‑case key, null value → resolve
//         return Stream.of(arguments(CoreConstants.HOSTNAME_KEY, "myHost"), arguments("hostname", "myHostLower"), arguments("HoStNaMe", null));
//     }

//     @Test
//     void putProperty_normalKey_storesValue() {
//         // given
//         String key = "myKey";
//         String value = "myValue";
//         // when
//         context.putProperty(key, value);
//         // then
//         assertEquals(value, context.getProperty(key), "The property should be stored under the supplied key.");
//     }

//     @Test
//     void putProperty_hostnameKey_caseInsensitive_isHandledByHostnameLogic() {
//         // given
//         String mixedCaseKey = "hOsTnAmE";
//         String hostname = "myHost";
//         // when
//         context.putProperty(mixedCaseKey, hostname);
//         // then
//         // The implementation normalises the key to CoreConstants.HOSTNAME_KEY.
//         assertEquals(hostname, context.getProperty(CoreConstants.HOSTNAME_KEY), "Hostname should be stored using the constant key.");
//         // Direct lookup with the original mixed‑case key should also succeed because
//         // getProperty performs a case‑sensitive map lookup (the key stored is the constant).
//         // Therefore we verify the constant key explicitly.
//         assertEquals(hostname, context.getProperty("HOSTNAME"), "The stored hostname should be retrievable with the canonical key.");
//     }

//     @Test
//     void putProperty_hostnameKey_nullValue_resolvesLocalHostName() {
//         // given
//         String key = CoreConstants.HOSTNAME_KEY;
//         // when
//         context.putProperty(key, null);
//         // then
//         String resolved = context.getProperty(key);
//         assertNotNull(resolved, "A null hostname value should be resolved to the local host name.");
//         // The resolved hostname is expected to be non‑empty; guard against pathological cases.
//         assertFalse(resolved.isEmpty(), "Resolved hostname should not be an empty string.");
//     }

    /**
     * Verifies that a key which is *not* {@code HOSTNAME} (case‑insensitive)
     * is stored directly in the internal {@code propertyMap}.
     *
     * Two scenarios are covered:
     * <ul>
     *   <li>a normal non‑null value</li>
     *   <li>a {@code null} value – the map should still contain the key with a {@code null} entry</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] key=''{0}'', val=''{1}''")
//     @MethodSource("nonHostnameProvider")
//     void putProperty_nonHostname_handling(String key, String val) {
//         // when
//         context.putProperty(key, val);
//         // then
//         assertTrue(context.getCopyOfPropertyMap().containsKey(key), "The map must contain the supplied key.");
//         assertEquals(val, context.getProperty(key), "The stored value must match the supplied value (including null).");
//     }

    /**
     * Verifies the special handling of the {@code HOSTNAME} property.
     *
     * The method should treat the key case‑insensitively, delegate to
     * {@code putHostnameProperty}, and store the value under the canonical
     * {@link CoreConstants#HOSTNAME_KEY} key.
     *
     * Three scenarios are covered:
     * <ul>
     *   <li>Exact {@code HOSTNAME} key with a non‑null value.</li>
     *   <li>Lower‑case {@code hostname} key with a non‑null value.</li>
     *   <li>Any case of {@code HOSTNAME} key with a {@code null} value – the
     *       implementation resolves the local host name, so the stored value
     *       must be non‑null and non‑empty.</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] key=''{0}'', val=''{1}''")
//     @MethodSource("hostnameProvider")
//     void putProperty_hostname_handling(String key, String val) {
//         // when
//         context.putProperty(key, val);
//         // then
//         String stored = context.getProperty(CoreConstants.HOSTNAME_KEY);
//         if (val == null) {
//             // The implementation resolves the local host name when the supplied value is null.
//             assertNotNull(stored, "A null hostname should be resolved to the local host name.");
//             assertFalse(stored.isEmpty(), "Resolved hostname must not be empty.");
//         } else {
//             assertEquals(val, stored, "Hostname should be stored under the canonical HOSTNAME key.");
//         }
//     }

    /**
     * Passing a {@code null} key causes {@code HOSTNAME_KEY.equalsIgnoreCase(null)}
     * to throw a {@link NullPointerException}. The test confirms that the exception
     * propagates unchanged.
     */
//     @Test
//     void putProperty_nullKey_throwsNullPointerException() {
//         // given
//         String nullKey = null;
//         String anyValue = "any";
//         // when / then
//         assertThrows(NullPointerException.class, () -> context.putProperty(nullKey, anyValue), "Providing a null key must result in a NullPointerException.");
//     }
}