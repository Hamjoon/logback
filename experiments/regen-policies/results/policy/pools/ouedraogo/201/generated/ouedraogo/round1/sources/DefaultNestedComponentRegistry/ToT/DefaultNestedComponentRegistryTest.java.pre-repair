package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* -------------------------------------------------------------
     * Helper host classes used in the tests
     * ------------------------------------------------------------- */
    public static class BaseHost {}
    public static class SubHost extends BaseHost {}
    public static class UnrelatedHost {}

    public static class ComponentA {}
    public static class ComponentB {}
    public static class ComponentC {}

    /* -------------------------------------------------------------
     * 1. Test the basic add() / findDefaultComponentTypeByTag() contract.
     * ------------------------------------------------------------- */
    @Test
    public void testAddAndFindByTag_CaseSensitiveTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // add a mapping using a mixed‑case tag name
        registry.add(BaseHost.class, "MyTag", ComponentA.class);

        // exact tag should be found
        String canonical = registry.findDefaultComponentTypeByTag("MyTag");
        assertEquals(ComponentA.class.getCanonicalName(), canonical);

        // tag lookup is case‑sensitive – different case yields null
        assertNull(registry.findDefaultComponentTypeByTag("mytag"));
        assertNull(registry.findDefaultComponentTypeByTag("MYTAG"));
    }

    /* -------------------------------------------------------------
     * 2. Test that add() overwrites an existing entry for the same
     *    host class + property (property name is stored lower‑cased).
     * ------------------------------------------------------------- */
    @Test
    public void testAdd_OverwriteExistingEntry() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "prop", ComponentA.class);
        // Overwrite with a different component class
        registry.add(BaseHost.class, "PROP", ComponentB.class);

        // The tag map uses the original case, so both tags exist separately
        assertEquals(ComponentA.class.getCanonicalName(),
                     registry.findDefaultComponentTypeByTag("prop"));
        assertEquals(ComponentB.class.getCanonicalName(),
                     registry.findDefaultComponentTypeByTag("PROP"));

        // The property‑based lookup should return the *last* added class
        Class<?> found = registry.findDefaultComponentType(BaseHost.class, "PrOp");
        assertEquals(ComponentB.class, found);
    }

    /* -------------------------------------------------------------
     * 3. Test findDefaultComponentType() – case‑insensitivity of property
     *    name and inheritance handling.
     * ------------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_InheritanceAndCaseInsensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register for BaseHost, property name "myProp"
        registry.add(BaseHost.class, "myProp", ComponentA.class);

        // Lookup from SubHost (inherits BaseHost) using different case
        Class<?> result = registry.findDefaultComponentType(SubHost.class, "MYPROP");
        assertEquals(ComponentA.class, result);

        // Lookup from UnrelatedHost should return null
        assertNull(registry.findDefaultComponentType(UnrelatedHost.class, "myProp"));
    }

    /* -------------------------------------------------------------
     * 4. Test duplicate() – merging two registries and overwriting semantics.
     * ------------------------------------------------------------- */
    @Test
    public void testDuplicate_MergeAndOverwrite() {
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        // reg1 has two entries
        reg1.add(BaseHost.class, "alpha", ComponentA.class);
        reg1.add(SubHost.class,  "beta",  ComponentB.class);

        // reg2 has one overlapping entry (same host+property) and one new entry
        reg2.add(BaseHost.class, "alpha", ComponentC.class); // should overwrite
        reg2.add(UnrelatedHost.class, "gamma", ComponentB.class);

        // Perform duplication: reg1 absorbs reg2's content
        reg1.duplicate(reg2);

        // Overwritten entry: should now point to ComponentC
        assertEquals(ComponentC.class.getCanonicalName(),
                     reg1.findDefaultComponentTypeByTag("alpha"));
        assertEquals(ComponentC.class,
                     reg1.findDefaultComponentType(BaseHost.class, "ALPHA"));

        // Existing non‑overlapping entry from reg1 must still be present
        assertEquals(ComponentB.class.getCanonicalName(),
                     reg1.findDefaultComponentTypeByTag("beta"));
        assertEquals(ComponentB.class,
                     reg1.findDefaultComponentType(SubHost.class, "beta"));

        // New entry from reg2 must be present
        assertEquals(ComponentB.class.getCanonicalName(),
                     reg1.findDefaultComponentTypeByTag("gamma"));
        assertEquals(ComponentB.class,
                     reg1.findDefaultComponentType(UnrelatedHost.class, "gamma"));
    }

    /* -------------------------------------------------------------
     * 5. Edge case: findDefaultComponentType when no mapping exists.
     * ------------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_NoMappingReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // No entries have been added yet
        assertNull(registry.findDefaultComponentType(BaseHost.class, "nothing"));
        assertNull(registry.findDefaultComponentTypeByTag("nothing"));
    }

    /* -------------------------------------------------------------
     * 6. Verify that internal one‑shot lookup works via public API.
     *    (Indirect test – ensures that lower‑casing is applied only once.)
     * ------------------------------------------------------------- */
    @Test
    public void testOneShotFind_NotExposedButBehaviourChecked() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Add mapping with lower‑cased property name internally
        registry.add(BaseHost.class, "Prop", ComponentA.class);

        // Direct call to findDefaultComponentType will lower‑case again,
        // but the registry should still locate the class.
        Class<?> found = registry.findDefaultComponentType(BaseHost.class, "pRoP");
        assertEquals(ComponentA.class, found);
    }
}
