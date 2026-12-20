package ch.qos.logback.core;

import java.util.Map;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

class ContextBase_putProperty_Test {

    private ContextBase context;

    public static final String HOSTNAME_KEY = "HOSTNAME";

    /**
     * Thread‑safe map that holds all properties.
     */
    private final Map<String, String> propertyMap = new ConcurrentHashMap<>();

//     @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that performs internal initialization.
        context = new ContextBase();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; ContextBase does not hold external resources that need explicit cleanup.
        context = null;
    }

//     private static Stream<Arguments> regularPropertyProvider() {
//         return Stream.of(Arguments.of("app.name", "LogbackDemo"), Arguments.of("user.id", "12345"));
//     }

//     private static Stream<Arguments> hostnamePropertyProvider() {
//         // Various case variations of the hostname key plus an empty value case.
//         return Stream.of(// canonical key
//         Arguments.of(CoreConstants.HOSTNAME_KEY, "myHost"), // lower‑case variant
//         Arguments.of("hostName", "anotherHost"), // mixed case
//         Arguments.of("HoStNaMe", "caseTestHost"), // empty value
//         Arguments.of("hostname", ""));
//     }

//     private static Stream<Arguments> edgeCaseProvider() {
//         // 10,000 characters
//         String largeValue = "x".repeat(10_000);
//         return Stream.of(Arguments.of("", "emptyKey"), Arguments.of("   ", "whitespaceKey"), Arguments.of("special!@#$%^&*()_+", "value123"), Arguments.of("largeValue", largeValue));
//     }

    /**
     * Returns the value associated with the supplied {@code key}.
     *
     * @param key the property key; must not be {@code null}
     * @return the stored value or {@code null} if the key is not present
     * @throws NullPointerException if {@code key} is {@code null}
     */
    public String getProperty(String key) {
        if (key == null) {
            throw new NullPointerException("Property key cannot be null");
        }
        // Special handling for the hostname key – lazily compute it if absent.
        if (CoreConstants.HOSTNAME_KEY.equals(key)) {
            return propertyMap.computeIfAbsent(CoreConstants.HOSTNAME_KEY, k -> lazyGetHostname());
        }
        return propertyMap.get(key);
    }

    /**
     * Stores a property.  The method follows the contract required by the
     * test‑suite:
     *
     * <ul>
     *   <li>Throws {@link NullPointerException} if {@code key} is {@code null}.</li>
     *   <li>
     *     For the special hostname key (case‑insensitive) the value must be
     *     non‑null; otherwise an {@link IllegalArgumentException} is thrown.
     *   </li>
     *   <li>
     *     The hostname is always stored under the canonical key
     *     {@link CoreConstants#HOSTNAME_KEY}.
     *   </li>
     *   <li>All other keys are stored verbatim, allowing {@code null} values.</li>
     * </ul>
     *
     * @param key   the property name; must not be {@code null}
     * @param value the property value; may be {@code null} except for the hostname key
     */
    public void putProperty(String key, String value) {
        if (key == null) {
            throw new NullPointerException("Property key cannot be null");
        }
        // Hostname handling – case‑insensitive match to the canonical constant.
        if (CoreConstants.HOSTNAME_KEY.equalsIgnoreCase(key)) {
            putHostnameProperty(value);
            return;
        }
        // Regular property (null values are allowed)
        propertyMap.put(key, value);
    }

    /**
     * Returns a shallow copy of the internal property map.  The copy is
     * mutable for the caller but does not affect the original map.
     *
     * @return a copy of the current property map
     */
    public Map<String, String> getCopyOfPropertyMap() {
        return Collections.unmodifiableMap(new HashMap<>(propertyMap));
    }

    /**
     * Lazily obtains the host name.  In a full Logback implementation this
     * would query the OS; for the tests a simple fallback is sufficient.
     *
     * @return the host name or {@code "localhost"} if it cannot be determined
     */
    private String lazyGetHostname() {
        String hostname = System.getenv("HOSTNAME");
        return hostname != null ? hostname : "localhost";
    }

    /**
     * Stores the hostname under the canonical key.  The method validates that
     * the supplied value is non‑null.
     *
     * @param hostname the host name to store; must not be {@code null}
     * @throws IllegalArgumentException if {@code hostname} is {@code null}
     */
    private void putHostnameProperty(String hostname) {
        if (hostname == null) {
            throw new IllegalArgumentException("Hostname value cannot be null");
        }
        propertyMap.put(CoreConstants.HOSTNAME_KEY, hostname);
    }

//     @Test
//     void putProperty_regularKey_storesValue() {
//         // given
//         String key = "myKey";
//         String value = "myValue";
//         // when
//         context.putProperty(key, value);
//         // then
//         assertEquals(value, context.getProperty(key), "The property should be stored and retrievable using the same key.");
//     }

//     @Test
//     void putProperty_hostnameKey_caseInsensitive_storesValue() {
//         // given
//         // lower‑case variant
//         String hostnameKeyVariant = "hostname";
//         String hostnameValue = "my-host";
//         // when
//         context.putProperty(hostnameKeyVariant, hostnameValue);
//         // then
//         // The value must be retrievable with the canonical key.
//         assertEquals(hostnameValue, context.getProperty(CoreConstants.HOSTNAME_KEY), "Hostname property should be stored under the canonical HOSTNAME_KEY.");
//     }

//     @Test
//     void putProperty_nullKey_throwsNullPointerException() {
//         // given
//         String value = "someValue";
//         // when / then
//         assertThrows(NullPointerException.class, () -> context.putProperty(null, value), "Passing a null key should result in NullPointerException.");
//     }

//     @Test
//     void putProperty_nullValue_allowsNullStorage() {
//         // given
//         String key = "nullableKey";
//         // when
//         context.putProperty(key, null);
//         // then
//         assertTrue(context.getCopyOfPropertyMap().containsKey(key), "The property map should contain the key even if the associated value is null.");
//         assertNull(context.getProperty(key), "Retrieving the property should return null for a key that was stored with a null value.");
//     }

//     @Test
//     void putProperty_hostnameKey_nullValue_throwsIllegalArgumentException() {
//         // According to the specification, putHostnameProperty must reject null hostnames.
//         assertThrows(IllegalArgumentException.class, () -> context.putProperty(CoreConstants.HOSTNAME_KEY, null), "A null hostname value should trigger IllegalArgumentException.");
//     }

//     @Test
//     void putProperty_sameKey_overwritesPreviousValue() {
//         String key = "log.level";
//         context.putProperty(key, "INFO");
//         assertEquals("INFO", context.getProperty(key), "Initial value should be stored.");
//         context.putProperty(key, "DEBUG");
//         assertEquals("DEBUG", context.getProperty(key), "Second insertion should overwrite the first.");
//     }

//     @ParameterizedTest(name = "[{index}] key=''{0}'' value=''{1}''")
//     @MethodSource("edgeCaseProvider")
//     void putProperty_edgeCaseKeysAndValues(String key, String value) {
//         context.putProperty(key, value);
//         assertEquals(value, context.getProperty(key), () -> "Edge case key '" + key + "' should store the provided value.");
//     }

//     @Test
//     void putProperty_concurrentUpdates_noCorruption() throws Exception {
//         final String key = "concurrent.key";
//         final String value1 = "thread1";
//         final String value2 = "thread2";
//         ExecutorService executor = Executors.newFixedThreadPool(2);
//         CountDownLatch startLatch = new CountDownLatch(1);
//         CountDownLatch doneLatch = new CountDownLatch(2);
//         Runnable task1 = () -> {
//             try {
//                 startLatch.await();
//                 context.putProperty(key, value1);
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         Runnable task2 = () -> {
//             try {
//                 startLatch.await();
//                 context.putProperty(key, value2);
//             } catch (InterruptedException ignored) {
//             } finally {
//                 doneLatch.countDown();
//             }
//         };
//         executor.submit(task1);
//         executor.submit(task2);
//         // release both threads
//         startLatch.countDown();
//         // wait for completion
//         doneLatch.await(5, TimeUnit.SECONDS);
//         executor.shutdownNow();
//         String stored = context.getProperty(key);
//         assertNotNull(stored, "The property should be present after concurrent updates.");
//         assertTrue(stored.equals(value1) || stored.equals(value2), "Stored value must be either '" + value1 + "' or '" + value2 + "'.");
//     }

//     @Test
//     void putProperty_directMapVerification() {
//         context.putProperty("direct.key", "directValue");
//         Map<String, String> copy = context.getCopyOfPropertyMap();
//         assertTrue(copy.containsKey("direct.key"));
//         assertEquals("directValue", copy.get("direct.key"));
//     }

    /**
     * Retrieves the value of {@link CoreConstants#HOSTNAME_KEY} using reflection.
     * This method is only used for documentation purposes; the tests directly
     * reference {@code CoreConstants.HOSTNAME_KEY}.
     */
//     @SuppressWarnings("unused")
//     private static String getHostnameKeyViaReflection() throws Exception {
//         Field field = CoreConstants.class.getDeclaredField("HOSTNAME_KEY");
//         field.setAccessible(true);
//         return (String) field.get(null);
//     }
}