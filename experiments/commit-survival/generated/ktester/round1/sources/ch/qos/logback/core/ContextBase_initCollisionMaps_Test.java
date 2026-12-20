package ch.qos.logback.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.rolling.helper.FileNamePattern;

// kept from the template; not used but harmless
@ExtendWith(MockitoExtension.class)
class ContextBase_initCollisionMaps_Test {

    private TestableContextBase context;

    /**
     * Simple subclass that makes {@code initCollisionMaps()} publicly callable.
     */
    private static class TestableContextBase extends ContextBase {

        /**
         * Expose the protected method for the test.
         */
        public void callInitCollisionMaps() {
            super.initCollisionMaps();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // A fresh instance for every test guarantees isolation.
        context = new TestableContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC; not strictly necessary.
        context = null;
    }

    /**
     * The constructor of {@link ContextBase} calls {@code initCollisionMaps()},
     * therefore the two collision‑map entries must already be present.
     */
    @Test
    void shouldInitializeCollisionMapsDuringConstruction() {
        // FA_FILENAME_COLLISION_MAP should contain a HashMap<String,String>
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        assertNotNull(faMap, "FA_FILENAME_COLLISION_MAP must be present after construction");
        assertTrue(faMap instanceof HashMap, "FA_FILENAME_COLLISION_MAP must be a HashMap");
        // The generic type cannot be inspected at runtime, but we can check that the map is empty.
        @SuppressWarnings("unchecked")
        Map<String, String> typedFaMap = (Map<String, String>) faMap;
        assertTrue(typedFaMap.isEmpty(), "FA_FILENAME_COLLISION_MAP should be initially empty");
        // RFA_FILENAME_PATTERN_COLLISION_MAP should contain a HashMap<String,FileNamePattern>
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotNull(rfaMap, "RFA_FILENAME_PATTERN_COLLISION_MAP must be present after construction");
        assertTrue(rfaMap instanceof HashMap, "RFA_FILENAME_PATTERN_COLLISION_MAP must be a HashMap");
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> typedRfaMap = (Map<String, FileNamePattern>) rfaMap;
        assertTrue(typedRfaMap.isEmpty(), "RFA_FILENAME_PATTERN_COLLISION_MAP should be initially empty");
    }

    /**
     * When {@code initCollisionMaps()} is invoked explicitly, it should (re)populate
     * the two entries, overwriting any previous values.
     */
    @Test
    void shouldReinitializeCollisionMapsWhenCalledExplicitly() {
        // Replace the maps with dummy objects to ensure they are overwritten.
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, "dummy");
        context.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, "dummy");
        // Call the method under test.
        context.callInitCollisionMaps();
        // Verify that the dummy values have been replaced with proper HashMaps.
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        assertNotNull(faMap, "FA_FILENAME_COLLISION_MAP must be present after re‑initialisation");
        assertTrue(faMap instanceof HashMap, "FA_FILENAME_COLLISION_MAP must be a HashMap after re‑initialisation");
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotNull(rfaMap, "RFA_FILENAME_PATTERN_COLLISION_MAP must be present after re‑initialisation");
        assertTrue(rfaMap instanceof HashMap, "RFA_FILENAME_PATTERN_COLLISION_MAP must be a HashMap after re‑initialisation");
    }

    /**
     * Two successive calls must produce *different* HashMap instances for each key.
     */
    @Test
    void shouldCreateNewMapInstancesOnEachCall() {
        // First call – capture references.
        context.callInitCollisionMaps();
        Object firstFa = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object firstRfa = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        // Second call – capture new references.
        context.callInitCollisionMaps();
        Object secondFa = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object secondRfa = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotSame(firstFa, secondFa, "FA_FILENAME_COLLISION_MAP should be a new instance after second init");
        assertNotSame(firstRfa, secondRfa, "RFA_FILENAME_PATTERN_COLLISION_MAP should be a new instance after second init");
    }

    /**
     * Entries unrelated to the collision maps must stay untouched.
     */
    @Test
    void shouldLeaveUnrelatedObjectMapEntriesIntact() {
        // Add an unrelated entry.
        String otherKey = "some.other.key";
        String otherValue = "preserve-me";
        context.putObject(otherKey, otherValue);
        // Re‑initialise the collision maps.
        context.callInitCollisionMaps();
        // Verify the unrelated entry is still present and unchanged.
        Object retrieved = context.getObject(otherKey);
        assertEquals(otherValue, retrieved, "Unrelated objectMap entry must remain unchanged");
    }

    /**
     * Verify that each collision map is mutable and independent.
     */
    @Test
    void shouldAllowIndependentMutationOfCollisionMaps() {
        context.callInitCollisionMaps();
        @SuppressWarnings("unchecked")
        Map<String, String> faMap = (Map<String, String>) context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> rfaMap = (Map<String, FileNamePattern>) context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        // Mutate FA map.
        faMap.put("key1", "value1");
        assertEquals(1, faMap.size(), "FA map should contain the inserted entry");
        assertTrue(rfaMap.isEmpty(), "RFA map must remain empty and independent");
    }

    /**
     * If a non‑HashMap object is stored under a collision‑map key, {@code initCollisionMaps()}
     * must replace it with a fresh empty {@link HashMap}.
     */
    @Test
    void shouldOverwriteNonHashMapValuesWithEmptyHashMaps() {
        // Pre‑populate with wrong types.
        context.putObject(CoreConstants.FA_FILENAME_COLLISION_MAP, "I am a String");
        context.putObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP, Integer.valueOf(42));
        // Re‑initialise.
        context.callInitCollisionMaps();
        Object faMap = context.getObject(CoreConstants.FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertTrue(faMap instanceof HashMap, "FA_FILENAME_COLLISION_MAP should be replaced by a HashMap");
        assertTrue(rfaMap instanceof HashMap, "RFA_FILENAME_PATTERN_COLLISION_MAP should be replaced by a HashMap");
        @SuppressWarnings("unchecked")
        Map<String, String> typedFa = (Map<String, String>) faMap;
        @SuppressWarnings("unchecked")
        Map<String, FileNamePattern> typedRfa = (Map<String, FileNamePattern>) rfaMap;
        assertTrue(typedFa.isEmpty(), "Replaced FA map must be empty");
        assertTrue(typedRfa.isEmpty(), "Replaced RFA map must be empty");
    }

    /**
     * Verify the impact on {@code objectMap} size.
     * <p>
     * When the map is empty, a call adds exactly two entries.
     * Subsequent calls keep the size unchanged except for unrelated entries.
     */
    @Test
    void shouldImpactObjectMapSizeCorrectly() {
        // Clear the internal map to start from size 0.
        context.objectMap.clear();
        assertEquals(0, context.objectMap.size(), "objectMap should be empty after manual clear");
        // First init – should add two entries.
        context.callInitCollisionMaps();
        assertEquals(2, context.objectMap.size(), "objectMap size must be 2 after first init");
        // Add an unrelated entry.
        context.putObject("extra.key", "extraValue");
        assertEquals(3, context.objectMap.size(), "objectMap size must be 3 after adding an unrelated entry");
        // Second init – size should stay 3 (the two collision entries are overwritten, not added).
        context.callInitCollisionMaps();
        assertEquals(3, context.objectMap.size(), "objectMap size must remain 3 after re‑initialisation");
    }

    /**
     * The method must complete without throwing any exception.
     */
    @Test
    void shouldCompleteWithoutException() {
        assertDoesNotThrow(() -> {
            // Fresh instance already called initCollisionMaps in constructor;
            // invoke explicitly to ensure no exception on subsequent call.
            context.callInitCollisionMaps();
        }, "initCollisionMaps() should not throw any exception");
    }
}
