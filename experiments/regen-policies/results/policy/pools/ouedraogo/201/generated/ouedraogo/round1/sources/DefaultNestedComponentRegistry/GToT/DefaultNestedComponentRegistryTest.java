package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* -------------------------------------------------------------
     * Helper component classes used only for testing the registry.
     * ------------------------------------------------------------- */
    public static class ComponentA {}
    public static class ComponentB {}
    public static class ComponentC {}

    /* -------------------------------------------------------------
     * Simple host classes to test inheritance handling.
     * ------------------------------------------------------------- */
    public static class BaseHost {}
    public static class SubHost extends BaseHost {}

    /* -------------------------------------------------------------
     * 1.  Public method list (extracted from the class under test)
     *
     *    void duplicate(DefaultNestedComponentRegistry other)
     *    void add(Class<?> hostClass, String propertyName, Class<?> componentClass)
     *    String findDefaultComponentTypeByTag(String tagName)
     *    Class<?> findDefaultComponentType(Class<?> hostClass, String propertyName)
     * ------------------------------------------------------------- */

    /* -------------------------------------------------------------
     * 2.  Basic test cases for each public method – “happy path”.
     * ------------------------------------------------------------- */

    @Test
    public void testAddAndFindByTag_HappyPath() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, "myTag", ComponentA.class);

        String canonicalName = registry.findDefaultComponentTypeByTag("myTag");
        assertEquals(ComponentA.class.getCanonicalName(), canonicalName);
    }

    @Test
    public void testFindByTag_NotFoundReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("nonExistingTag"));
    }

    @Test
    public void testFindDefaultComponentType_HappyPath() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, "prop", ComponentB.class);

        Class<?> result = registry.findDefaultComponentType(BaseHost.class, "prop");
        assertSame(ComponentB.class, result);
    }

    @Test
    public void testDuplicate_MergesEntries() {
        DefaultNestedComponentRegistry r1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry r2 = new DefaultNestedComponentRegistry();

        r1.add(BaseHost.class, "tag1", ComponentA.class);
        r2.add(SubHost.class, "tag2", ComponentB.class);

        r1.duplicate(r2);

        // entries from r1
        assertEquals(ComponentA.class.getCanonicalName(),
                r1.findDefaultComponentTypeByTag("tag1"));
        // entries from r2
        assertEquals(ComponentB.class.getCanonicalName(),
                r1.findDefaultComponentTypeByTag("tag2"));
    }

    /* -------------------------------------------------------------
     * 3.  Edge‑case & exception scenarios identified from the source.
     *
     *    • add(..) – null hostClass, null propertyName, null componentClass
     *    • duplicate(..) – null argument
     *    • findDefaultComponentType(..) – property name case‑insensitivity
     *    • findDefaultComponentTypeByTag(..) – tag lookup is case‑sensitive
     *    • inheritance handling for findDefaultComponentType(..)
     *    • duplicate overwriting existing mapping
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAdd_NullHostClass_ThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(null, "prop", ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAdd_NullPropertyName_ThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, null, ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAdd_NullComponentClass_ThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, "prop", null);
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicate_NullArgument_ThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.duplicate(null);
    }

    @Test
    public void testFindDefaultComponentType_PropertyNameIsCaseInsensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, "MyProp", ComponentC.class);

        // different case supplied to the lookup method
        Class<?> result = registry.findDefaultComponentType(BaseHost.class, "myprop");
        assertSame(ComponentC.class, result);
    }

    @Test
    public void testFindDefaultComponentTypeByTag_IsCaseSensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(BaseHost.class, "ExactCaseTag", ComponentA.class);

        // exact match works
        assertNotNull(registry.findDefaultComponentTypeByTag("ExactCaseTag"));

        // different case does NOT match (tag map stores the original case)
        assertNull(registry.findDefaultComponentTypeByTag("exactcasetag"));
    }

    @Test
    public void testFindDefaultComponentType_InheritanceLookup() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // Register for the base class
        registry.add(BaseHost.class, "inheritedProp", ComponentB.class);

        // Query using a subclass – should walk up the hierarchy and find the entry
        Class<?> found = registry.findDefaultComponentType(SubHost.class, "inheritedProp");
        assertSame(ComponentB.class, found);
    }

    @Test
    public void testDuplicate_OverridesExistingMapping() {
        DefaultNestedComponentRegistry original = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry other = new DefaultNestedComponentRegistry();

        original.add(BaseHost.class, "dupTag", ComponentA.class);
        other.add(BaseHost.class, "dupTag", ComponentB.class); // same host+property, different component

        original.duplicate(other);

        // The component from 'other' must have overwritten the original one
        String canonical = original.findDefaultComponentTypeByTag("dupTag");
        assertEquals(ComponentB.class.getCanonicalName(), canonical);
    }

    @Test
    public void testFindDefaultComponentType_NullHostClassReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // According to implementation, a null hostClass will cause a NullPointerException
        // when hostClass.getSuperclass() is called. We verify that this is indeed the case.
        try {
            registry.findDefaultComponentType(null, "any");
            fail("Expected NullPointerException when hostClass is null");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void testFindDefaultComponentType_NullPropertyNameThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        try {
            registry.findDefaultComponentType(BaseHost.class, null);
            fail("Expected NullPointerException for null propertyName");
        } catch (NullPointerException e) {
            // Expected because toLowerCase() is invoked on a null reference.
        }
    }

    @Test
    public void testFindDefaultComponentTypeByTag_NullTagReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag(null));
    }
}
