package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;

class ContextBase_putProperty_Test {

    private ContextBase context;

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that performs internal initialization.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; ContextBase does not hold external resources that need explicit cleanup.
        context = null;
    }

    private static Stream<Arguments> regularPropertyProvider() {
        return Stream.of(Arguments.of("app.name", "LogbackDemo"), Arguments.of("user.id", "12345"));
    }

    private static Stream<Arguments> hostnamePropertyProvider() {
        return Stream.of(// exact match
        Arguments.of(CoreConstants.HOSTNAME_KEY, "myHost"), // different case
        Arguments.of("hostName", "anotherHost"), // mixed case
        Arguments.of("HoStNaMe", "caseTestHost"), // empty value
        Arguments.of("hostname", ""));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        // 10,000 characters
        String largeValue = "x".repeat(10_000);
        return Stream.of(Arguments.of("", "emptyKey"), Arguments.of("   ", "whitespaceKey"), Arguments.of("special!@#$%^&*()_+", "value123"), Arguments.of("largeValue", largeValue));
    }

    @Test
    void putProperty_regularKey_storesValue() {
        // given
        String key = "myKey";
        String value = "myValue";
        // when
        context.putProperty(key, value);
        // then
        assertEquals(value, context.getProperty(key), "The property should be stored and retrievable using the same key.");
    }

    @Test
    void putProperty_hostnameKey_caseInsensitive_storesValue() {
        // given
        // CoreConstants.HOSTNAME_KEY is the canonical key; we use a different case to verify case‑insensitivity.
        // lower‑case variant
        String hostnameKeyVariant = "hostname";
        String hostnameValue = "my-host";
        // when
        context.putProperty(hostnameKeyVariant, hostnameValue);
        // then
        // The expected observable effect is that the value can be retrieved with the canonical key.
        assertEquals(hostnameValue, context.getProperty(CoreConstants.HOSTNAME_KEY), "Hostname property should be stored under the canonical HOSTNAME_KEY.");
    }

    @Test
    void putProperty_nullKey_throwsNullPointerException() {
        // given
        String value = "someValue";
        // when / then
        assertThrows(NullPointerException.class, () -> context.putProperty(null, value), "Passing a null key should result in NullPointerException.");
    }

    @Test
    void putProperty_nullValue_allowsNullStorage() {
        // given
        String key = "nullableKey";
        // when
        context.putProperty(key, null);
        // then
        // The map should contain the key with a null value (HashMap permits null values).
        assertTrue(context.getCopyOfPropertyMap().containsKey(key), "The property map should contain the key even if the associated value is null.");
        assertNull(context.getProperty(key), "Retrieving the property should return null for a key that was stored with a null value.");
    }

    @Test
    void putProperty_hostnameKey_nullValue_throwsIllegalArgumentException() {
        // According to the specification, putHostnameProperty must reject null hostnames.
        assertThrows(IllegalArgumentException.class, () -> context.putProperty(CoreConstants.HOSTNAME_KEY, null), "A null hostname value should trigger IllegalArgumentException.");
    }

    @Test
    void putProperty_sameKey_overwritesPreviousValue() {
        String key = "log.level";
        context.putProperty(key, "INFO");
        assertEquals("INFO", context.getProperty(key), "Initial value should be stored.");
        context.putProperty(key, "DEBUG");
        assertEquals("DEBUG", context.getProperty(key), "Second insertion should overwrite the first.");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'' value=''{1}''")
    @MethodSource("edgeCaseProvider")
    void putProperty_edgeCaseKeysAndValues(String key, String value) {
        context.putProperty(key, value);
        assertEquals(value, context.getProperty(key), () -> "Edge case key '" + key + "' should store the provided value.");
    }

    @Test
    void putProperty_concurrentUpdates_noCorruption() throws Exception {
        final String key = "concurrent.key";
        final String value1 = "thread1";
        final String value2 = "thread2";
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);
        Runnable task1 = () -> {
            try {
                startLatch.await();
                context.putProperty(key, value1);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        Runnable task2 = () -> {
            try {
                startLatch.await();
                context.putProperty(key, value2);
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };
        executor.submit(task1);
        executor.submit(task2);
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        // The map must contain the key and the value must be one of the two submitted values.
        String stored = context.getProperty(key);
        assertNotNull(stored, "The property should be present after concurrent updates.");
        assertTrue(stored.equals(value1) || stored.equals(value2), "Stored value must be either '" + value1 + "' or '" + value2 + "'.");
    }

    @Test
    void putProperty_directMapVerification() {
        // This test demonstrates that the public copy method reflects the internal state.
        context.putProperty("direct.key", "directValue");
        Map<String, String> copy = context.getCopyOfPropertyMap();
        assertTrue(copy.containsKey("direct.key"));
        assertEquals("directValue", copy.get("direct.key"));
    }

    /**
     * Retrieves the value of {@link CoreConstants#HOSTNAME_KEY} using reflection.
     * This method is only used for documentation purposes; the tests directly
     * reference {@code CoreConstants.HOSTNAME_KEY}.
     */
    @SuppressWarnings("unused")
    private static String getHostnameKeyViaReflection() throws Exception {
        Field field = CoreConstants.class.getDeclaredField("HOSTNAME_KEY");
        field.setAccessible(true);
        return (String) field.get(null);
    }
}
