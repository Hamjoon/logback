import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DefaultNestedComponentRegistry_findDefaultComponentType_Test {

//     private DefaultNestedComponentRegistry registry;

//     class Villa extends House {
    }

//     class Villa extends House {
    }

    // Simple host classes
    static class ConcreteHost {
    }

    static class SuperHost {
    }

    static class SubHost extends SuperHost {
    }

    static class LeafHost {
    }

    static class Level1Host {
    }

    static class Level2Host extends Level1Host {
    }

    static class Level3Host extends Level2Host {
    }

    // Interface for the interface‑mapping test
    interface MyInterface {
    }

    static class ImplClass implements MyInterface {
    }

    // Component (value) classes
    static class ComponentOne {
    }

    static class SuperComponent {
    }

    static class MixedCaseComponent {
    }

    static class ComponentGlobal {
    }

    static class InterfaceComponent {
    }

    static class WhitespaceComponent {
    }

    static class ComponentDeep {
    }

    static class ComponentSpecial {
    }

    static class ComponentCafe {
    }

    static class ComponentObject {
    }

    // Existing dummy classes used by the original smoke tests
    static class House {
    }

    static class Window {
    }

//     class Villa extends House {
    }

//     class Villa extends House {
    }

    @BeforeEach
    void setupBeforeEach() {
//         registry = new DefaultNestedComponentRegistry();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference – not strictly required but keeps the pattern clear.
        registry = null;
    }

    @Test
    void smoke() {
        String propertyName = "window";
        registry.add(House.class, propertyName, Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result);
    }

    @Test
    void absent() {
        registry.add(House.class, "a", Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, "other");
        assertNull(result);
    }

    @Test
    void propertyNameIsCaseInsensitive() {
        // Register using lower‑case name
        registry.add(House.class, "window", Window.class);
        // Lookup using mixed case
        Class<?> result = registry.findDefaultComponentType(House.class, "WiNdOw");
        assertEquals(Window.class, result);
    }

    @Test
    void findsComponentInSuperclassWhenNotRegisteredInSubclass() {
        // Register only for the superclass (House)
        registry.add(House.class, "window", Window.class);
        // Subclass of House – no explicit registration for this class
        class Villa extends House {
        }
        Class<?> result = registry.findDefaultComponentType(Villa.class, "window");
        assertEquals(Window.class, result);
    }

    @Test
    void returnsNullWhenNeitherClassNorSuperclassesContainMapping() {
        // Register for a different property on the superclass
        registry.add(House.class, "door", Window.class);
        class Villa extends House {
        }
        Class<?> result = registry.findDefaultComponentType(Villa.class, "window");
        assertNull(result);
    }

    /**
     * Direct match (case‑insensitive property name)
     */
    @Test
    void directMatchCaseInsensitivePropertyName() {
        // Setup: mapping for ConcreteHost with property "compone" (lower‑cased)
        registry.add(ConcreteHost.class, "compone", ComponentOne.class);
        // Lookup using mixed case "CompOne"
        Class<?> result = registry.findDefaultComponentType(ConcreteHost.class, "CompOne");
        assertEquals(ComponentOne.class, result);
    }

    /**
     * Superclass match (property found in a parent class)
     */
    @Test
    void superclassMatchPropertyFoundInParent() {
        // Register on the superclass SuperHost
        registry.add(SuperHost.class, "myprop", SuperComponent.class);
        // SubHost extends SuperHost but has no own registration
        Class<?> result = registry.findDefaultComponentType(SubHost.class, "myProp");
        assertEquals(SuperComponent.class, result);
    }

    /**
     * No match in hierarchy (returns null)
     */
    @Test
    void noMatchInHierarchyReturnsNull() {
        // No registration for LeafHost or its ancestors for "unknown"
        Class<?> result = registry.findDefaultComponentType(LeafHost.class, "unknown");
        assertNull(result);
    }

    /**
     * Null hostClass (should return null)
     */
    @Test
    void nullHostClassReturnsNull() {
        Class<?> result = registry.findDefaultComponentType(null, "any");
        assertNull(result);
    }

    /**
     * Null propertyName (should throw NullPointerException)
     */
    @Test
    void nullPropertyNameThrowsNPE() {
        assertThrows(NullPointerException.class, () -> registry.findDefaultComponentType(ConcreteHost.class, null));
    }

    /**
     * Empty property name (returns null when no mapping)
     */
    @Test
    void emptyPropertyNameReturnsNullWhenNoMapping() {
        // No registration for empty string on ConcreteHost
        Class<?> result = registry.findDefaultComponentType(ConcreteHost.class, "");
        assertNull(result);
    }

    /**
     * Property name with mixed case (verifies lower‑casing)
     */
    @Test
    void mixedCasePropertyNameMatchesLowerCasedKey() {
        registry.add(ConcreteHost.class, "mixedcase", MixedCaseComponent.class);
        Class<?> result = registry.findDefaultComponentType(ConcreteHost.class, "MiXeDCaSe");
        assertEquals(MixedCaseComponent.class, result);
    }

    /**
     * Global fallback on Object class (registry entry on java.lang.Object)
     */
    @Test
    void globalFallbackOnObjectClass() {
        registry.add(Object.class, "globalprop", ComponentGlobal.class);
        Class<?> result = registry.findDefaultComponentType(LeafHost.class, "globalProp");
        assertEquals(ComponentGlobal.class, result);
    }

    /**
     * Interface mapping is ignored (lookup uses only class hierarchy)
     */
    @Test
    void interfaceMappingIsIgnored() {
        // Register on the interface, not on any concrete class
        registry.add(MyInterface.class, "intfprop", InterfaceComponent.class);
        Class<?> result = registry.findDefaultComponentType(ImplClass.class, "intfProp");
        assertNull(result);
    }

    /**
     * Whitespace‑sensitive property name (exact match required)
     */
    @Test
    void whitespaceSensitivePropertyNameDoesNotMatchWithoutSpaces() {
        registry.add(ConcreteHost.class, " spaced ", WhitespaceComponent.class);
        Class<?> result = registry.findDefaultComponentType(ConcreteHost.class, "spaced");
        assertNull(result);
    }

    /**
     * Grandparent match (mapping on a higher ancestor)
     */
    @Test
    void grandparentMatchMappingOnHigherAncestor() {
        registry.add(Level1Host.class, "deep", ComponentDeep.class);
        Class<?> result = registry.findDefaultComponentType(Level3Host.class, "deep");
        assertEquals(ComponentDeep.class, result);
    }

    /**
     * Property name containing numbers and symbols
     */
    @Test
    void propertyNameWithNumbersAndSymbolsMatches() {
        registry.add(ConcreteHost.class, "prop1!", ComponentSpecial.class);
        Class<?> result = registry.findDefaultComponentType(ConcreteHost.class, "prop1!");
        assertEquals(ComponentSpecial.class, result);
    }

    /**
     * Non‑ASCII case conversion (locale‑neutral lower‑casing)
     */
    @Test
    void nonAsciiCaseConversionMatches() {
        registry.add(ConcreteHost.class, "café", ComponentCafe.class);
        Class<?> result = registry.findDefaultComponentType(ConcreteHost.class, "CAFÉ");
        assertEquals(ComponentCafe.class, result);
    }

    /**
     * Host class is java.lang.Object itself
     */
    @Test
    void hostClassIsObjectFindsMappingDirectly() {
        registry.add(Object.class, "objectprop", ComponentObject.class);
        Class<?> result = registry.findDefaultComponentType(Object.class, "objectProp");
        assertEquals(ComponentObject.class, result);
    }
}