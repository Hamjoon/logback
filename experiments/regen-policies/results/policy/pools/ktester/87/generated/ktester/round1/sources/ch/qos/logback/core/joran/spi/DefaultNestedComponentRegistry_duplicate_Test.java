package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

class DefaultNestedComponentRegistry_duplicate_Test {

    private DefaultNestedComponentRegistry sourceRegistry;

    private DefaultNestedComponentRegistry targetRegistry;

    // Simple dummy component used for testing merging behaviour
    static class DummyComponent {
    }

    /**
     * Simple host classes used as keys.
     */
    static class House {
    }

    static class Window {
    }

    static class Car {
    }

    static class Engine {
    }

    static class Building {
    }

    static class Door {
    }

    @BeforeEach
    void setupBeforeEach() {
        sourceRegistry = new DefaultNestedComponentRegistry();
        targetRegistry = new DefaultNestedComponentRegistry();
    }

    /**
     * Inserts a mapping into the {@code tagToClassMap} of a registry via reflection.
     */
    private static void putTagMapping(DefaultNestedComponentRegistry registry, String tag, Class<?> clazz) throws Exception {
        getTagToClassMap(registry).put(tag, clazz);
    }

    /**
     * Sets a private field (used to inject {@code null} maps for edge‑case tests).
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = DefaultNestedComponentRegistry.class.getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Verify that {@code duplicate} copies all mappings from the source registry
     * into the target registry.
     */
    @Test
    void duplicateCopiesAllMappings() {
        // given
        String propertyName = "window";
        sourceRegistry.add(House.class, propertyName, Window.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then
        Class<?> result = targetRegistry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result, "Target registry should contain the mapping copied from source");
    }

    /**
     * Verify that existing mappings in the target registry are preserved and the
     * source mappings are added on top of them.
     */
    @Test
    void duplicateMergesWithExistingMappings() {
        // given
        String sourceProp = "window";
        sourceRegistry.add(House.class, sourceProp, Window.class);
        String existingProp = "dummy";
        targetRegistry.add(House.class, existingProp, DummyComponent.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // then
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, sourceProp), "Source mapping should be present after duplication");
        assertEquals(DummyComponent.class, targetRegistry.findDefaultComponentType(House.class, existingProp), "Existing mapping should remain unchanged after duplication");
    }

    /**
     * Ensure that calling {@code duplicate} does not modify the source registry.
     */
    @Test
    void duplicateDoesNotAlterSource() {
        // given
        String propertyName = "window";
        sourceRegistry.add(House.class, propertyName, Window.class);
        // when
        targetRegistry.duplicate(sourceRegistry);
        // mutate target after duplication
        targetRegistry.add(House.class, "extra", DummyComponent.class);
        // then
        // source should still only contain its original mapping
        assertEquals(Window.class, sourceRegistry.findDefaultComponentType(House.class, propertyName), "Source registry should remain unchanged");
        assertNull(sourceRegistry.findDefaultComponentType(House.class, "extra"), "Source registry must not contain mappings added only to target");
    }

    /**
     * Duplicating from an empty registry into an empty registry should leave both
     * internal maps empty.
     */
    @Test
    void duplicateFromEmptyIntoEmpty()throws Exception {
        // both registries are freshly constructed -> empty
        targetRegistry.duplicate(sourceRegistry);
        assertTrue(getDefaultComponentMap(targetRegistry).isEmpty(), "defaultComponentMap of target should be empty");
        assertTrue(getTagToClassMap(targetRegistry).isEmpty(), "tagToClassMap of target should be empty");
    }

    /**
     * When the source registry holds two entries, duplicate should copy all of
     * them into the target registry.
     */
    @Test
    void duplicateFromRegistryWithTwoEntries() throws Exception {
        // populate source with two defaultComponentMap entries
        sourceRegistry.add(House.class, "window", Window.class);
        sourceRegistry.add(Car.class, "engine", Engine.class);
        // populate source tag map via reflection
        putTagMapping(sourceRegistry, "houseTag", House.class);
        putTagMapping(sourceRegistry, "carTag", Car.class);
        // duplicate
        targetRegistry.duplicate(sourceRegistry);
        // verify defaultComponentMap entries
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        assertEquals(Engine.class, targetRegistry.findDefaultComponentType(Car.class, "engine"));
        // verify tagToClassMap entries (using reflection because findDefaultComponentTypeByTag is not implemented here)
        assertEquals(House.class, getTagToClassMap(targetRegistry).get("houseTag"));
        assertEquals(Car.class, getTagToClassMap(targetRegistry).get("carTag"));
    }

    /**
     * Overlapping keys in the source overwrite the target's values, while
     * non‑overlapping keys are preserved.
     */
    @Test
    void duplicateOverlappingEntries() throws Exception {
        // target already has one entry
        targetRegistry.add(House.class, "window", DummyComponent.class);
        putTagMapping(targetRegistry, "houseTag", DummyComponent.class);
        // source has overlapping entry (different value) and a new entry
        // overlap
        sourceRegistry.add(House.class, "window", Window.class);
        // new
        sourceRegistry.add(Car.class, "engine", Engine.class);
        // overlap
        putTagMapping(sourceRegistry, "houseTag", House.class);
        // new
        putTagMapping(sourceRegistry, "carTag", Car.class);
        // duplicate
        targetRegistry.duplicate(sourceRegistry);
        // overlapping key should be overwritten
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        assertEquals(House.class, getTagToClassMap(targetRegistry).get("houseTag"));
        // non‑overlapping keys should be present
        assertEquals(Engine.class, targetRegistry.findDefaultComponentType(Car.class, "engine"));
        assertEquals(Car.class, getTagToClassMap(targetRegistry).get("carTag"));
    }

    /**
     * Passing {@code null} as the argument should result in a
     * {@link NullPointerException}.
     */
    @Test
    void duplicateWithNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(null));
    }

    /**
     * Duplicating from an empty source into a pre‑populated target must leave the
     * target unchanged.
     */
    @Test
    void duplicateEmptySourceIntoPrepopulatedTarget() throws Exception {
        // pre‑populate target
        targetRegistry.add(House.class, "window", Window.class);
        putTagMapping(targetRegistry, "houseTag", House.class);
        // source is empty (default constructed)
        targetRegistry.duplicate(sourceRegistry);
        // verify target unchanged
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        assertEquals(House.class, getTagToClassMap(targetRegistry).get("houseTag"));
    }

    /**
     * When both registries contain overlapping and unique entries, duplicate must
     * merge them correctly: overlapping entries are overwritten, unique entries are
     * retained.
     */
    @Test
    void duplicateMixedOverlappingAndNewEntries() throws Exception {
        // target initial entries
        // overlapping key
        targetRegistry.add(House.class, "window", DummyComponent.class);
        // unique to target
        targetRegistry.add(Building.class, "door", Door.class);
        putTagMapping(targetRegistry, "houseTag", DummyComponent.class);
        putTagMapping(targetRegistry, "buildingTag", Building.class);
        // source entries
        // overlapping
        sourceRegistry.add(House.class, "window", Window.class);
        // new
        sourceRegistry.add(Car.class, "engine", Engine.class);
        // overlapping
        putTagMapping(sourceRegistry, "houseTag", House.class);
        // new
        putTagMapping(sourceRegistry, "carTag", Car.class);
        // duplicate
        targetRegistry.duplicate(sourceRegistry);
        // overlapping entries should be overwritten
        assertEquals(Window.class, targetRegistry.findDefaultComponentType(House.class, "window"));
        assertEquals(House.class, getTagToClassMap(targetRegistry).get("houseTag"));
        // unique entries from both registries should be present
        assertEquals(Door.class, targetRegistry.findDefaultComponentType(Building.class, "door"));
        assertEquals(Building.class, getTagToClassMap(targetRegistry).get("buildingTag"));
        assertEquals(Engine.class, targetRegistry.findDefaultComponentType(Car.class, "engine"));
        assertEquals(Car.class, getTagToClassMap(targetRegistry).get("carTag"));
    }

    /**
     * Duplicating an instance onto itself should be a no‑op and must not corrupt
     * the internal state.
     */
    @Test
    void duplicateSelfIsNoOp() throws Exception {
        // populate registry
        targetRegistry.add(House.class, "window", Window.class);
        putTagMapping(targetRegistry, "houseTag", House.class);
        // capture state snapshots
        Map<?, ?> beforeDefault = new HashMap<>(getDefaultComponentMap(targetRegistry));
        Map<?, ?> beforeTag = new HashMap<>(getTagToClassMap(targetRegistry));
        // duplicate onto itself
        targetRegistry.duplicate(targetRegistry);
        // state must be unchanged
        assertEquals(beforeDefault, getDefaultComponentMap(targetRegistry));
        assertEquals(beforeTag, getTagToClassMap(targetRegistry));
    }

    /**
     * The source registry may contain {@code null} values. {@code duplicate}
     * should copy those entries without throwing.
     */
    @Test
    void duplicateWithNullValues() throws Exception {
        // source with null value in defaultComponentMap
        HostClassAndPropertyDouble key = new HostClassAndPropertyDouble(House.class, "window");
        getDefaultComponentMap(sourceRegistry).put(key, null);
        // source with null value in tagToClassMap
        getTagToClassMap(sourceRegistry).put("nullTag", null);
        // duplicate
        targetRegistry.duplicate(sourceRegistry);
        // verify null values are present in target
        assertNull(getDefaultComponentMap(targetRegistry).get(key));
        assertNull(getTagToClassMap(targetRegistry).get("nullTag"));
    }

    /**
     * The source registry may contain a {@code null} key. {@code duplicate}
     * should copy that entry (HashMap permits a null key).
     */
    @Test
    void duplicateWithNullKey() throws Exception {
        // null key for defaultComponentMap
        getDefaultComponentMap(sourceRegistry).put(null, Window.class);
        // null key for tagToClassMap
        getTagToClassMap(sourceRegistry).put(null, House.class);
        // duplicate
        targetRegistry.duplicate(sourceRegistry);
        // verify null keys are present
        assertEquals(Window.class, getDefaultComponentMap(targetRegistry).get(null));
        assertEquals(House.class, getTagToClassMap(targetRegistry).get(null));
    }

    /**
     * If the source's {@code defaultComponentMap} field is {@code null},
     * {@code duplicate} must throw a {@link NullPointerException}.
     */
    @Test
    void duplicateWhenSourceDefaultComponentMapIsNull() throws Exception {
        // set source's defaultComponentMap to null via reflection
        setField(sourceRegistry, "defaultComponentMap", null);
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(sourceRegistry));
    }

    /**
     * If the source's {@code tagToClassMap} field is {@code null},
     * {@code duplicate} must throw a {@link NullPointerException}.
     */
    @Test
    void duplicateWhenSourceTagToClassMapIsNull() throws Exception {
        setField(sourceRegistry, "tagToClassMap", null);
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(sourceRegistry));
    }

    /**
     * If the target's {@code defaultComponentMap} field is {@code null},
     * {@code duplicate} must throw a {@link NullPointerException}.
     */
    @Test
    void duplicateWhenTargetDefaultComponentMapIsNull() throws Exception {
        setField(targetRegistry, "defaultComponentMap", null);
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(sourceRegistry));
    }

    /**
     * If the target's {@code tagToClassMap} field is {@code null},
     * {@code duplicate} must throw a {@link NullPointerException}.
     */
    @Test
    void duplicateWhenTargetTagToClassMapIsNull() throws Exception {
        setField(targetRegistry, "tagToClassMap", null);
        assertThrows(NullPointerException.class, () -> targetRegistry.duplicate(sourceRegistry));
    }

    /**
     * Retrieves the private {@code defaultComponentMap} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<HostClassAndPropertyDouble, Class<?>> getDefaultComponentMap(DefaultNestedComponentRegistry registry) throws Exception {
        Field f = DefaultNestedComponentRegistry.class.getDeclaredField("defaultComponentMap");
        f.setAccessible(true);
        return (Map<HostClassAndPropertyDouble, Class<?>>) f.get(registry);
    }

    /**
     * Retrieves the private {@code tagToClassMap} field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getTagToClassMap(DefaultNestedComponentRegistry registry) throws Exception {
        Field f = DefaultNestedComponentRegistry.class.getDeclaredField("tagToClassMap");
        f.setAccessible(true);
        return (Map<String, Class<?>>) f.get(registry);
    }
}