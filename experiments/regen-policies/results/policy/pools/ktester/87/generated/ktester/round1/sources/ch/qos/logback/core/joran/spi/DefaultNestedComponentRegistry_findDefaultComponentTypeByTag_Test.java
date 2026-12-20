import java.util.stream.Stream;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class DefaultNestedComponentRegistry_findDefaultComponentTypeByTag_Test {

//     private DefaultNestedComponentRegistry registry;

    class LocalClass {
    }

    // Simple placeholder classes for the original explicit tests.
    static class Window {
    }

    static class House {
    }

    // Static outer class with a static inner class to test inner‑class canonical names.
    static class Outer {

        static class Inner {
        }
    }

    static class Inner {
    }

//     static class Inner {
    }

//     class LocalClass {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh registry for each test.
//         registry = new DefaultNestedComponentRegistry();
    }

    /**
     * Supplies all test cases described in the JSON specification.
     *
     * Each {@link Arguments} entry contains:
     * <ol>
     *   <li>tag name supplied to the method</li>
     *   <li>class to register under that tag (null = no registration)</li>
     *   <li>expected canonical name (or {@code null})</li>
     *   <li>human‑readable description</li>
     * </ol>
     */
    static Stream<Arguments> findDefaultComponentTypeByTagProvider() {
        // 1. nonExistingTag – not registered → null
        Arguments nonExisting = Arguments.of("nonExistingTag", null, null, "Tag is not present in the registry – the method should return null.");
        // 2. stringTag – maps to java.lang.String → canonical name
        Arguments stringTag = Arguments.of("stringTag", String.class, String.class.getCanonicalName(), "Tag is mapped to a regular public class (java.lang.String).");
        // 3. anonymousTag – maps to an anonymous class (canonical name = null)
        Class<?> anonymousClass = new Object() {
        }.getClass();
        Arguments anonymousTag = Arguments.of("anonymousTag", anonymousClass, null, "Tag is mapped to an anonymous class whose getCanonicalName() returns null.");
        // 4. null tag name – map returns null → null
        Arguments nullTag = Arguments.of(null, null, null, "Null is passed as the tag name. HashMap#get returns null, so the method should return null.");
        // 5. empty string – not registered → null
        Arguments emptyTag = Arguments.of("", null, null, "Empty string tag that is not registered – the method should return null.");
        // 6. intArrayTag – maps to int[] class → "int[]"
        Arguments intArrayTag = Arguments.of("intArrayTag", int[].class, int[].class.getCanonicalName(), "Tag is registered to an array class (int[]).");
        // 7. primitiveTag – maps to int.class → "int"
        Arguments primitiveTag = Arguments.of("primitiveTag", int.class, int.class.getCanonicalName(), "Tag is registered to a primitive type class (int.class).");
        // 8. innerClassTag – static inner class → canonical name with $ separator
        Arguments innerClassTag = Arguments.of("innerClassTag", Outer.Inner.class, Outer.Inner.class.getCanonicalName(), "Tag is registered to a static inner class.");
        // 9. localClassTag – local (method‑scoped) class → canonical name = null
        class LocalClass {
        }
        Arguments localClassTag = Arguments.of("localClassTag", LocalClass.class, null, "Tag is registered to a local (method‑scoped) class whose getCanonicalName() returns null.");
        // 10. leading whitespace – not registered (exact match required) → null
        Arguments leadingWhitespaceTag = Arguments.of("  stringTag", null, null, "Tag name contains leading whitespace and is not present in the registry.");
        // 11. case‑sensitive mismatch – not registered → null
        Arguments caseMismatchTag = Arguments.of("StringTag", null, null, "Tag name differs only by case from a registered key; map is case‑sensitive.");
        // 12. veryLongTagName_ – not registered → null
        Arguments veryLongTag = Arguments.of("veryLongTagName_", null, null, "A very long tag string that is not registered.");
        return Stream.of(nonExisting, stringTag, anonymousTag, nullTag, emptyTag, intArrayTag, primitiveTag, innerClassTag, localClassTag, leadingWhitespaceTag, caseMismatchTag, veryLongTag);
    }

    @Test
    void shouldReturnCanonicalNameWhenTagIsPresent() {
        // given: a tag mapped to a concrete class
        registry.tagToClassMap.put("window", Window.class);
        // when: we look up the tag
        String result = registry.findDefaultComponentTypeByTag("window");
        // then: the canonical name of the class is returned
        Assertions.assertEquals(Window.class.getCanonicalName(), result);
    }

    @Test
    void shouldReturnNullWhenTagIsAbsent() {
        // given: the registry does NOT contain the queried tag
        registry.tagToClassMap.put("house", House.class);
        // when: we look up a different tag
        String result = registry.findDefaultComponentTypeByTag("door");
        // then: null is returned
        Assertions.assertNull(result);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("findDefaultComponentTypeByTagProvider")
    void shouldResolveTagAccordingToSpecification(String tagName, Class<?> classToRegister, String expectedCanonicalName, String description) {
        // Populate the map only when a class is supplied for the tag.
        if (classToRegister != null) {
            registry.tagToClassMap.put(tagName, classToRegister);
        }
        // Exercise the method under test.
        String actual = registry.findDefaultComponentTypeByTag(tagName);
        // Verify the result matches the expectation.
        Assertions.assertEquals(expectedCanonicalName, actual, description);
    }
}