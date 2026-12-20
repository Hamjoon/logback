package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import java.lang.reflect.Field;
import java.util.Map;

class DefaultNestedComponentRegistry_add_Test {

    private DefaultNestedComponentRegistry registry;

    /**
     * Simple stub used as a host class in the tests.
     */
    static class House {
    }

    /**
     * Simple stub used as a component class in the tests.
     */
    static class Window {
    }

    @BeforeEach
    void setupBeforeEach() {
        registry = new DefaultNestedComponentRegistry();
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(Arguments.of(String.class, "Appender", Integer.class), Arguments.of(java.util.List.class, "filter", Double.class));
    }

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(// null propertyName -> NPE
        Arguments.of(String.class, null, Integer.class, NullPointerException.class), // null hostClass -> NPE
        Arguments.of(null, "Appender", Integer.class, NullPointerException.class), // null componentClass -> allowed, expect null returns
        Arguments.of(String.class, "Appender", null, null), // all non‑null, no exception expected
        Arguments.of(String.class, "Appender", Integer.class, null));
    }

    private static Stream<Arguments> specialCharactersProvider() {
        return Stream.of(// Empty property name
        Arguments.of(String.class, "", Boolean.class), // Leading/trailing spaces and mixed case
        Arguments.of(String.class, " my Prop ", Short.class), // Unicode characters
        Arguments.of(String.class, "spécial-ß", Long.class));
    }

    /* Helper to read the private tag‑to‑class map (case‑sensitive)          */
    private Class<?> findByTag(String tag) {
        try {
            Field f = DefaultNestedComponentRegistry.class.getDeclaredField("tagToClassMap");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, Class<?>> map = (Map<String, Class<?>>) f.get(registry);
            return map.get(tag);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    void addAndFindDefaultComponentType_simpleCase() {
        String propertyName = "window";
        registry.add(House.class, propertyName, Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result, "The component class should be returned for the exact property name");
    }

    @Test
    void addAndFindDefaultComponentType_caseInsensitiveLookup() {
        // Property name with mixed case is stored; lookup should succeed regardless of case.
        String mixedCaseProperty = "WiNdOw";
        registry.add(House.class, mixedCaseProperty, Window.class);
        // Lookup with lower case
        Class<?> lowerCaseResult = registry.findDefaultComponentType(House.class, "window");
        assertEquals(Window.class, lowerCaseResult, "Lookup should be case‑insensitive (lower case)");
        // Lookup with upper case
        Class<?> upperCaseResult = registry.findDefaultComponentType(House.class, "WINDOW");
        assertEquals(Window.class, upperCaseResult, "Lookup should be case‑insensitive (upper case)");
    }

    @Test
    void addAndFindByTag_preservesOriginalCase() {
        String tag = "windowTag";
        registry.add(House.class, tag, Window.class);
        // The tag‑to‑class map keeps the original tag string.
        Class<?> byTag = findByTag(tag);
        assertEquals(Window.class, byTag, "Tag lookup should succeed with the original case");
        // Different case should not match because the tag map is case‑sensitive.
        assertNull(findByTag(tag.toUpperCase()), "Tag lookup should be case‑sensitive and return null for a different case");
    }

    @Test
    void addOverridesPreviousMapping() {
        String property = "window";
        registry.add(House.class, property, Window.class);
        // Override with a different component class (use House itself as a dummy different class)
        registry.add(House.class, property, House.class);
        // The later addition should win.
        Class<?> result = registry.findDefaultComponentType(House.class, property);
        assertEquals(House.class, result, "The most recent mapping should overwrite the previous one");
    }

    @Test
    void absentMappingReturnsNull() {
        registry.add(House.class, "someProp", Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, "nonExistingProp");
        assertNull(result, "Lookup for a non‑registered property should return null");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] basic: host={0}, prop={1}, comp={2}")
    @MethodSource("basicFunctionalityProvider")
    void addBasicFunctionality(Class<?> hostClass, String propertyName, Class<?> componentClass) {
        // Act
        registry.add(hostClass, propertyName, componentClass);
        // Assert host‑property lookup (case‑insensitive)
        Class<?> byHostProp = registry.findDefaultComponentType(hostClass, propertyName);
        assertEquals(componentClass, byHostProp, () -> "Component class should be reachable via findDefaultComponentType for property '" + propertyName + "'");
        // Assert tag lookup (case‑sensitive, original string)
        Class<?> byTag = findByTag(propertyName);
        assertEquals(componentClass, byTag, () -> "Component class should be reachable via tag lookup for tag '" + propertyName + "'");
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] null handling: host={0}, prop={1}, comp={2}")
    @MethodSource("nullHandlingProvider")
    void addNullHandling(Class<?> hostClass, String propertyName, Class<?> componentClass, Class<? extends Throwable> expectedException) {
        // The add method should throw NPE for null hostClass or propertyName.
        if (expectedException != null) {
            assertThrows(expectedException, () -> registry.add(hostClass, propertyName, componentClass), "Expected a NullPointerException for null argument");
            return;
        }
        // When componentClass is null, the mapping is stored and lookups return null.
        registry.add(hostClass, propertyName, null);
        assertNull(registry.findDefaultComponentType(hostClass, propertyName), "Lookup should return null when componentClass was null");
        assertNull(findByTag(propertyName), "Tag lookup should return null when componentClass was null");
    }

    // -----------------------------------------------------------------
    @Test
    void caseSensitivityAndOverriding_FirstAddition() {
        // First addition with mixed‑case property name.
        registry.add(String.class, "Appender", Integer.class);
        // Host‑property map is case‑insensitive.
        Class<?> byHostProp = registry.findDefaultComponentType(String.class, "APPENDER");
        assertEquals(Integer.class, byHostProp, "Host‑property lookup must ignore case");
        // Tag map preserves original case.
        Class<?> byTag = findByTag("Appender");
        assertEquals(Integer.class, byTag, "Tag lookup must be case‑sensitive and match original case");
    }

    @Test
    void caseSensitivityAndOverriding_SecondAdditionOverridesHostMapOnly() {
        // Initial mapping
        registry.add(String.class, "Appender", Integer.class);
        // Second addition with same host class but lower‑cased property name.
        registry.add(String.class, "appender", Double.class);
        // Host‑property map should now point to Double (last addition wins)
        Class<?> byHostProp = registry.findDefaultComponentType(String.class, "APPENDER");
        assertEquals(Double.class, byHostProp, "Later addition should overwrite host‑property mapping");
        // Tag map retains both entries because keys differ by case.
        Class<?> tagUpper = findByTag("Appender");
        Class<?> tagLower = findByTag("appender");
        assertEquals(Integer.class, tagUpper, "Original tag entry must stay unchanged");
        assertEquals(Double.class, tagLower, "New tag entry must be stored under its exact case");
    }

    // -----------------------------------------------------------------
    @Test
    void duplicateHandling_InitialAndOverwrite() {
        // Initial mapping
        registry.add(java.util.List.class, "filter", Double.class);
        assertEquals(Double.class, registry.findDefaultComponentType(java.util.List.class, "filter"));
        assertEquals(Double.class, findByTag("filter"));
        // Overwrite with a different component class
        registry.add(java.util.List.class, "filter", Float.class);
        assertEquals(Float.class, registry.findDefaultComponentType(java.util.List.class, "filter"), "Overwrite should affect host‑property lookup");
        assertEquals(Float.class, findByTag("filter"), "Overwrite should affect tag lookup");
    }

    @Test
    void duplicateHandling_ReaddingIdenticalMappingHasNoEffect() {
        registry.add(java.util.List.class, "filter", Float.class);
        // Re‑add the same mapping
        registry.add(java.util.List.class, "filter", Float.class);
        assertEquals(Float.class, registry.findDefaultComponentType(java.util.List.class, "filter"));
        assertEquals(Float.class, findByTag("filter"));
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] special chars: prop=''{1}''")
    @MethodSource("specialCharactersProvider")
    void addSpecialCharactersAndEmpty(Class<?> hostClass, String propertyName, Class<?> componentClass) {
        registry.add(hostClass, propertyName, componentClass);
        // Host‑property lookup is case‑insensitive but otherwise exact.
        Class<?> byHostProp = registry.findDefaultComponentType(hostClass, propertyName);
        assertEquals(componentClass, byHostProp, () -> "Host‑property lookup should return the component for property '" + propertyName + "'");
        // Tag lookup respects the original string (including spaces/unicode).
        Class<?> byTag = findByTag(propertyName);
        assertEquals(componentClass, byTag, () -> "Tag lookup should return the component for tag '" + propertyName + "'");
    }

    @Test
    void addAndFindDefaultComponentClass_simpleCase() {
        String propertyName = "window";
        registry.add(House.class, propertyName, Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result, "The component class should be returned for the exact property name");
    }

    @Test
    void addAndFindDefaultComponentClass_caseInsensitiveLookup() {
        // Property name with mixed case is stored; lookup should succeed regardless of case.
        String mixedCaseProperty = "WiNdOw";
        registry.add(House.class, mixedCaseProperty, Window.class);
        // Lookup with lower case
        Class<?> lowerCaseResult = registry.findDefaultComponentType(House.class, "window");
        assertEquals(Window.class, lowerCaseResult, "Lookup should be case‑insensitive (lower case)");
        // Lookup with upper case
        Class<?> upperCaseResult = registry.findDefaultComponentType(House.class, "WINDOW");
        assertEquals(Window.class, upperCaseResult, "Lookup should be case‑insensitive (upper case)");
    }
}
