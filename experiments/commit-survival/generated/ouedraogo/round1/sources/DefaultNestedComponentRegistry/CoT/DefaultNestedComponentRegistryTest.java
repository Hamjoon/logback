package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* -------------------------------------------------------------
     * Helper component classes used as values in the registry
     * ------------------------------------------------------------- */
    public static class ComponentA {}
    public static class ComponentB {}

    /* -------------------------------------------------------------
     * Helper host classes used as keys in the registry
     * ------------------------------------------------------------- */
    public static class BaseHost {}
    public static class SubHost extends BaseHost {}

    /* -------------------------------------------------------------
     * 1. Public method signatures (extracted from the SUT)
     * -------------------------------------------------------------
     * public void duplicate(DefaultNestedComponentRegistry other)
     * public void add(Class<?> hostClass, String propertyName, Class<?> componentClass)
     * public String findDefaultComponentTypeByTag(String tagName)
     * public Class<?> findDefaultComponentType(Class<?> hostClass, String propertyName)
     */

    /* -------------------------------------------------------------
     * 2. Basic functional tests for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testAddAndFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "myTag", ComponentA.class);

        // tag lookup is case‑sensitive and returns the canonical name
        String canonicalName = ComponentA.class.getCanonicalName();
        assertEquals(canonicalName, registry.findDefaultComponentTypeByTag("myTag"));
        assertNull(registry.findDefaultComponentTypeByTag("MYTAG")); // different case → not found
    }

    @Test
    public void testFindDefaultComponentTypeByTagReturnsNullWhenMissing() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("nonexistent"));
        assertNull(registry.findDefaultComponentTypeByTag(null));
    }

    @Test
    public void testFindDefaultComponentTypeWithExactMatch() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "propName", ComponentA.class);

        // property name lookup is case‑insensitive
        assertEquals(ComponentA.class, registry.findDefaultComponentType(BaseHost.class, "propName"));
        assertEquals(ComponentA.class, registry.findDefaultComponentType(BaseHost.class, "PROPname"));
    }

    @Test
    public void testFindDefaultComponentTypeThroughSuperclass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register for BaseHost, not for SubHost directly
        registry.add(BaseHost.class, "sharedProp", ComponentB.class);

        // SubHost should inherit the mapping via the superclass traversal
        assertEquals(ComponentB.class, registry.findDefaultComponentType(SubHost.class, "sharedProp"));
        // case‑insensitivity check
        assertEquals(ComponentB.class, registry.findDefaultComponentType(SubHost.class, "SHAREDPROP"));
    }

    @Test
    public void testFindDefaultComponentTypeReturnsNullWhenAbsent() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // No registration at all
        assertNull(registry.findDefaultComponentType(BaseHost.class, "unknown"));
        // Even with a superclass chain present but no matching property
        assertNull(registry.findDefaultComponentType(SubHost.class, "unknown"));
    }

    @Test
    public void testDuplicateCopiesEntries() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        source.add(BaseHost.class, "tag1", ComponentA.class);
        source.add(SubHost.class, "tag2", ComponentB.class);

        DefaultNestedComponentRegistry target = new DefaultNestedComponentRegistry();
        target.duplicate(source);

        // Verify that both tag‑lookups are present in the target
        assertEquals(ComponentA.class.getCanonicalName(), target.findDefaultComponentTypeByTag("tag1"));
        assertEquals(ComponentB.class.getCanonicalName(), target.findDefaultComponentTypeByTag("tag2"));

        // Verify class‑lookup works as well
        assertEquals(ComponentA.class, target.findDefaultComponentType(BaseHost.class, "tag1"));
        assertEquals(ComponentB.class, target.findDefaultComponentType(SubHost.class, "tag2"));
    }

    @Test
    public void testDuplicateDoesNotShareInternalMaps() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        source.add(BaseHost.class, "alpha", ComponentA.class);

        DefaultNestedComponentRegistry target = new DefaultNestedComponentRegistry();
        target.duplicate(source);

        // Mutate source after duplication
        source.add(BaseHost.class, "beta", ComponentB.class);

        // Target must remain unchanged (i.e., not see "beta")
        assertNull(target.findDefaultComponentTypeByTag("beta"));
        assertEquals(ComponentA.class.getCanonicalName(), target.findDefaultComponentTypeByTag("alpha"));
    }

    /* -------------------------------------------------------------
     * 3. Edge‑case and exception handling tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAddThrowsNPEWhenHostClassIsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // HostClassAndPropertyDouble will receive a null hostClass → NPE in its hashCode/equals
        registry.add(null, "prop", ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAddThrowsNPEWhenPropertyNameIsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // propertyName.toLowerCase() will throw NPE
        registry.add(BaseHost.class, null, ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAddThrowsNPEWhenComponentClassIsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // Storing a null value is allowed by HashMap, but the subsequent lookup may
        // cause NPE when accessing getCanonicalName – however the contract of add()
        // does not forbid it. We assert the expected NPE to document intended usage.
        registry.add(BaseHost.class, "prop", null);
        // Trigger a lookup that assumes non‑null component class
        registry.findDefaultComponentTypeByTag("prop");
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateThrowsNPEWhenOtherIsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.duplicate(null);
    }

    @Test
    public void testFindDefaultComponentTypeHandlesNullHostClassGracefully() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Passing null hostClass should immediately return null (no NPE)
        assertNull(registry.findDefaultComponentType(null, "anyProp"));
    }

    @Test
    public void testFindDefaultComponentTypeHandlesNullPropertyNameGracefully() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Null propertyName leads to NPE when calling toLowerCase()
        try {
            registry.findDefaultComponentType(BaseHost.class, null);
            fail("Expected NullPointerException due to null propertyName");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testFindDefaultComponentTypeByTagIsCaseSensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, "ExactTag", ComponentA.class);

        // Exact case works
        assertEquals(ComponentA.class.getCanonicalName(), registry.findDefaultComponentTypeByTag("ExactTag"));
        // Different case does NOT work
        assertNull(registry.findDefaultComponentTypeByTag("exacttag"));
    }

    @Test
    public void testAddOverridesExistingEntryForSameHostAndProperty() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "dupProp", ComponentA.class);
        // Override with a different component class
        registry.add(BaseHost.class, "dupProp", ComponentB.class);

        // The later registration should win
        assertEquals(ComponentB.class, registry.findDefaultComponentType(BaseHost.class, "dupProp"));
        // Tag map also reflects the last component
        assertEquals(ComponentB.class.getCanonicalName(), registry.findDefaultComponentTypeByTag("dupProp"));
    }

    @Test
    public void testTagMapIsIndependentOfPropertyNameCasing() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Add with mixed case tag
        registry.add(BaseHost.class, "MiXeDCaSe", ComponentA.class);

        // Tag lookup is case‑sensitive, must use the exact case used in add()
        assertEquals(ComponentA.class.getCanonicalName(), registry.findDefaultComponentTypeByTag("MiXeDCaSe"));
        assertNull(registry.findDefaultComponentTypeByTag("mixedcase"));
    }

    @Test
    public void testFindDefaultComponentTypeSearchesSuperClassesOnly() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register for Object class (top of hierarchy)
        registry.add(Object.class, "objectProp", ComponentA.class);

        // Any subclass should find this mapping
        assertEquals(ComponentA.class, registry.findDefaultComponentType(SubHost.class, "objectProp"));
        // Verify that the search stops correctly when a mapping is found
        registry.add(BaseHost.class, "objectProp", ComponentB.class);
        // SubHost should now resolve to BaseHost's entry (more specific than Object)
        assertEquals(ComponentB.class, registry.findDefaultComponentType(SubHost.class, "objectProp"));
    }
}
