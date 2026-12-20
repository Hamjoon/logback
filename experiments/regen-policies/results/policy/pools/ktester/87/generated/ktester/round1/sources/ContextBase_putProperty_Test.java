package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ContextBase_putProperty_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises its internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the context to avoid cross‑test contamination.
        context.reset();
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> nonHostnameProvider() {
        return Stream.of(// normal case
        arguments("myKey", "myValue"), // null value allowed for normal properties
        arguments("myKey", null));
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> hostnameProvider() {
        return Stream.of(// exact key, non‑null value
        arguments(CoreConstants.HOSTNAME_KEY, "myHost"), // lower‑case key, non‑null value
        arguments("hostname", "myHostLower"), // mixed‑case key, null value → resolve
        arguments("HoStNaMe", null));
    }

    @Test
    void putProperty_normalKey_storesValue() {
        // given
        String key = "myKey";
        String value = "myValue";
        // when
        context.putProperty(key, value);
        // then
        assertEquals(value, context.getProperty(key), "The property should be stored under the supplied key.");
    }

    @Test
    void putProperty_hostnameKey_caseInsensitive_isHandledByHostnameLogic() {
        // given
        String mixedCaseKey = "hOsTnAmE";
        String hostname = "myHost";
        // when
        context.putProperty(mixedCaseKey, hostname);
        // then
        // The implementation normalises the key to CoreConstants.HOSTNAME_KEY.
        assertEquals(hostname, context.getProperty(CoreConstants.HOSTNAME_KEY), "Hostname should be stored using the constant key.");
        // Direct lookup with the original mixed‑case key should also succeed because
        // getProperty performs a case‑sensitive map lookup (the key stored is the constant).
        // Therefore we verify the constant key explicitly.
        assertEquals(hostname, context.getProperty("HOSTNAME"), "The stored hostname should be retrievable with the canonical key.");
    }

    @Test
    void putProperty_hostnameKey_nullValue_resolvesLocalHostName() {
        // given
        String key = CoreConstants.HOSTNAME_KEY;
        // when
        context.putProperty(key, null);
        // then
        String resolved = context.getProperty(key);
        assertNotNull(resolved, "A null hostname value should be resolved to the local host name.");
        // The resolved hostname is expected to be non‑empty; guard against pathological cases.
        assertFalse(resolved.isEmpty(), "Resolved hostname should not be an empty string.");
    }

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
    @ParameterizedTest(name = "[{index}] key=''{0}'', val=''{1}''")
    @MethodSource("nonHostnameProvider")
    void putProperty_nonHostname_handling(String key, String val) {
        // when
        context.putProperty(key, val);
        // then
        assertTrue(context.getCopyOfPropertyMap().containsKey(key), "The map must contain the supplied key.");
        assertEquals(val, context.getProperty(key), "The stored value must match the supplied value (including null).");
    }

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
    @ParameterizedTest(name = "[{index}] key=''{0}'', val=''{1}''")
    @MethodSource("hostnameProvider")
    void putProperty_hostname_handling(String key, String val) {
        // when
        context.putProperty(key, val);
        // then
        String stored = context.getProperty(CoreConstants.HOSTNAME_KEY);
        if (val == null) {
            // The implementation resolves the local host name when the supplied value is null.
            assertNotNull(stored, "A null hostname should be resolved to the local host name.");
            assertFalse(stored.isEmpty(), "Resolved hostname must not be empty.");
        } else {
            assertEquals(val, stored, "Hostname should be stored under the canonical HOSTNAME key.");
        }
    }

    /**
     * Passing a {@code null} key causes {@code HOSTNAME_KEY.equalsIgnoreCase(null)}
     * to throw a {@link NullPointerException}. The test confirms that the exception
     * propagates unchanged.
     */
    @Test
    void putProperty_nullKey_throwsNullPointerException() {
        // given
        String nullKey = null;
        String anyValue = "any";
        // when / then
        assertThrows(NullPointerException.class, () -> context.putProperty(nullKey, anyValue), "Providing a null key must result in a NullPointerException.");
    }
}
