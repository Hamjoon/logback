package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes used only for testing                                 */
    /* --------------------------------------------------------------------- */
    static class HostA {}
    static class HostB extends HostA {}
    static class ComponentX {}
    static class ComponentY {}

    /* --------------------------------------------------------------------- */
    /* 1. Basic add() + findDefaultComponentTypeByTag() behavior              */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAddAndFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "myTag", ComponentX.class);

        // tag lookup is case‑sensitive and should return canonical name
        String canonical = registry.findDefaultComponentTypeByTag("myTag");
        assertEquals(ComponentX.class.getCanonicalName(), canonical);

        // unknown tag returns null
        assertNull(registry.findDefaultComponentTypeByTag("unknownTag"));
    }

    /* --------------------------------------------------------------------- */
    /* 2. add() stores property name case‑insensitively for host/property    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAddAndFindByHostAndProperty_CaseInsensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "MyProp", ComponentX.class);

        // lookup with different case should succeed
        Class<?> found = registry.findDefaultComponentType(HostA.class, "myprop");
        assertSame(ComponentX.class, found);

        // lookup with original mixed case also succeeds
        assertSame(ComponentX.class, registry.findDefaultComponentType(HostA.class, "MyProp"));
    }

    /* --------------------------------------------------------------------- */
    /* 3. findDefaultComponentType() traverses class hierarchy                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_Inheritance() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // Register component for the superclass
        registry.add(HostA.class, "prop", ComponentX.class);

        // Child class should inherit the mapping
        Class<?> found = registry.findDefaultComponentType(HostB.class, "prop");
        assertSame(ComponentX.class, found);
    }

    /* --------------------------------------------------------------------- */
    /* 4. Duplicate registry merges both maps correctly                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDuplicateMergesMaps() {
        DefaultNestedComponentRegistry first = new DefaultNestedComponentRegistry();
        first.add(HostA.class, "firstTag", ComponentX.class);

        DefaultNestedComponentRegistry second = new DefaultNestedComponentRegistry();
        second.add(HostB.class, "secondTag", ComponentY.class);

        // Merge second into first
        first.duplicate(second);

        // Verify entries from both registries are present
        assertEquals(ComponentX.class.getCanonicalName(),
                first.findDefaultComponentTypeByTag("firstTag"));
        assertEquals(ComponentY.class.getCanonicalName(),
                first.findDefaultComponentTypeByTag("secondTag"));

        // Also verify host/property lookup works for both
        assertSame(ComponentX.class, first.findDefaultComponentType(HostA.class, "firstTag"));
        assertSame(ComponentY.class, first.findDefaultComponentType(HostB.class, "secondTag"));
    }

    /* --------------------------------------------------------------------- */
    /* 5. Edge case: duplicate(null) should throw NPE                         */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.duplicate(null); // should NPE because other.defaultComponentMap is accessed
    }

    /* --------------------------------------------------------------------- */
    /* 6. Edge case: add() with null hostClass should throw NPE               */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddWithNullHostClassThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(null, "prop", ComponentX.class);
    }

    /* --------------------------------------------------------------------- */
    /* 7. Edge case: add() with null componentClass should throw NPE         */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddWithNullComponentClassThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "prop", null);
    }

    /* --------------------------------------------------------------------- */
    /* 8. Edge case: add() with null propertyName should throw NPE            */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testAddWithNullPropertyNameThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, null, ComponentX.class);
    }

    /* --------------------------------------------------------------------- */
    /* 9. Ensure that findDefaultComponentType returns null when nothing      */
    /*    matches for both direct and inherited lookups                        */
    /* --------------------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_NotFound() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // No entries at all
        assertNull(registry.findDefaultComponentType(HostA.class, "missing"));
        assertNull(registry.findDefaultComponentTypeByTag("missingTag"));
    }

    /* --------------------------------------------------------------------- */
    /* 10. Verify that tag lookup is case‑sensitive (as per implementation)  */
    /* --------------------------------------------------------------------- */
    @Test
    public void testTagLookupCaseSensitivity() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "CaseTag", ComponentX.class);

        // Exact case works
        assertEquals(ComponentX.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("CaseTag"));

        // Different case does NOT work
        assertNull(registry.findDefaultComponentTypeByTag("casetag"));
    }

    /* --------------------------------------------------------------------- */
    /* 11. Verify that internal oneShotFind is exercised via public methods   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testOneShotFindIndirectly() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostA.class, "prop", ComponentX.class);

        // Direct host/property lookup uses oneShotFind internally
        Class<?> result = registry.findDefaultComponentType(HostA.class, "prop");
        assertSame(ComponentX.class, result);
    }
}
