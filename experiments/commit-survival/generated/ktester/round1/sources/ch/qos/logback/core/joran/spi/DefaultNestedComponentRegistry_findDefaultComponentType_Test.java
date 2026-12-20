package ch.qos.logback.core.joran.spi;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DefaultNestedComponentRegistry_findDefaultComponentType_Test {

    /**
     * System under test
     */
    private DefaultNestedComponentRegistry registry;

    /**
     * Simple host class used in the first few tests.
     */
    static class House {
    }

    /**
     * Simple component class used as the value stored in the registry.
     */
    static class Window {
    }

    static class BaseHouse extends House {
    }

    static class DerivedHouse extends BaseHouse {
    }

    // host classes
    static class Foo {
    }

    static class SubFoo extends Foo {
    }

    static class SubSubFoo extends SubFoo {
    }

    static class EmptyPropHost {
    }

    static class WhitespaceHost {
    }

    static class UnicodeHost {
    }

    // will be used for Object registration
    static class GlobalHost {
    }

    static class MyInterfaceImpl implements MyInterface {
    }

    // interface
    interface MyInterface {
    }

    // component classes (the values returned by the registry)
    static class BarComponent {
    }

    static class BazComponent {
    }

    static class MixedComponent {
    }

    static class DeepComponent {
    }

    static class SubFooOverrideComponent {
    }

    static class SecondComponent {
    }

    static class EmptyComponent {
    }

    static class MunichComponent {
    }

    static class GlobalComponent {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh registry for each test to avoid cross‑test contamination
        registry = new DefaultNestedComponentRegistry();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        registry = null;
    }

    /**
     * Smoke test – a direct match on the host class and property name (case‑sensitive
     * input is normalised to lower‑case inside the method).
     */
    @Test
    void findDefaultComponentType_directMatch() {
        String propertyName = "window";
        registry.add(House.class, propertyName, Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result);
    }

    /**
     * The lookup should be case‑insensitive because the implementation lower‑cases the
     * supplied property name before searching.
     */
    @Test
    void findDefaultComponentType_caseInsensitivePropertyName() {
        // mixed case
        String propertyName = "WiNdOw";
        registry.add(House.class, "window", Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, propertyName);
        assertEquals(Window.class, result);
    }

    /**
     * If the property is not registered for the given host class, the method must walk
     * up the inheritance hierarchy looking for a registration on a superclass.
     */
    @Test
    void findDefaultComponentType_inheritsFromSuperclass() {
        // Register on the base class only
        registry.add(BaseHouse.class, "window", Window.class);
        // Query using a subclass and a differently‑cased property name
        Class<?> result = registry.findDefaultComponentType(DerivedHouse.class, "WiNdOw");
        assertEquals(Window.class, result);
    }

    /**
     * When no matching entry exists in the registry (neither on the host class nor any
     * of its super‑classes) the method must return {@code null}.
     */
    @Test
    void findDefaultComponentType_absent() {
        registry.add(House.class, "someOtherProperty", Window.class);
        Class<?> result = registry.findDefaultComponentType(House.class, "nonexistent");
        assertNull(result);
    }

    /**
     * Verify that the method returns {@code null} when the host class hierarchy is
     * exhausted without finding a match.
     */
    @Test
    void findDefaultComponentType_noMatchInHierarchy() {
        // No registration for String.class, expect null
        Class<?> result = registry.findDefaultComponentType(String.class, "window");
        assertNull(result);
    }

    /**
     * Direct match – exact host class and property (case‑insensitive)
     */
    @Test
    void json_directMatch_exactHostAndProperty() {
        // host: Foo, property: Bar -> BarComponent
        registry.add(Foo.class, "Bar", BarComponent.class);
        Class<?> result = registry.findDefaultComponentType(Foo.class, "Bar");
        assertEquals(BarComponent.class, result);
    }

    /**
     * Inherited match – component defined in superclass
     */
    @Test
    void json_inheritedMatch_componentInSuperclass() {
        // Foo registers "baz"
        registry.add(Foo.class, "baz", BazComponent.class);
        // SubFoo does NOT register anything for "baz"
        Class<?> result = registry.findDefaultComponentType(SubFoo.class, "baz");
        assertEquals(BazComponent.class, result);
    }

    /**
     * No match – empty registry
     */
    @Test
    void json_noMatch_emptyRegistry() {
        // Registry is empty, lookup should return null
        Class<?> result = registry.findDefaultComponentType(Foo.class, "unknown");
        assertNull(result);
    }

    /**
     * Case‑insensitivity of property name
     */
    @Test
    void json_caseInsensitivity_mixedCaseInput() {
        registry.add(Foo.class, "mixedcase", MixedComponent.class);
        Class<?> result = registry.findDefaultComponentType(Foo.class, "MiXeDcAsE");
        assertEquals(MixedComponent.class, result);
    }

    /**
     * Null hostClass argument – should return null without NPE
     */
    @Test
    void json_nullHostClass_returnsNull() {
        // propertyName is non‑null, hostClass is null
        Class<?> result = registry.findDefaultComponentType(null, "any");
        assertNull(result);
    }

    /**
     * Null propertyName argument – expect NPE
     */
    @Test
    void json_nullPropertyName_throwsNPE() {
        assertThrows(NullPointerException.class, () -> registry.findDefaultComponentType(Foo.class, null));
    }

    /**
     * Multiple levels of inheritance – first match at grand‑parent
     */
    @Test
    void json_multipleInheritance_grandParentMatch() {
        registry.add(Foo.class, "deepProp", DeepComponent.class);
        // SubFoo and SubSubFoo have no registration for "deepProp"
        Class<?> result = registry.findDefaultComponentType(SubSubFoo.class, "deepProp");
        assertEquals(DeepComponent.class, result);
    }

    /**
     * Subclass overrides superclass registration
     */
    @Test
    void json_subclassOverridesSuperclass() {
        // super registration
        registry.add(Foo.class, "overrideProp", BarComponent.class);
        // subclass registration
        registry.add(SubFoo.class, "overrideProp", SubFooOverrideComponent.class);
        Class<?> result = registry.findDefaultComponentType(SubFoo.class, "overrideProp");
        assertEquals(SubFooOverrideComponent.class, result);
    }

    /**
     * Multiple properties in same host class
     */
    @Test
    void json_multipleProperties_sameHost() {
        registry.add(Foo.class, "firstProp", BarComponent.class);
        registry.add(Foo.class, "secondProp", SecondComponent.class);
        Class<?> result = registry.findDefaultComponentType(Foo.class, "secondProp");
        assertEquals(SecondComponent.class, result);
    }

    /**
     * Interface host class does not search super‑interfaces
     */
    @Test
    void json_interfaceHost_noSuperInterfaceSearch() {
        // Register on the concrete implementation, not on the interface itself
        registry.add(MyInterfaceImpl.class, "ifaceProp", BarComponent.class);
        // Lookup using the interface type – getSuperclass() returns null, so no match
        Class<?> result = registry.findDefaultComponentType(MyInterface.class, "ifaceProp");
        assertNull(result);
    }

    /**
     * Empty property name registered
     */
    @Test
    void json_emptyPropertyName_registered() {
        registry.add(EmptyPropHost.class, "", EmptyComponent.class);
        Class<?> result = registry.findDefaultComponentType(EmptyPropHost.class, "");
        assertEquals(EmptyComponent.class, result);
    }

    /**
     * Whitespace property name is not trimmed
     */
    @Test
    void json_whitespacePropertyName_notTrimmed() {
        registry.add(WhitespaceHost.class, "spaced", BarComponent.class);
        // Lookup with surrounding spaces – should fail
        Class<?> result = registry.findDefaultComponentType(WhitespaceHost.class, "  spaced  ");
        assertNull(result);
    }

    /**
     * Unicode property name case‑insensitivity
     */
    @Test
    void json_unicodePropertyName_caseInsensitive() {
        registry.add(UnicodeHost.class, "münchen", MunichComponent.class);
        Class<?> result = registry.findDefaultComponentType(UnicodeHost.class, "MÜNCHEN");
        assertEquals(MunichComponent.class, result);
    }

    /**
     * Host class is java.lang.Object with registration
     */
    @Test
    void json_objectHost_registration() {
        registry.add(Object.class, "globalProp", GlobalComponent.class);
        Class<?> result = registry.findDefaultComponentType(Object.class, "globalProp");
        assertEquals(GlobalComponent.class, result);
    }

    /**
     * Both arguments null – propertyName NPE takes precedence
     */
    @Test
    void json_bothNull_propertyNameNPE() {
        assertThrows(NullPointerException.class, () -> registry.findDefaultComponentType(null, null));
    }
}
