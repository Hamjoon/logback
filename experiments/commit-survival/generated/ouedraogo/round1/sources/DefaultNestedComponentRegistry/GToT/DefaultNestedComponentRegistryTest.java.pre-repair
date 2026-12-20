package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* -----------------------------------------------------------
     * Helper classes used only for testing
     * ----------------------------------------------------------- */
    static class SuperHost {}
    static class SubHost extends SuperHost {}
    static class ComponentA {}
    static class ComponentB {}

    /* -----------------------------------------------------------
     * 1. Test add() – normal usage
     * ----------------------------------------------------------- */
    @Test
    public void testAddAndFindByTag_Normal() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SubHost.class, "myProp", ComponentA.class);

        // tag lookup is case‑sensitive (stored as given)
        assertEquals(ComponentA.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("myProp"));

        // tag not present -> null
        assertNull(registry.findDefaultComponentTypeByTag("unknownTag"));
    }

    /* -----------------------------------------------------------
     * 2. Test add() – property name case‑insensitivity for class lookup
     * ----------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_CaseInsensitiveProperty() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SubHost.class, "MyProp", ComponentA.class);

        // request with different case – should still find ComponentA
        Class<?> found = registry.findDefaultComponentType(SubHost.class, "myprop");
        assertSame(ComponentA.class, found);

        // request with upper case – also works
        found = registry.findDefaultComponentType(SubHost.class, "MYPROP");
        assertSame(ComponentA.class, found);
    }

    /* -----------------------------------------------------------
     * 3. Test findDefaultComponentType() – inheritance handling
     * ----------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_Inheritance() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // register mapping for the superclass only
        registry.add(SuperHost.class, "prop", ComponentB.class);

        // lookup from subclass should climb the hierarchy and find ComponentB
        Class<?> found = registry.findDefaultComponentType(SubHost.class, "prop");
        assertSame(ComponentB.class, found);
    }

    /* -----------------------------------------------------------
     * 4. Test findDefaultComponentType() – no match returns null
     * ----------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_NoMatch() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // No registrations at all
        assertNull(registry.findDefaultComponentType(SubHost.class, "anyProp"));
    }

    /* -----------------------------------------------------------
     * 5. Test duplicate() – merging two registries
     * ----------------------------------------------------------- */
    @Test
    public void testDuplicate_MergesMaps() {
        DefaultNestedComponentRegistry r1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry r2 = new DefaultNestedComponentRegistry();

        r1.add(SuperHost.class, "prop1", ComponentA.class);
        r2.add(SubHost.class, "prop2", ComponentB.class);

        // before duplicate, r1 does not know about prop2
        assertNull(r1.findDefaultComponentTypeByTag("prop2"));
        assertNull(r1.findDefaultComponentType(SubHost.class, "prop2"));

        // duplicate r2 into r1
        r1.duplicate(r2);

        // now r1 should see both entries
        assertEquals(ComponentA.class.getCanonicalName(),
                r1.findDefaultComponentTypeByTag("prop1"));
        assertEquals(ComponentB.class.getCanonicalName(),
                r1.findDefaultComponentTypeByTag("prop2"));

        // class lookup via host/property also works for the newly merged entry
        assertSame(ComponentB.class,
                r1.findDefaultComponentType(SubHost.class, "prop2"));
    }

    /* -----------------------------------------------------------
     * 6. Test duplicate() – overriding existing keys
     * ----------------------------------------------------------- */
    @Test
    public void testDuplicate_OverridesExisting() {
        DefaultNestedComponentRegistry r1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry r2 = new DefaultNestedComponentRegistry();

        r1.add(SuperHost.class, "prop", ComponentA.class);
        r2.add(SuperHost.class, "prop", ComponentB.class); // same key, different component

        // before duplicate r1 maps to ComponentA
        assertSame(ComponentA.class,
                r1.findDefaultComponentType(SuperHost.class, "prop"));

        // after duplicate, r1 should have ComponentB (putAll overrides)
        r1.duplicate(r2);
        assertSame(ComponentB.class,
                r1.findDefaultComponentType(SuperHost.class, "prop"));
    }

    /* -----------------------------------------------------------
     * 7. Edge case – add() with null arguments should throw NPE
     * ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAdd_NullHostClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(null, "prop", ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAdd_NullPropertyName() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SuperHost.class, null, ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAdd_NullComponentClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // The constructor of HostClassAndPropertyDouble will succeed,
        // but the map will store a null value – this is allowed.
        // However, the method later calls propertyName.toLowerCase(),
        // which would have already thrown NPE if propertyName were null.
        // To test null component handling we simply verify that the map
        // accepts the null value and that lookup returns null.
        registry.add(SuperHost.class, "prop", null);
        assertNull(registry.findDefaultComponentType(SuperHost.class, "prop"));
    }

    /* -----------------------------------------------------------
     * 8. Edge case – findDefaultComponentTypeByTag with null argument
     * ----------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentTypeByTag_NullTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // Map#get with null key returns null (HashMap permits null keys)
        assertNull(registry.findDefaultComponentTypeByTag(null));
    }

    /* -----------------------------------------------------------
     * 9. Edge case – findDefaultComponentType with null hostClass
     * ----------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_NullHostClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // Should simply return null because while loop never executes
        assertNull(registry.findDefaultComponentType(null, "any"));
    }

    /* -----------------------------------------------------------
     * 10. Edge case – findDefaultComponentType with null propertyName
     * ----------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testFindDefaultComponentType_NullPropertyName() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.findDefaultComponentType(SuperHost.class, null);
    }

    /* -----------------------------------------------------------
     * 11. Verify that the internal key uses lower‑cased property names
     * ----------------------------------------------------------- */
    @Test
    public void testInternalKeyIsLowerCased() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(SuperHost.class, "MiXeDCaSe", ComponentA.class);

        // Direct tag lookup is case‑sensitive and uses the original string,
        // so "MiXeDCaSe" works, but "mixedcase" does not.
        assertEquals(ComponentA.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("MiXeDCaSe"));
        assertNull(registry.findDefaultComponentTypeByTag("mixedcase"));

        // Host/property lookup is case‑insensitive, therefore both work.
        assertSame(ComponentA.class,
                registry.findDefaultComponentType(SuperHost.class, "MiXeDCaSe"));
        assertSame(ComponentA.class,
                registry.findDefaultComponentType(SuperHost.class, "mixedcase"));
    }
}
