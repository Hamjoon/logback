package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.stream.Stream;

class ContextBase_removeObject_Test {

    private ContextBase context;

    /**
     * Helper holder for parameterized test data.
     */
    private static class RemoveObjectCase {

        final String key;

        final java.util.function.Consumer<ContextBase> preCondition;

        // null means "do not assert size"
        final Integer expectedSizeAfterRemoval;

        // null means no exception
        final Class<? extends Throwable> expectedException;

        final String description;

        RemoveObjectCase(String key, java.util.function.Consumer<ContextBase> preCondition, Integer expectedSizeAfterRemoval, Class<? extends Throwable> expectedException, String description) {
            this.key = key;
            this.preCondition = preCondition;
            this.expectedSizeAfterRemoval = expectedSizeAfterRemoval;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // ContextBase has a no‑arg constructor that initialises internal maps.
        context = new ContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no state leaks between tests.
        context = null;
    }

    /**
     * Provides test arguments for the {@code removeObject(String)} behavior
     * group described in the JSON specification.
     *
     * Each {@link RemoveObjectCase} contains:
     * <ul>
     *   <li>key to pass to {@code removeObject}</li>
     *   <li>pre‑condition setup (objects to put beforehand)</li>
     *   <li>expected map size after removal (or {@code null} if size is not asserted)</li>
     *   <li>expected exception class (or {@code null} if no exception)</li>
     *   <li>description for readability</li>
     * </ul>
     */
    private static Stream<RemoveObjectCase> removeObjectCases() {
        return Stream.of(// 1. Remove a key that exists
        new RemoveObjectCase("testKey", ctx -> ctx.putObject("testKey", new Object()), // After removal the internal map still contains the two
        // default entries that ContextBase creates, therefore the
        // expected size is 2.
        2, null, "Remove a key that exists in the context"), // 2. Remove a key that does not exist
        new RemoveObjectCase("missingKey", ctx -> {
            /* no pre‑condition */
        }, // No object was added, so the map size stays at the default
        // of 2 entries.
        2, null, "Attempt to remove a key that is not present"), // 3. Remove with null key – expect NPE
        new RemoveObjectCase(null, ctx -> {
            /* no pre‑condition */
        }, null, NullPointerException.class, "Calling removeObject with a null argument should throw NPE"), // 4. Verify map size is decremented when multiple objects are present
        new RemoveObjectCase("concurrentKey", ctx -> {
            ctx.putObject("concurrentKey", new Object());
            ctx.putObject("otherKey", new Object());
        }, // Two objects were added; after removing one, one remains
        // plus the two default entries → total 3.
        3, null, "Validate that the internal map size is updated"));
    }

    @Test
    void removeExistingObject() {
        String key = "myKey";
        String value = "myValue";
        // put an object and verify it is stored
        context.putObject(key, value);
        assertEquals(value, context.getObject(key), "Object should be present before removal");
        // remove the object
        context.removeObject(key);
        assertNull(context.getObject(key), "Object should be removed");
    }

    @Test
    void removeNonExistingObjectIsNoOp() {
        // Attempt to remove a key that was never added – should not throw
        assertDoesNotThrow(() -> context.removeObject("unknownKey"));
        // The map should still be empty for that key
        assertNull(context.getObject("unknownKey"));
    }

    @Test
    void removeNullKeyThrowsNPE() {
        assertThrows(NullPointerException.class, () -> context.removeObject(null), "removeObject(null) must throw NullPointerException");
    }

    @Test
    void removeObjectDoesNotAffectProperties() {
        String key = "sharedKey";
        String propValue = "propVal";
        String objValue = "objVal";
        // Store both a property and an object under the same key
        context.putProperty(key, propValue);
        context.putObject(key, objValue);
        // Verify both are present
        assertEquals(propValue, context.getProperty(key), "Property should be present before removal");
        assertEquals(objValue, context.getObject(key), "Object should be present before removal");
        // Remove only the object
        context.removeObject(key);
        // Property must still be present, object must be gone
        assertEquals(propValue, context.getProperty(key), "Property must remain after object removal");
        assertNull(context.getObject(key), "Object must be removed");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("removeObjectCases")
    void removeObjectParameterized(RemoveObjectCase testCase) {
        // Arrange: apply the pre‑condition if any
        testCase.preCondition.accept(context);
        // Act & Assert
        if (testCase.expectedException != null) {
            // Expect an exception – the map size assertion is irrelevant
            assertThrows(testCase.expectedException, () -> context.removeObject(testCase.key), testCase.description);
        } else {
            // No exception expected
            assertDoesNotThrow(() -> context.removeObject(testCase.key), testCase.description);
            // Verify that the object is no longer present
            assertNull(context.getObject(testCase.key), "Object should be removed for key: " + testCase.key);
            // If an expected size is defined, assert it against the internal map
            if (testCase.expectedSizeAfterRemoval != null) {
                // objectMap is package‑private, accessible directly
                Map<String, Object> map = context.objectMap;
                assertEquals(testCase.expectedSizeAfterRemoval.intValue(), map.size(), "Map size after removal should match expectation");
            }
        }
    }
}
