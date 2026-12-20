package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
// import ch.qos.logback.core.joran.util.Window;
// import ch.qos.logback.core.joran.util.House;

class DefaultNestedComponentRegistry_duplicate_Test {

    private DefaultNestedComponentRegistry sourceRegistry;

    private DefaultNestedComponentRegistry targetRegistry;

    @BeforeEach
    void setupBeforeEach() {
        sourceRegistry = new DefaultNestedComponentRegistry();
        targetRegistry = new DefaultNestedComponentRegistry();
    }

    private void addDefaultMapping(DefaultNestedComponentRegistry reg, Class<?> host, String property, Class<?> component) {
        reg.add(host, property, component);
    }

    private void putTagMapping(DefaultNestedComponentRegistry reg, String tag, Class<?> component) {
        reg.tagToClassMap.put(tag, component);
    }

    private HostClassAndPropertyDouble newKey(Class<?> host, String property) {
        // HostClassAndPropertyDouble has a public constructor (Class<?>, String) in the real code.
        return new HostClassAndPropertyDouble(host, property);
    }

    private void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = DefaultNestedComponentRegistry.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Stream<Arguments> nullValueScenarios() {
        return Stream.of(Arguments.of("defaultComponentMap", null, null), Arguments.of("tagToClassMap", null, null));
    }

//     @Test
//     void duplicateCopiesAllEntries() {
//         // given
//         String propertyName = "window";
//         sourceRegistry.add(House.class, propertyName, Window.class);
//         // when
//         targetRegistry.duplicate(sourceRegistry);
//         // then
//         Class<?> result = targetRegistry.findDefaultComponentType(House.class, propertyName);
//         assertEquals(Window.class, result, "Target registry should contain the entry copied from source");
//     }

//     @Test
//     void duplicateDoesNotCreateSharedMaps() {
//         // given
//         sourceRegistry.add(House.class, "window", Window.class);
//         targetRegistry.duplicate(sourceRegistry);
//         // when: modify source after duplication
//         sourceRegistry.add(House.class, "door", Window.class);
//         // then: target should not see the newly added entry
//         assertNull(targetRegistry.findDefaultComponentType(House.class, "door"), "Target registry must not reflect changes made to source after duplication");
//     }

//     @Test
//     void duplicateWithEmptySourceLeavesTargetUnchanged() {
//         // given: target already has an entry
//         targetRegistry.add(House.class, "window", Window.class);
//         // when: duplicate from an empty source
//         targetRegistry.duplicate(sourceRegistry);
//         // then: existing entry remains unchanged
//         Class<?> result = targetRegistry.findDefaultComponentType(House.class, "window");
//         assertEquals(Window.class, result, "Existing entries must remain after duplicating from an empty source");
//     }

    @Test
    void duplicateFromEmptySourceRegistry_targetRemainsEmpty() {
        // sourceRegistry is empty by default
        targetRegistry.duplicate(sourceRegistry);
        // both internal maps should stay empty
        assertTrue(targetRegistry.defaultComponentMap.isEmpty(), "defaultComponentMap should stay empty");
        assertTrue(targetRegistry.tagToClassMap.isEmpty(), "tagToClassMap should stay empty");
    }

//     @Test
//     void duplicateFromPopulatedSourceRegistry_copiesAllEntries() {
//         // Populate source with two defaultComponentMap entries
//         addDefaultMapping(sourceRegistry, House.class, "window", Window.class);
//         addDefaultMapping(sourceRegistry, Window.class, "door", House.class);
//         // Populate source with two tagToClassMap entries
//         putTagMapping(sourceRegistry, "tag1", House.class);
//         putTagMapping(sourceRegistry, "tag2", Window.class);
//         // duplicate
//         targetRegistry.duplicate(sourceRegistry);
//         // verify defaultComponentMap entries
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
//         assertEquals(House.class, targetRegistry.findDefaultComponentType(Window.class, "door"));
//         // verify tagToClassMap entries via direct access (package‑private)
//         assertEquals(House.class, targetRegistry.tagToClassMap.get("tag1"));
//         assertEquals(Window.class, targetRegistry.tagToClassMap.get("tag2"));
//     }

//     @Test
//     void duplicateWithOverlappingKeys_overwritesExistingValues() {
//         // Target already contains entries
//         addDefaultMapping(targetRegistry, House.class, "window", House.class);
//         putTagMapping(targetRegistry, "tag", Window.class);
//         // Source contains overlapping keys with new values
//         addDefaultMapping(sourceRegistry, House.class, "window", Window.class);
//         putTagMapping(sourceRegistry, "tag", House.class);
//         // duplicate
//         targetRegistry.duplicate(sourceRegistry);
//         // Overwritten values should be present
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
//         assertEquals(House.class, targetRegistry.tagToClassMap.get("tag"));
//     }

//     @Test
//     void selfDuplicate_isNoOpAndDoesNotThrow() {
//         // Populate target with an entry
//         addDefaultMapping(targetRegistry, House.class, "window", Window.class);
//         putTagMapping(targetRegistry, "tag", House.class);
//         // duplicate with itself
//         assertDoesNotThrow(() -> targetRegistry.duplicate(targetRegistry));
//         // State must be unchanged
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
//         assertEquals(House.class, targetRegistry.tagToClassMap.get("tag"));
//     }

    @Test
    void duplicateWithNullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(null), "Passing null should result in NullPointerException");
    }

//     @Test
//     void independenceOfSourceAfterDuplicate_sourceModificationNotSeenInTarget() {
//         // Populate source
//         addDefaultMapping(sourceRegistry, House.class, "window", Window.class);
//         putTagMapping(sourceRegistry, "tag", House.class);
//         // duplicate
//         targetRegistry.duplicate(sourceRegistry);
//         // modify source after duplication
//         sourceRegistry.add(House.class, "door", House.class);
//         putTagMapping(sourceRegistry, "newTag", Window.class);
//         // target must still contain only the original entries
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
//         assertNull(targetRegistry.findDefaultComponentType(House.class, "door"));
//         assertEquals(House.class, targetRegistry.tagToClassMap.get("tag"));
//         assertNull(targetRegistry.tagToClassMap.get("newTag"));
//     }

//     @Test
//     void duplicateEmptySourceIntoNonEmptyTarget_targetUnchanged() {
//         // target already populated
//         addDefaultMapping(targetRegistry, House.class, "window", Window.class);
//         putTagMapping(targetRegistry, "tag", House.class);
//         // source is empty
//         targetRegistry.duplicate(sourceRegistry);
//         // verify unchanged
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
//         assertEquals(House.class, targetRegistry.tagToClassMap.get("tag"));
//     }

//     @Test
//     void duplicateWithMixedOverlappingAndNewKeys() {
//         // Target initial state
//         // overlap later
//         addDefaultMapping(targetRegistry, House.class, "window", House.class);
//         // unrelated
//         addDefaultMapping(targetRegistry, Window.class, "door", Window.class);
//         // overlapping tag
//         putTagMapping(targetRegistry, "tag1", House.class);
//         // unrelated
//         putTagMapping(targetRegistry, "otherTag", Window.class);
//         // Source with overlapping K1 and new K2, overlapping tag1 and new tag2
//         // overwrite
//         addDefaultMapping(sourceRegistry, House.class, "window", Window.class);
//         // new entry
//         addDefaultMapping(sourceRegistry, House.class, "door", House.class);
//         // overwrite
//         putTagMapping(sourceRegistry, "tag1", Window.class);
//         // new tag
//         putTagMapping(sourceRegistry, "tag2", House.class);
//         // duplicate
//         targetRegistry.duplicate(sourceRegistry);
//         // Verify overwrites
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
//         // Verify new entries added
//         assertEquals(House.class, targetRegistry.findDefaultComponentType(House.class, "door"));
//         // Unrelated entries stay untouched
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(Window.class, "door"));
//         // Tag map checks
//         assertEquals(Window.class, targetRegistry.tagToClassMap.get("tag1"));
//         assertEquals(House.class, targetRegistry.tagToClassMap.get("tag2"));
//         assertEquals(Window.class, targetRegistry.tagToClassMap.get("otherTag"));
//     }

//     @Test
//     void duplicateWhenSourceMapsContainNullValues_copiesNulls() {
//         // Insert null values directly into source maps
//         sourceRegistry.defaultComponentMap.put(newKey(House.class, "nullProp"), null);
//         sourceRegistry.tagToClassMap.put("nullTag", null);
//         // duplicate
//         targetRegistry.duplicate(sourceRegistry);
//         // Verify that null values are present in target
//         assertNull(targetRegistry.defaultComponentMap.get(newKey(House.class, "nullProp")));
//         assertNull(targetRegistry.tagToClassMap.get("nullTag"));
//     }

//     @Test
//     void idempotentDuplicate_duplicateTwiceLeavesStateUnchanged() {
//         // Populate source
//         addDefaultMapping(sourceRegistry, House.class, "window", Window.class);
//         putTagMapping(sourceRegistry, "tag", House.class);
//         // First duplicate
//         targetRegistry.duplicate(sourceRegistry);
//         // Capture state snapshot
//         Map<HostClassAndPropertyDouble, Class<?>> snapshotDefault = new HashMap<>(targetRegistry.defaultComponentMap);
//         Map<String, Class<?>> snapshotTag = new HashMap<>(targetRegistry.tagToClassMap);
//         // Second duplicate with same source
//         targetRegistry.duplicate(sourceRegistry);
//         // Verify maps are identical to snapshot (no extra entries, no changes)
//         assertEquals(snapshotDefault, targetRegistry.defaultComponentMap, "defaultComponentMap should remain unchanged after second duplicate");
//         assertEquals(snapshotTag, targetRegistry.tagToClassMap, "tagToClassMap should remain unchanged after second duplicate");
//     }

//     @Test
//     void sourceClearedAfterDuplicate_targetUnaffected() {
//         // Populate source
//         addDefaultMapping(sourceRegistry, House.class, "window", Window.class);
//         putTagMapping(sourceRegistry, "tag", House.class);
//         // duplicate
//         targetRegistry.duplicate(sourceRegistry);
//         // Clear source maps via direct access (package‑private)
//         sourceRegistry.defaultComponentMap.clear();
//         sourceRegistry.tagToClassMap.clear();
//         // Target must still have the copied entries
//         assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
//         assertEquals(House.class, targetRegistry.tagToClassMap.get("tag"));
//     }

//     @Test
//     void duplicateWithIncompatibleKeyTypeInDefaultComponentMap_throwsClassCastException() throws Exception {
//         // Insert an invalid key (String) into source's defaultComponentMap via direct access
//         sourceRegistry.defaultComponentMap.put("invalidKey", House.class);
//         // duplicate should attempt to cast and fail
//         assertThrows(ClassCastException.class, () -> targetRegistry.duplicate(sourceRegistry), "Incompatible key type should cause ClassCastException");
//     }

//     @Test
//     void duplicateWithIncompatibleKeyTypeInTagToClassMap_throwsClassCastException() throws Exception {
//         // Insert an invalid key (Integer) into source's tagToClassMap via direct access
//         sourceRegistry.tagToClassMap.put(123, House.class);
//         // duplicate should attempt to cast and fail
//         assertThrows(ClassCastException.class, () -> targetRegistry.duplicate(sourceRegistry), "Incompatible tag key type should cause ClassCastException");
//     }

    @Test
    void duplicateWhenSourceInternalMapIsNull_throwsNullPointerException() throws Exception {
        // Set source's defaultComponentMap to null via reflection
        setField(sourceRegistry, "defaultComponentMap", null);
        // tagToClassMap stays valid
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(sourceRegistry), "Null defaultComponentMap in source should cause NullPointerException");
    }

//     @Test
//     void duplicateWhenTargetInternalMapIsNull_throwsNullPointerException() throws Exception {
//         // Populate source with a simple entry
//         addDefaultMapping(sourceRegistry, House.class, "window", Window.class);
//         // Nullify target's defaultComponentMap via reflection
//         setField(targetRegistry, "defaultComponentMap", null);
//         assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(sourceRegistry), "Null defaultComponentMap in target should cause NullPointerException");
//     }

//     @ParameterizedTest
//     @MethodSource("nullValueScenarios")
//     void duplicateWhenMapIsNull_throwsNullPointerException(String mapName, Object dummyKey, Object dummyValue) throws Exception {
//         // Prepare source with a valid entry for the other map
//         if ("defaultComponentMap".equals(mapName)) {
//             putTagMapping(sourceRegistry, "validTag", House.class);
//         } else {
//             addDefaultMapping(sourceRegistry, House.class, "validProp", Window.class);
//         }
//         // Nullify the specified map in source
//         setField(sourceRegistry, mapName, null);
//         assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(sourceRegistry), "Null " + mapName + " in source should cause NullPointerException");
//     }
}