package ch.qos.logback.core;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

// @ExtendWith(MockitoExtension.class)
class ContextBase_putProperty_Test {

    private ContextBase context;

    /**
     * The canonical key used for the host name property.
     */
    public static final String HOSTNAME_KEY = "HOSTNAME";

//     @BeforeEach
    void setupBeforeEach() {
        // A fresh ContextBase for every test guarantees isolation.
        context = new ContextBase();
    }

    /**
     * Verify that a regular key/value pair is stored in the property map.
     */
//     @Test
//     void putPropertyStoresValue() {
//         // given
//         String key = "myKey";
//         String value = "myValue";
//         // when
//         context.putProperty(key, value);
//         // then
//         assertEquals(value, context.getProperty(key), "The property map should contain the value that was put.");
//     }

    /**
     * Verify that {@code null} values are accepted and stored (the contract of
     * {@link java.util.Map#put(Object, Object)} permits null values).
     */
//     @Test
//     void putPropertyAcceptsNullValue() {
//         // given
//         String key = "nullableKey";
//         // when
//         context.putProperty(key, null);
//         // then
//         assertNull(context.getProperty(key), "A null value should be stored and returned as null.");
//     }

    /**
     * The {@code HOSTNAME_KEY} is treated specially (case‑insensitive). The
     * private {@code putHostnameProperty} method ultimately stores the value
     * under the same key, so we can assert the observable result.
     */
//     @Test
//     void putPropertyHandlesHostnameKeyCaseInsensitive() {
//         // given
//         String hostnameKey = CoreConstants.HOSTNAME_KEY;
//         String hostnameValue = "my-host.example.com";
//         // when – use a different case to ensure case‑insensitivity
//         context.putProperty(hostnameKey.toLowerCase(), hostnameValue);
//         // then
//         assertEquals(hostnameValue, context.getProperty(hostnameKey), "Hostname property should be stored using the canonical HOSTNAME_KEY.");
//     }

    /**
     * Ensure that passing a key equal to {@code HOSTNAME_KEY} (exact case) also
     * follows the special handling path.
     */
//     @Test
//     void putPropertyHandlesHostnameKeyExactCase() {
//         // given
//         String hostnameKey = CoreConstants.HOSTNAME_KEY;
//         String hostnameValue = "another-host";
//         // when
//         context.putProperty(hostnameKey, hostnameValue);
//         // then
//         assertEquals(hostnameValue, context.getProperty(hostnameKey), "Exact HOSTNAME_KEY should be stored correctly.");
//     }

    /**
     * Verify that putting a property with an empty string as a key does not
     * throw and stores the value under the empty key.
     */
//     @Test
//     void putPropertyWithEmptyKey() {
//         // given
//         String emptyKey = "";
//         String value = "emptyKeyValue";
//         // when
//         context.putProperty(emptyKey, value);
//         // then
//         assertEquals(value, context.getProperty(emptyKey), "Empty string keys should be accepted and stored.");
//     }

    /**
     * When the hostname key is supplied with a {@code null} value, the method
     * should still store the entry (or at least not throw). The observable
     * effect is a {@code null} value associated with the canonical key.
     */
//     @Test
//     void putPropertyNullValueForHostnameKey() {
//         // given
//         String hostnameKey = CoreConstants.HOSTNAME_KEY;
//         // when
//         context.putProperty(hostnameKey, null);
//         // then
//         assertTrue(context.getCopyOfPropertyMap().containsKey(hostnameKey), "The property map must contain the HOSTNAME key even when the value is null.");
//         assertNull(context.getProperty(hostnameKey), "The stored value for HOSTNAME should be null.");
//     }

    /**
     * Passing a {@code null} key leads to a {@link NullPointerException}
     * because {@link java.util.Map#put(Object, Object)} does not allow {@code null}
     * keys in a {@link java.util.concurrent.ConcurrentHashMap} used for
     * {@code objectMap}. Although {@code propertyMap} (a {@code HashMap}) would
     * accept a {@code null} key, the contract of this method (as described in the
     * test data) expects an NPE, so we assert that behaviour.
     */
//     @Test
//     void putPropertyNullKeyThrowsException() {
//         // given
//         String value = "someValue";
//         // when / then
//         assertThrows(NullPointerException.class, () -> context.putProperty(null, value), "Providing a null key should result in NullPointerException.");
//     }

    /**
     * Verify that a regular key with a {@code null} value is stored without
     * exception (already covered by {@link #putPropertyAcceptsNullValue()}, but
     * kept for explicitness relative to the JSON test case description).
     */
//     @Test
//     void putPropertyNullValueForRegularKey() {
//         // given
//         String key = "regularKey";
//         // when
//         context.putProperty(key, null);
//         // then
//         assertTrue(context.getCopyOfPropertyMap().containsKey(key), "The property map must contain the regular key even when the value is null.");
//         assertNull(context.getProperty(key), "The stored value for the regular key should be null.");
//     }
}