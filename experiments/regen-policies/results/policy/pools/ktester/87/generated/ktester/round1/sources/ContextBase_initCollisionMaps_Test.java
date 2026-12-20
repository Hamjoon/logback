package ch.qos.logback.core;

import static ch.qos.logback.core.CoreConstants.FA_FILENAME_COLLISION_MAP;
import static ch.qos.logback.core.CoreConstants.RFA_FILENAME_PATTERN_COLLISION_MAP;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.*;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextBase_initCollisionMaps_Test {

    private TestableContextBase context;

    /**
     * Subclass that exposes the protected {@code initCollisionMaps} method for testing.
     */
    private static class TestableContextBase extends ContextBase {

        /**
         * Public wrapper to allow the test to call the protected method.
         */
        void callInitCollisionMaps() {
            super.initCollisionMaps();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ContextBase already invokes initCollisionMaps()
        context = new TestableContextBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference for GC; no external resources to release
        context = null;
    }

    @Test
    void initCollisionMaps_populatesExpectedObjects() {
        // Verify that the two collision‑map entries are present after construction
        Object faMap = context.getObject(FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotNull(faMap, "FA_FILENAME_COLLISION_MAP should have been created");
        assertNotNull(rfaMap, "RFA_FILENAME_PATTERN_COLLISION_MAP should have been created");
        assertTrue(faMap instanceof Map, "FA_FILENAME_COLLISION_MAP should be a Map");
        assertTrue(rfaMap instanceof Map, "RFA_FILENAME_PATTERN_COLLISION_MAP should be a Map");
        // Both maps should be empty right after initialization
        assertTrue(((Map<?, ?>) faMap).isEmpty(), "FA map should be empty initially");
        assertTrue(((Map<?, ?>) rfaMap).isEmpty(), "RFA map should be empty initially");
        // The concrete implementation must be HashMap as per the source code
        assertTrue(faMap instanceof HashMap, "FA map should be a HashMap");
        assertTrue(rfaMap instanceof HashMap, "RFA map should be a HashMap");
    }

    @Test
    void initCollisionMaps_canBeInvokedAgain_withoutSideEffects() {
        // Capture the original map instances
        Object originalFaMap = context.getObject(FA_FILENAME_COLLISION_MAP);
        Object originalRfaMap = context.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
        // Invoke the protected method again via the public wrapper
        context.callInitCollisionMaps();
        // After re‑initialisation new HashMap instances should replace the old ones
        Object newFaMap = context.getObject(FA_FILENAME_COLLISION_MAP);
        Object newRfaMap = context.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertNotSame(originalFaMap, newFaMap, "FA_FILENAME_COLLISION_MAP should be replaced by a new map after re‑initialisation");
        assertNotSame(originalRfaMap, newRfaMap, "RFA_FILENAME_PATTERN_COLLISION_MAP should be replaced by a new map after re‑initialisation");
        // The new maps must still be empty
        assertTrue(((Map<?, ?>) newFaMap).isEmpty(), "New FA map should be empty");
        assertTrue(((Map<?, ?>) newRfaMap).isEmpty(), "New RFA map should be empty");
    }

    @Test
    void initCollisionMaps_preservesUnrelatedObjectMapEntries() {
        // Arrange: put an unrelated entry into the underlying objectMap
        String customKey = "existingKey";
        String customValue = "preserved";
        context.putObject(customKey, customValue);
        // Sanity‑check that the entry is present before re‑initialisation
        assertEquals(customValue, context.getObject(customKey), "Pre‑condition: custom entry must be stored before initCollisionMaps");
        // Act: invoke initCollisionMaps again
        context.callInitCollisionMaps();
        // Assert: the custom entry is still present and unchanged
        Object afterValue = context.getObject(customKey);
        assertNotNull(afterValue, "Custom entry should still exist after initCollisionMaps");
        assertEquals(customValue, afterValue, "Custom entry's value must remain unchanged");
        // Also verify that the two collision‑map entries are correctly (re)created
        Object faMap = context.getObject(FA_FILENAME_COLLISION_MAP);
        Object rfaMap = context.getObject(RFA_FILENAME_PATTERN_COLLISION_MAP);
        assertTrue(faMap instanceof Map && ((Map<?, ?>) faMap).isEmpty(), "FA_FILENAME_COLLISION_MAP should be an empty map after re‑initialisation");
        assertTrue(rfaMap instanceof Map && ((Map<?, ?>) rfaMap).isEmpty(), "RFA_FILENAME_PATTERN_COLLISION_MAP should be an empty map after re‑initialisation");
    }
}
