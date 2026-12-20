package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.HashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultNestedComponentRegistry_duplicate_Test {

    /**
     * Registry that will receive the duplicated entries.
     */
    private DefaultNestedComponentRegistry targetRegistry;

    /**
     * Registry that holds the source entries to be duplicated.
     */
    private DefaultNestedComponentRegistry sourceRegistry;

    /**
     * Simple placeholder class used as a host class in the tests.
     */
    private static class House {
        /* empty */
    }

    /**
     * Simple placeholder class used as a default component in the tests.
     */
    private static class Window {
        /* empty */
    }

    /**
     * Simple placeholder class used as an alternative default component.
     */
    private static class Door {
        /* empty */
    }

    @BeforeEach
    void setupBeforeEach() {
        targetRegistry = new DefaultNestedComponentRegistry();
        sourceRegistry = new DefaultNestedComponentRegistry();
    }

    /**
     * Verify that {@code duplicate} copies all entries from the source registry
     * into an initially empty target registry.
     */
    @Test
    void duplicateIntoEmptyTarget() {
        // given
        String propertyName = "window";
        sourceRegistry.add(House.class, propertyName, Window.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then
        Class<?> result = targetRegistry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result, "The duplicated registry should contain the entry from the source registry.");
    }

    /**
     * Verify that {@code duplicate} merges entries when the target already
     * contains some mappings. Existing mappings with the same key are overwritten,
     * while distinct mappings are preserved.
     */
    @Test
    void duplicateMergesWithExistingEntries() {
        // given
        String propWindow = "window";
        String propDoor = "door";
        // source registry contains a mapping for "window"
        sourceRegistry.add(House.class, propWindow, Window.class);
        // target registry already contains a mapping for "door"
        targetRegistry.add(House.class, propDoor, Door.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then
        // mapping from source should be present
        Class<?> windowResult = targetRegistry.findDefaultComponentType(House.class, propWindow);
        assertEquals(Window.class, windowResult, "After duplication the target should contain the source's 'window' mapping.");
        // original target mapping should still be present
        Class<?> doorResult = targetRegistry.findDefaultComponentType(House.class, propDoor);
        assertEquals(Door.class, doorResult, "Existing target mappings that are not overridden must remain after duplication.");
        // source registry must stay unchanged
        assertNull(sourceRegistry.findDefaultComponentType(House.class, propDoor), "Source registry must not be affected by the duplicate operation.");
    }

    /**
     * Verify that duplicate does not affect the source registry.
     */
    @Test
    void sourceUnchangedAfterDuplicate() {
        // given
        sourceRegistry.add(House.class, "window", Window.class);
        // make a copy of source's state via a fresh registry
        DefaultNestedComponentRegistry copyBefore = new DefaultNestedComponentRegistry();
        copyBefore.duplicate(sourceRegistry);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then
        // source should still match the copy taken before duplication
        assertEquals(copyBefore.findDefaultComponentType(House.class, "window"), sourceRegistry.findDefaultComponentType(House.class, "window"), "Source registry must remain unchanged after being duplicated into another registry.");
    }

    /* -------------------------------------------------------------
     *  1. Standard duplication (source has entries, target empty)
     * ------------------------------------------------------------- */
    @Test
    void duplicateStandardFromPopulatedSource() {
        // given: source contains two defaultComponentMap entries and two tagToClassMap entries
        sourceRegistry.add(House.class, "window", Window.class);
        sourceRegistry.add(House.class, "door", Door.class);
        // direct manipulation of tag map (package‑private visibility)
        sourceRegistry.tagToClassMap.put("houseTag", House.class);
        sourceRegistry.tagToClassMap.put("windowTag", Window.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then: defaultComponentMap entries are present
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        assertEquals(Door.class, targetRegistry.findDefaultComponentType(House.class, "door"));
        // then: tagToClassMap entries are present
        assertEquals(House.class, targetRegistry.tagToClassMap.get("houseTag"));
        assertEquals(Window.class, targetRegistry.tagToClassMap.get("windowTag"));
    }

    /* -------------------------------------------------------------
     *  2. Overlapping keys are overwritten by source
     * ------------------------------------------------------------- */
    @Test
    void duplicateOverwritesOverlappingKeys() {
        // given: target already has a mapping for (House, "window") -> Door
        targetRegistry.add(House.class, "window", Door.class);
        targetRegistry.tagToClassMap.put("commonTag", Door.class);
        // source has the same key but a different value
        sourceRegistry.add(House.class, "window", Window.class);
        sourceRegistry.tagToClassMap.put("commonTag", Window.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then: overlapping defaultComponentMap entry is replaced
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        // then: overlapping tag map entry is replaced
        assertEquals(Window.class, targetRegistry.tagToClassMap.get("commonTag"));
    }

    /* -------------------------------------------------------------
     *  3. Duplicating from an empty source leaves target unchanged
     * ------------------------------------------------------------- */
    @Test
    void duplicateFromEmptySourceLeavesTargetUnchanged() {
        // given: target already contains some entries
        targetRegistry.add(House.class, "window", Window.class);
        targetRegistry.tagToClassMap.put("houseTag", House.class);
        // when: source is empty
        targetRegistry.duplicate(sourceRegistry);
        // then: target's original entries are still present
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        assertEquals(House.class, targetRegistry.tagToClassMap.get("houseTag"));
    }

    /* -------------------------------------------------------------
     *  4. Passing null throws NPE
     * ------------------------------------------------------------- */
    @Test
    void duplicateWithNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(null), "duplicate(null) should throw NullPointerException");
    }

    /* -------------------------------------------------------------
     *  5. Null key in tagToClassMap is copied correctly
     * ------------------------------------------------------------- */
    @Test
    void duplicateCopiesNullKeyInTagMap() {
        // given: source map contains a null key
        sourceRegistry.tagToClassMap.put(null, House.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then
        assertTrue(targetRegistry.tagToClassMap.containsKey(null), "Target should contain the null key after duplication");
        assertEquals(House.class, targetRegistry.tagToClassMap.get(null));
    }

    /* -------------------------------------------------------------
     *  6. Null value in tagToClassMap is copied correctly
     * ------------------------------------------------------------- */
    @Test
    void duplicateCopiesNullValueInTagMap() {
        // given: source map contains a non‑null key with a null value
        sourceRegistry.tagToClassMap.put("nullValueTag", null);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then
        assertTrue(targetRegistry.tagToClassMap.containsKey("nullValueTag"));
        assertNull(targetRegistry.tagToClassMap.get("nullValueTag"), "The null value should be preserved after duplication");
    }

    /* -------------------------------------------------------------
     *  7. Self‑duplication does not alter the maps
     * ------------------------------------------------------------- */
    @Test
    void duplicateSelfDoesNotChangeMaps() {
        // given: populate the registry with a couple of entries
        targetRegistry.add(House.class, "window", Window.class);
        targetRegistry.tagToClassMap.put("selfTag", House.class);
        // capture snapshots
        Map<HostClassAndPropertyDouble, Class<?>> defaultBefore = new HashMap<>(targetRegistry.defaultComponentMap);
        Map<String, Class<?>> tagBefore = new HashMap<>(targetRegistry.tagToClassMap);
        // when: duplicate with itself
        targetRegistry.duplicate(targetRegistry);
        // then: maps are unchanged
        assertEquals(defaultBefore, targetRegistry.defaultComponentMap, "defaultComponentMap must remain unchanged after self‑duplication");
        assertEquals(tagBefore, targetRegistry.tagToClassMap, "tagToClassMap must remain unchanged after self‑duplication");
    }

    /* -------------------------------------------------------------
     *  8. Modifying source after duplicate does not affect target
     * ------------------------------------------------------------- */
    @Test
    void duplicateIsIndependentFromSubsequentSourceMutations() {
        // given: source has two entries
        sourceRegistry.add(House.class, "window", Window.class);
        sourceRegistry.add(House.class, "door", Door.class);
        sourceRegistry.tagToClassMap.put("houseTag", House.class);
        sourceRegistry.tagToClassMap.put("windowTag", Window.class);
        // when: duplicate
        targetRegistry.duplicate(sourceRegistry);
        // mutate source after duplication
        sourceRegistry.defaultComponentMap.clear();
        sourceRegistry.tagToClassMap.clear();
        // then: target still retains the copied entries
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        assertEquals(Door.class, targetRegistry.findDefaultComponentType(House.class, "door"));
        assertEquals(House.class, targetRegistry.tagToClassMap.get("houseTag"));
        assertEquals(Window.class, targetRegistry.tagToClassMap.get("windowTag"));
    }

    /* -------------------------------------------------------------
     *  9. Parameterized test for duplicating from an empty source
     * ------------------------------------------------------------- */
    @ParameterizedTest
    @ValueSource(booleans = { true, false })
    void duplicateFromEmptySourceParameterized(boolean targetPrepopulated) {
        // optionally pre‑populate target
        if (targetPrepopulated) {
            targetRegistry.add(House.class, "window", Window.class);
            targetRegistry.tagToClassMap.put("preTag", House.class);
        }
        // source is empty by default (setup)
        targetRegistry.duplicate(sourceRegistry);
        // expectations
        if (targetPrepopulated) {
            // original entries must stay
            assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
            assertEquals(House.class, targetRegistry.tagToClassMap.get("preTag"));
        } else {
            // both maps should stay empty
            assertTrue(targetRegistry.defaultComponentMap.isEmpty(), "Target defaultComponentMap should be empty");
            assertTrue(targetRegistry.tagToClassMap.isEmpty(), "Target tagToClassMap should be empty");
        }
    }
}
