package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DefaultNestedComponentRegistry_add_Test {

    private DefaultNestedComponentRegistry registry;

    /* --------------------------------------------------------------------- */
    static class House {
    }

    static class Window {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh registry for every test to avoid cross‑test contamination.
        registry = new DefaultNestedComponentRegistry();
    }

    @AfterEach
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

    static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(String.class, "myProperty", Integer.class));
    }

    static Stream<Arguments> caseInsensitivityProvider() {
        return Stream.of(Arguments.of(String.class, "MyProperty", Double.class));
    }

    @Test
    void add_ShouldRegisterDefaultComponentAndTag() {
        // given
        String propertyName = "window";
        // when
        registry.add(House.class, propertyName, Window.class);
        // then
        Class<?> byHostAndProperty = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, byHostAndProperty, "findDefaultComponentType should return the class added via add()");
        // The original Logback API returns the component class name as a String for this method.
        String byTag = registry.findDefaultComponentTypeByTag(propertyName);
        assertEquals(Window.class.getName(), byTag, "findDefaultComponentTypeByTag should return the class name added via add()");
    }

    @Test
    void add_ShouldTreatPropertyNameCaseInsensitively() {
        // given
        String mixedCase = "WiNdOw";
        // when
        registry.add(House.class, mixedCase, Window.class);
        // then
        // lookup with original mixed case
        Class<?> resultMixed = registry.findDefaultComponentType(House.class, mixedCase);
        assertEquals(Window.class, resultMixed);
        // lookup with lower case – internal map stores lower‑cased keys
        Class<?> resultLower = registry.findDefaultComponentType(House.class, mixedCase.toLowerCase());
        assertEquals(Window.class, resultLower);
    }

    @Test
    void add_ShouldReplaceExistingMappingForSameHostAndProperty() {
        // given
        registry.add(House.class, "window", Window.class);
        // when – add a different class for the same host/property pair
        registry.add(House.class, "window", House.class);
        // then
        Class<?> result = registry.findDefaultComponentType(House.class, "window");
        assertEquals(House.class, result, "Subsequent add() call should replace the previous mapping");
    }

    @Test
    void add_ShouldNotAffectUnrelatedHostOrProperty() {
        // given
        registry.add(House.class, "window", Window.class);
        // when
        Class<?> result = registry.findDefaultComponentType(String.class, "window");
        // then
        assertNull(result, "Mapping should be scoped to the specific host class");
    }

    @Test
    void add_ShouldReturnNullWhenPropertyNotRegistered() {
        // given
        registry.add(House.class, "window", Window.class);
        // when
        Class<?> result = registry.findDefaultComponentType(House.class, "nonexistent");
        // then
        assertNull(result, "Unregistered property should yield null");
    }

    @ParameterizedTest(name = "[{index}] host={0}, property={1}, component={2}")
    @MethodSource("basicFunctionalityProvider")
    void add_BasicFunctionality(Class<?> hostClass, String propertyName, Class<?> componentClass) {
        // when
        registry.add(hostClass, propertyName, componentClass);
        // then – defaultComponentMap contains the lower‑cased key
        HostClassAndPropertyDouble expectedKey = key(hostClass, propertyName);
        assertEquals(componentClass, registry.defaultComponentMap.get(expectedKey), "defaultComponentMap should contain the correct mapping");
        // and – tagToClassMap contains the original property name as key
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
        // first insertion
        registry.add(String.class, "duplicateProp", Boolean.class);
        // second insertion with same host & property but different component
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
        // The expected behaviour depends on HostClassAndPropertyDouble implementation.
        // In the original Logback code the constructor checks for null and throws NPE.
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
        // defaultComponentMap must contain two distinct keys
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
        // tagToClassMap overwrites the entry for key \"first\"
        assertEquals(2, registry.tagToClassMap.size(), "tagToClassMap size remains 2 because the key \"first\" is overwritten");
        assertEquals(Float.class, registry.tagToClassMap.get("first"), "The value for tag \"first\" should be the last inserted component (Float.class)");
    }
}
