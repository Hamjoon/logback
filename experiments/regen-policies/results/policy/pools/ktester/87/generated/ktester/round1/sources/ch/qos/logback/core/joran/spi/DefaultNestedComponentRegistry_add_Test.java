import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

// @ExtendWith(MockitoExtension.class)
class DefaultNestedComponentRegistry_add_Test {

//     private DefaultNestedComponentRegistry registry;

    class UnrelatedHost {
    }

    /**
     * Simple placeholder for a host class used in the tests.
     */
    static class House {
    }

    /**
     * Simple placeholder for a component class used in the tests.
     */
    static class Window {
    }

    /**
     * Data holder for the parameterised test that checks normal behaviour of {@code add}.
     */
    static class NormalCase {

        final Class<?> hostClass;

        final String propertyName;

        final Class<?> componentClass;

        final String description;

        NormalCase(Class<?> hostClass, String propertyName, Class<?> componentClass, String description) {
            this.hostClass = hostClass;
            this.propertyName = propertyName;
            this.componentClass = componentClass;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     class UnrelatedHost {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh registry for each test to avoid cross‑test contamination.
//         registry = new DefaultNestedComponentRegistry();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in large test suites.
        registry = null;
    }

    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(Arguments.of(new NormalCase(String.class, "Appender", Integer.class, "Standard addition – lower‑cased key for default map, original case for tag map")), Arguments.of(new NormalCase(String.class, "ApPeNdEr", Double.class, "Property name case handling – default map is case‑insensitive, tag map is case‑sensitive")));
    }

    /**
     * Verify that {@code add} stores the component class so that it can be retrieved
     * via {@link DefaultNestedComponentRegistry#findDefaultComponentType(Class, String)}.
     */
    @Test
    void add_ShouldRegisterDefaultComponent() {
        // given
        String propertyName = "window";
        // when
        registry.add(House.class, propertyName, Window.class);
        // then
        Class<?> result = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result, "The component class should be retrievable via findDefaultComponentType");
    }

    /**
     * Verify that the tag‑to‑class mapping works and can be queried with
     * {@link DefaultNestedComponentRegistry#findDefaultComponentTypeByTag(String)}.
     */
    @Test
    void add_ShouldRegisterTagMapping() {
        // given
        String tagName = "window";
        // when
        registry.add(House.class, tagName, Window.class);
        // then
        Class<?> result = registry.findDefaultComponentTypeByTag(tagName);
        assertEquals(Window.class, result, "The component class should be retrievable via findDefaultComponentTypeByTag");
    }

    /**
     * The {@code add} method lower‑cases the property name for the default‑component map.
     * This test ensures that look‑ups are case‑insensitive.
     */
    @Test
    void add_PropertyNameIsCaseInsensitive() {
        // given
        String mixedCaseProperty = "WiNdOw";
        // when
        registry.add(House.class, mixedCaseProperty, Window.class);
        // then
        // Lookup with lower‑case name – should succeed.
        Class<?> resultLower = registry.findDefaultComponentType(House.class, "window");
        assertEquals(Window.class, resultLower, "Lookup should be case‑insensitive (lower case)");
        // Lookup with original mixed case – should also succeed.
        Class<?> resultMixed = registry.findDefaultComponentType(House.class, mixedCaseProperty);
        assertEquals(Window.class, resultMixed, "Lookup should be case‑insensitive (original case)");
    }

    /**
     * Adding a mapping for one host class must not affect look‑ups for a different host class.
     */
    @Test
    void add_DoesNotLeakBetweenDifferentHostClasses() {
        // given
        registry.add(House.class, "window", Window.class);
        class UnrelatedHost {
        }
        Class<?> result = registry.findDefaultComponentType(UnrelatedHost.class, "window");
        // then
        assertNull(result, "A mapping for one host class must not be visible for another host class");
    }

    /**
     * Adding a mapping with a null component class should not throw, but the lookup should return null.
     * This reflects the current contract of the map (no explicit validation in add()).
     */
    @Test
    void add_NullComponentClassHandledGracefully() {
        // given
        registry.add(House.class, "nullComp", null);
        // when
        Class<?> result = registry.findDefaultComponentType(House.class, "nullComp");
        // then
        assertNull(result, "A null component class should be stored as null and returned as such");
    }

    @ParameterizedTest(name = "[{index}] {0.description}")
    @MethodSource("normalCasesProvider")
    void add_NormalBehaviour_ShouldPopulateBothMaps(NormalCase tc) {
        // when
        registry.add(tc.hostClass, tc.propertyName, tc.componentClass);
        // then – default map (case‑insensitive)
        Class<?> fromDefault = registry.findDefaultComponentType(tc.hostClass, tc.propertyName);
        assertEquals(tc.componentClass, fromDefault, "Component should be retrievable from defaultComponentMap with the original case");
        // also verify that a different case works for the default map
        Class<?> fromDefaultUpper = registry.findDefaultComponentType(tc.hostClass, tc.propertyName.toUpperCase());
        assertEquals(tc.componentClass, fromDefaultUpper, "Default map lookup must be case‑insensitive");
        // then – tag map (case‑sensitive)
        Class<?> fromTag = registry.findDefaultComponentTypeByTag(tc.propertyName);
        assertEquals(tc.componentClass, fromTag, "Component should be retrievable from tagToClassMap using the exact tag");
    }

    @Test
    void add_NullHostClass_ShouldThrowNPE() {
        // given
        Class<?> hostClass = null;
        String propertyName = "Appender";
        Class<?> componentClass = Integer.class;
        // when / then
        assertThrows(NullPointerException.class, () -> registry.add(hostClass, propertyName, componentClass), "Passing a null hostClass must result in NullPointerException");
    }

    @Test
    void add_NullPropertyName_ShouldThrowNPE() {
        // given
        Class<?> hostClass = String.class;
        String propertyName = null;
        Class<?> componentClass = Integer.class;
        // when / then
        assertThrows(NullPointerException.class, () -> registry.add(hostClass, propertyName, componentClass), "Passing a null propertyName must result in NullPointerException");
    }

    @Test
    void add_NullComponentClass_ShouldBeStoredAsNull() {
        // given
        Class<?> hostClass = String.class;
        String propertyName = "Appender";
        Class<?> componentClass = null;
        // when
        registry.add(hostClass, propertyName, componentClass);
        // then – default map returns null
        assertNull(registry.findDefaultComponentType(hostClass, propertyName), "Lookup in defaultComponentMap must return null for a null component class");
        // and tag map also returns null
        assertNull(registry.findDefaultComponentTypeByTag(propertyName), "Lookup in tagToClassMap must return null for a null component class");
    }

    @Test
    void add_OverwritesDefaultMapButNotTagMap_WhenSameHostAndPropertyDifferentCase() {
        // first registration
        registry.add(String.class, "Appender", Integer.class);
        // second registration – same host, same property (different case)
        registry.add(String.class, "APPENDER", Double.class);
        // default map is keyed by lower‑cased property name → second component wins
        Class<?> fromDefault = registry.findDefaultComponentType(String.class, "Appender");
        assertEquals(Double.class, fromDefault, "Default map should contain the component from the second add (case‑insensitive key)");
        // tag map keeps original case → both tags exist
        Class<?> fromTagOriginal = registry.findDefaultComponentTypeByTag("Appender");
        assertEquals(Integer.class, fromTagOriginal, "Tag map should still contain the first component for the original tag");
        Class<?> fromTagUpper = registry.findDefaultComponentTypeByTag("APPENDER");
        assertEquals(Double.class, fromTagUpper, "Tag map should contain the second component for the upper‑case tag");
    }

    @Test
    void add_DistinctHostClassesCreateIndependentEntries() {
        // same property name for two different host classes
        registry.add(String.class, "Appender", Integer.class);
        registry.add(Object.class, "Appender", Double.class);
        // lookup for String host
        Class<?> forString = registry.findDefaultComponentType(String.class, "Appender");
        assertEquals(Integer.class, forString, "String host should map to Integer component");
        // lookup for Object host
        Class<?> forObject = registry.findDefaultComponentType(Object.class, "Appender");
        assertEquals(Double.class, forObject, "Object host should map to Double component");
    }

    @Test
    void add_EmptyPropertyName_ShouldBeHandled() {
        // given
        String empty = "";
        registry.add(String.class, empty, Integer.class);
        // then – both maps must return the component
        assertEquals(Integer.class, registry.findDefaultComponentType(String.class, empty), "Empty property name must be stored in defaultComponentMap");
        assertEquals(Integer.class, registry.findDefaultComponentTypeByTag(empty), "Empty property name must be stored in tagToClassMap");
    }

    @Test
    void add_UnicodePropertyName_ShouldBeCaseInsensitiveInDefaultMap() {
        // property containing non‑ASCII characters
        String unicode = "Äppënder";
        String unicodeUpper = "ÄPPËNDER";
        registry.add(String.class, unicode, Integer.class);
        // default map – case‑insensitive according to Unicode lower‑casing
        Class<?> fromDefault = registry.findDefaultComponentType(String.class, unicodeUpper);
        assertEquals(Integer.class, fromDefault, "Default map must treat Unicode property names case‑insensitively");
        // tag map – case‑sensitive, must use the original spelling
        Class<?> fromTag = registry.findDefaultComponentTypeByTag(unicode);
        assertEquals(Integer.class, fromTag, "Tag map must keep the original Unicode spelling");
    }
}