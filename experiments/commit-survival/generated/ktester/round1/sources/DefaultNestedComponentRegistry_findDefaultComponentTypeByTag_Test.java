package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.util.HashMap;

class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_Test {

    private DefaultNestedComponentRegistry registry;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for each test to avoid cross‑test contamination
        registry = new DefaultNestedComponentRegistry();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the maps in case future tests rely on them.
        // The fields are package‑private, so we can access them directly.
        registry.tagToClassMap.clear();
        registry.defaultComponentMap.clear();
    }

    private static Stream<Arguments> provideTagNotRegisteredCases() {
        return Stream.of(// unregistered tag – map returns null → method returns null
        arguments("unregisteredTag", null), // null key – HashMap.get(null) returns null → method returns null
        arguments(null, null));
    }

    private static Stream<Arguments> provideTagRegisteredCanonicalCases() {
        return Stream.of(arguments("stringTag", String.class.getCanonicalName()), arguments("arrayListTag", ArrayList.class.getCanonicalName()));
    }

    @Test
    void findDefaultComponentTypeByTag_returnsCanonicalName_whenTagExists() {
        // GIVEN – a tag that is mapped to a concrete class
        String tag = "hashMapTag";
        registry.tagToClassMap.put(tag, HashMap.class);
        // WHEN – the method under test is invoked
        String result = registry.findDefaultComponentTypeByTag(tag);
        // THEN – the canonical name of the mapped class is returned
        assertEquals(HashMap.class.getCanonicalName(), result);
    }

    @Test
    void findDefaultComponentTypeByTag_returnsNull_whenTagAbsent() {
        // GIVEN – a tag that has not been registered
        String absentTag = "nonexistent";
        // WHEN – the method under test is invoked
        String result = registry.findDefaultComponentTypeByTag(absentTag);
        // THEN – null is returned
        assertNull(result);
    }

    @Test
    void findDefaultComponentTypeByTag_isCaseSensitive() {
        // GIVEN – a tag registered in lower case
        String lowerTag = "hashMapTag";
        registry.tagToClassMap.put(lowerTag, HashMap.class);
        // WHEN – we query with a different case
        String result = registry.findDefaultComponentTypeByTag("HASHMAPTAG");
        // THEN – the lookup should fail (Map is case‑sensitive)
        assertNull(result);
    }

    /* --------------------------------------------------------------
     * Group 1: tag not registered – the method should return null.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] tagName={0} → expected=null")
    @MethodSource("provideTagNotRegisteredCases")
    void findDefaultComponentTypeByTag_tagNotRegistered_returnsNull(String tagName, String expected) {
        // GIVEN – no entry is put into tagToClassMap (the map stays empty)
        // WHEN
        String result = registry.findDefaultComponentTypeByTag(tagName);
        // THEN
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------
     * Group 2: tag registered and the class has a canonical name.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] tagName={0} → expected={1}")
    @MethodSource("provideTagRegisteredCanonicalCases")
    void findDefaultComponentTypeByTag_tagRegistered_returnsCanonicalName(String tagName, String expectedCanonicalName) {
        // GIVEN – register a concrete class under the supplied tag
        Class<?> clazz = switch(tagName) {
            case "stringTag" ->
                String.class;
            case "arrayListTag" ->
                ArrayList.class;
            default ->
                throw new IllegalArgumentException("Unexpected tag: " + tagName);
        };
        registry.tagToClassMap.put(tagName, clazz);
        // WHEN
        String result = registry.findDefaultComponentTypeByTag(tagName);
        // THEN
        assertEquals(expectedCanonicalName, result);
    }

    /* --------------------------------------------------------------
     * Group 3: tag registered but the class has no canonical name
     * (e.g., an anonymous inner class). The method should return null.
     * -------------------------------------------------------------- */
    @Test
    void findDefaultComponentTypeByTag_anonymousClass_returnsNull() {
        // GIVEN – an anonymous inner class (canonical name is null)
        Object anonymousInstance = new Object() {
        };
        Class<?> anonymousClass = anonymousInstance.getClass();
        assertNull(anonymousClass.getCanonicalName(), "Sanity check: the test class must really have a null canonical name");
        registry.tagToClassMap.put("anonymousTag", anonymousClass);
        // WHEN
        String result = registry.findDefaultComponentTypeByTag("anonymousTag");
        // THEN
        assertNull(result, "Method should return null when the mapped class has no canonical name");
    }

    /* --------------------------------------------------------------
     * Group 4: tag registered with a static nested class/interface.
     * The canonical name should be returned correctly.
     * -------------------------------------------------------------- */
    @Test
    void findDefaultComponentTypeByTag_staticNestedClass_returnsCanonicalName() {
        // GIVEN – java.util.Map.Entry is a static nested interface
        registry.tagToClassMap.put("staticNestedTag", Map.Entry.class);
        // WHEN
        String result = registry.findDefaultComponentTypeByTag("staticNestedTag");
        // THEN
        assertEquals(Map.Entry.class.getCanonicalName(), result);
    }
}
