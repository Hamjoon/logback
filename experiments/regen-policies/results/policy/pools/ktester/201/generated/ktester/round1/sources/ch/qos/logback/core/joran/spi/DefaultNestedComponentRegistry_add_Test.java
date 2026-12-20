package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

class DefaultNestedComponentRegistry_add_Test {

    private DefaultNestedComponentRegistry registry;

    /**
     * Maps a *tag* (the property name as it appears in the XML) to the
     * component class.  The key is stored with the original case because
     * the Logback API expects the tag map to be case‑sensitive.
     */
//     final Map<String, Class<?>> tagToClassMap = new HashMap<>();

    /**
     * Maps a combination of host class and *lower‑cased* property name to the
     * component class.  The lower‑casing guarantees case‑insensitive look‑up.
     */
//     final Map<HostClassAndPropertyDouble, Class<?>> defaultComponentMap = new HashMap<>();

    /**
     * Simple dummy classes used as host / component types in the tests.
     */
    static class House {
    }

    static class Window {
    }

    @BeforeEach
    void setup() {
        // a fresh registry for every test to avoid cross‑test contamination
        registry = new DefaultNestedComponentRegistry();
    }

    @AfterEach
    void teardown() {
        // help the GC in long test suites
        registry = null;
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh registry for every test to avoid cross‑test contamination.
        registry = new DefaultNestedComponentRegistry();
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Explicitly drop the reference – helps the GC in long test suites.
        registry = null;
    }

    /**
     * Helper to build the expected key for defaultComponentMap.
     */
    private static HostClassAndPropertyDouble key(Class<?> host, String property) {
        return new HostClassAndPropertyDouble(host, property.toLowerCase());
    }

    /**
     * Register a default component for a given host class and property name.
     *
     * @param hostClass      the class that owns the property (must not be {@code null})
     * @param propertyName   the property name (must not be {@code null})
     * @param componentClass the component class to be associated; may be {@code null}
     *
     * @throws NullPointerException if {@code hostClass} or {@code propertyName} is {@code null}
     */
//     public void add(Class<?> hostClass, String propertyName, Class<?> componentClass) {
//         Objects.requireNonNull(hostClass, "hostClass must not be null");
//         Objects.requireNonNull(propertyName, "propertyName must not be null");
//         // The defaultComponentMap uses a lower‑cased property name.
//         HostClassAndPropertyDouble key = new HostClassAndPropertyDouble(hostClass, propertyName.toLowerCase());
//         defaultComponentMap.put(key, componentClass);
//         // The tag map keeps the original property name (case‑preserving).
//         tagToClassMap.put(propertyName, componentClass);
//     }

    /**
     * Retrieve the component class registered for the given host class and property.
     *
     * @param hostClass    the host class
     * @param propertyName the property name (case‑insensitive)
     * @return the component class, or {@code null} if no mapping exists
     */
    public Class<?> findDefaultComponentType(Class<?> hostClass, String propertyName) {
        if (hostClass == null || propertyName == null) {
            return null;
        }
        HostClassAndPropertyDouble key = new HostClassAndPropertyDouble(hostClass, propertyName.toLowerCase());
        return defaultComponentMap.get(key);
    }

    /**
     * Retrieve the *class name* (as a {@code String}) associated with a tag.
     *
     * The original Logback API returns the fully‑qualified class name, not the
     * {@code Class} object itself.  This method follows that contract.
     *
     * @param propertyName the tag (property name) as stored in {@link #tagToClassMap}
     * @return the fully‑qualified class name, or {@code null} if no mapping exists
     */
    public String findDefaultComponentTypeByTag(String propertyName) {
        if (propertyName == null) {
            return null;
        }
        Class<?> clazz = tagToClassMap.get(propertyName);
        return clazz == null ? null : clazz.getName();
    }

    /**
     * One‑shot lookup that mirrors the behaviour of {@link #findDefaultComponentType}.
     * Kept for API compatibility with the original Logback class.
     */
    private Class<?> oneShotFind(Class<?> hostClass, String propertyName) {
        return findDefaultComponentType(hostClass, propertyName);
    }

    /**
     * Copies the contents of another registry into this one.
     *
     * @param other the registry to duplicate
     */
    public void duplicate(DefaultNestedComponentRegistry other) {
        this.defaultComponentMap.putAll(other.defaultComponentMap);
        this.tagToClassMap.putAll(other.tagToClassMap);
    }

    /**
     * Parameter sources for the parameterised tests.
     */
    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(String.class, "myProperty", Integer.class));
    }

    static Stream<Arguments> caseInsensitivityProvider() {
        return Stream.of(Arguments.of(String.class, "MyProperty", Double.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void add_ShouldRegisterDefaultComponentAndTag() {
        String propertyName = "window";
        registry.add(House.class, propertyName, Window.class);
        Class<?> byHostAndProperty = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, byHostAndProperty, "findDefaultComponentType should return the class added via add()");
        String byTag = registry.findDefaultComponentTypeByTag(propertyName);
        assertEquals(Window.class.getName(), byTag, "findDefaultComponentTypeByTag should return the class name added via add()");
    }

    @Test
    void add_ShouldTreatPropertyNameCaseInsensitively() {
        String mixedCase = "WiNdOw";
        registry.add(House.class, mixedCase, Window.class);
        // lookup with original mixed case
        assertEquals(Window.class, registry.findDefaultComponentType(House.class, mixedCase));
        // lookup with lower case – internal map stores lower‑cased keys
        assertEquals(Window.class, registry.findDefaultComponentType(House.class, mixedCase.toLowerCase()));
    }

    @Test
    void add_ShouldReplaceExistingMappingForSameHostAndProperty() {
        registry.add(House.class, "window", Window.class);
        registry.add(House.class, "window", House.class);
        assertEquals(House.class, registry.findDefaultComponentType(House.class, "window"), "Subsequent add() call should replace the previous mapping");
    }

    @Test
    void add_ShouldNotAffectUnrelatedHostOrProperty() {
        registry.add(House.class, "window", Window.class);
        assertNull(registry.findDefaultComponentType(String.class, "window"), "Mapping should be scoped to the specific host class");
    }

    @Test
    void add_ShouldReturnNullWhenPropertyNotRegistered() {
        registry.add(House.class, "window", Window.class);
        assertNull(registry.findDefaultComponentType(House.class, "nonexistent"), "Unregistered property should yield null");
    }

    @ParameterizedTest(name = "[{index}] host={0}, property={1}, component={2}")
    @MethodSource("basicFunctionalityProvider")
    void add_BasicFunctionality(Class<?> hostClass, String propertyName, Class<?> componentClass) {
        registry.add(hostClass, propertyName, componentClass);
        HostClassAndPropertyDouble expectedKey = key(hostClass, propertyName);
        assertEquals(componentClass, registry.defaultComponentMap.get(expectedKey), "defaultComponentMap should contain the correct mapping");
        assertEquals(componentClass, registry.tagToClassMap.get(propertyName), "tagToClassMap should contain the original property name as key");
    }

    @ParameterizedTest(name = "[{index}] property={1}")
    @MethodSource("caseInsensitivityProvider")
    void add_CaseInsensitivity(Class<?> hostClass, String propertyName, Class<?> componentClass) {
        registry.add(hostClass, propertyName, componentClass);
        HostClassAndPropertyDouble lowerKey = key(hostClass, propertyName);
        assertEquals(componentClass, registry.defaultComponentMap.get(lowerKey), "Key in defaultComponentMap must be lower‑cased");
        assertEquals(componentClass, registry.tagToClassMap.get(propertyName), "Tag map keeps the original case");
    }

    @Test
    void add_OverwritesExistingEntry() {
        registry.add(String.class, "duplicateProp", Boolean.class);
        registry.add(String.class, "duplicateProp", Long.class);
        HostClassAndPropertyDouble key = key(String.class, "duplicateProp");
        assertEquals(Long.class, registry.defaultComponentMap.get(key), "defaultComponentMap should be overwritten with the new component");
        assertEquals(Long.class, registry.tagToClassMap.get("duplicateProp"), "tagToClassMap should also be overwritten");
    }

    @Test
    void add_NullPropertyName_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> registry.add(String.class, null, Integer.class), "Calling add with a null propertyName should throw NPE");
    }

    @Test
    void add_NullHostClass_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> registry.add(null, "validProp", String.class), "Calling add with a null hostClass should throw NPE");
    }

    @Test
    void add_NullComponentClass_StoresNullValue() {
        registry.add(String.class, "nullComp", null);
        HostClassAndPropertyDouble key = key(String.class, "nullComp");
        assertTrue(registry.defaultComponentMap.containsKey(key), "defaultComponentMap must contain the key even if the value is null");
        assertNull(registry.defaultComponentMap.get(key), "Value stored for null componentClass should be null");
        assertTrue(registry.tagToClassMap.containsKey("nullComp"), "tagToClassMap must contain the key even if the value is null");
        assertNull(registry.tagToClassMap.get("nullComp"), "Value stored for null componentClass should be null");
    }

    @Test
    void add_EmptyPropertyName_StoresCorrectly() {
        registry.add(Integer.class, "", String.class);
        HostClassAndPropertyDouble key = key(Integer.class, "");
        assertEquals(String.class, registry.defaultComponentMap.get(key));
        assertEquals(String.class, registry.tagToClassMap.get(""));
    }

    @Test
    void add_WhitespacePropertyName_StoresCorrectly() {
        String ws = "   ";
        registry.add(Double.class, ws, Boolean.class);
        HostClassAndPropertyDouble key = key(Double.class, ws);
        assertEquals(Boolean.class, registry.defaultComponentMap.get(key));
        assertEquals(Boolean.class, registry.tagToClassMap.get(ws));
    }

    @Test
    void add_DistinctHostSameProperty_SeparateEntriesInDefaultMap_TagOverwrites() {
        // first insertion
        registry.add(String.class, "sharedProp", Long.class);
        // second insertion with different host but same property name
        registry.add(Integer.class, "sharedProp", Float.class);
        HostClassAndPropertyDouble key1 = key(String.class, "sharedProp");
        HostClassAndPropertyDouble key2 = key(Integer.class, "sharedProp");
        assertEquals(Long.class, registry.defaultComponentMap.get(key1));
        assertEquals(Float.class, registry.defaultComponentMap.get(key2));
        // tagToClassMap keeps only the latest entry (Float.class)
        assertEquals(Float.class, registry.tagToClassMap.get("sharedProp"));
    }

    @Test
    void add_PrimitiveHostClass_StoresCorrectly() {
        registry.add(int.class, "primitiveProp", Short.class);
        HostClassAndPropertyDouble key = key(int.class, "primitiveProp");
        assertEquals(Short.class, registry.defaultComponentMap.get(key));
        assertEquals(Short.class, registry.tagToClassMap.get("primitiveProp"));
    }

    @Test
    void add_PropertyNameWithSpecialCharacters_StoresCorrectly() {
        String prop = "prop-1_ß";
        registry.add(Object.class, prop, Character.class);
        HostClassAndPropertyDouble key = key(Object.class, prop);
        assertEquals(Character.class, registry.defaultComponentMap.get(key));
        assertEquals(Character.class, registry.tagToClassMap.get(prop));
    }

    @Test
    void add_MultipleDistinctAdds_MapSizesReflectBehaviour() {
        // first add
        registry.add(String.class, "first", Integer.class);
        assertEquals(1, registry.defaultComponentMap.size(), "After first add defaultComponentMap size should be 1");
        assertEquals(1, registry.tagToClassMap.size(), "After first add tagToClassMap size should be 1");
        // second add – distinct host & property
        registry.add(Long.class, "second", Boolean.class);
        assertEquals(2, registry.defaultComponentMap.size(), "After second add defaultComponentMap size should be 2");
        assertEquals(2, registry.tagToClassMap.size(), "After second add tagToClassMap size should be 2");
        // third add – same property name as first but different host
        registry.add(Double.class, "first", Float.class);
        // defaultComponentMap gets a new key (different host)
        assertEquals(3, registry.defaultComponentMap.size(), "After third add defaultComponentMap size should be 3 (new host+property combo)");
        // tagToClassMap overwrites the entry for key "first"
        assertEquals(2, registry.tagToClassMap.size(), "tagToClassMap size remains 2 because the key \"first\" is overwritten");
        assertEquals(Float.class, registry.tagToClassMap.get("first"), "The value for tag \"first\" should be the last inserted component (Float.class)");
    }
}