package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive tests for {@link DefaultNestedComponentRegistry}.
 */
public class DefaultNestedComponentRegistryTest {

    /* -------------------------------------------------------------
     * Dummy host and component classes used throughout the tests.
     * ------------------------------------------------------------- */
    static class BaseHost {}
    static class DerivedHost extends BaseHost {}
    static class AnotherHost {}

    static class ComponentA {}
    static class ComponentB {}

    /* -------------------------------------------------------------
     * Helper method to create a fresh registry and populate it.
     * ------------------------------------------------------------- */
    private DefaultNestedComponentRegistry createRegistry() {
        return new DefaultNestedComponentRegistry();
    }

    @Test
    public void testAddAndFindByTag_CaseSensitive() {
        DefaultNestedComponentRegistry registry = createRegistry();
        registry.add(BaseHost.class, "myProp", ComponentA.class);

        // Exact tag should be found
        String canonicalName = registry.findDefaultComponentTypeByTag("myProp");
        assertEquals(ComponentA.class.getCanonicalName(), canonicalName);

        // Different case should NOT be found (tag map is case‑sensitive)
        assertNull(registry.findDefaultComponentTypeByTag("MYPROP"));
        assertNull(registry.findDefaultComponentTypeByTag("MyProp"));
    }

    @Test
    public void testFindDefaultComponentType_PropertyNameCaseInsensitive() {
        DefaultNestedComponentRegistry registry = createRegistry();
        registry.add(BaseHost.class, "myProp", ComponentA.class);

        // Various casings of the property name must resolve to the same component
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "myProp"));
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "MYPROP"));
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "MyPrOp"));
    }

    @Test
    public void testFindDefaultComponentType_InheritanceLookup() {
        DefaultNestedComponentRegistry registry = createRegistry();
        registry.add(BaseHost.class, "sharedProp", ComponentA.class);

        // DerivedHost inherits mapping from BaseHost
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(DerivedHost.class, "sharedProp"));

        // Add a more specific mapping for DerivedHost
        registry.add(DerivedHost.class, "sharedProp", ComponentB.class);

        // Now DerivedHost should resolve to its own component
        assertEquals(ComponentB.class,
                registry.findDefaultComponentType(DerivedHost.class, "sharedProp"));

        // BaseHost mapping stays unchanged
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "sharedProp"));
    }

    @Test
    public void testFindDefaultComponentType_NoMatchReturnsNull() {
        DefaultNestedComponentRegistry registry = createRegistry();

        // No entries at all
        assertNull(registry.findDefaultComponentType(BaseHost.class, "unknownProp"));
        assertNull(registry.findDefaultComponentType(AnotherHost.class, "anyProp"));

        // Add an entry for a different host
        registry.add(BaseHost.class, "prop", ComponentA.class);
        assertNull(registry.findDefaultComponentType(AnotherHost.class, "prop"));
    }

    @Test
    public void testDuplicateCopiesAllMappings() {
        DefaultNestedComponentRegistry source = createRegistry();
        DefaultNestedComponentRegistry target = createRegistry();

        // Populate source with two different kinds of entries
        source.add(BaseHost.class, "baseTag", ComponentA.class);
        source.add(DerivedHost.class, "derivedTag", ComponentB.class);

        // Populate target with its own entry to ensure it is retained after duplication
        target.add(AnotherHost.class, "otherTag", ComponentA.class);

        // Perform duplication
        target.duplicate(source);

        // Verify that all tag‑based lookups are present
        assertEquals(ComponentA.class.getCanonicalName(),
                target.findDefaultComponentTypeByTag("baseTag"));
        assertEquals(ComponentB.class.getCanonicalName(),
                target.findDefaultComponentTypeByTag("derivedTag"));
        assertEquals(ComponentA.class.getCanonicalName(),
                target.findDefaultComponentTypeByTag("otherTag")); // original entry

        // Verify host/property lookups
        assertEquals(ComponentA.class,
                target.findDefaultComponentType(BaseHost.class, "baseTag"));
        assertEquals(ComponentB.class,
                target.findDefaultComponentType(DerivedHost.class, "derivedTag"));
        assertEquals(ComponentA.class,
                target.findDefaultComponentType(AnotherHost.class, "otherTag"));
    }

    @Test
    public void testAddDoesNotAffectExistingMappingsWhenPropertyNamesDifferOnlyByCase() {
        DefaultNestedComponentRegistry registry = createRegistry();

        // First add with lower case property name
        registry.add(BaseHost.class, "prop", ComponentA.class);
        // Second add with upper case property name – this should overwrite the tag map entry
        // because the tag map uses the original string as key.
        registry.add(BaseHost.class, "PROP", ComponentB.class);

        // Tag lookup respects the exact case used in the last add
        assertEquals(ComponentB.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("PROP"));
        // The original lower‑case tag is no longer present
        assertNull(registry.findDefaultComponentTypeByTag("prop"));

        // Property lookup is case‑insensitive, the most recent mapping wins
        assertEquals(ComponentB.class,
                registry.findDefaultComponentType(BaseHost.class, "prop"));
    }

    @Test
    public void testInternalOneShotFindViaPublicMethod() {
        DefaultNestedComponentRegistry registry = createRegistry();

        // Directly add a mapping
        registry.add(BaseHost.class, "uniqueProp", ComponentA.class);

        // The public findDefaultComponentType method traverses the class hierarchy,
        // but for the exact host class it should delegate to the private oneShotFind.
        Class<?> result = registry.findDefaultComponentType(BaseHost.class, "uniqueProp");
        assertEquals(ComponentA.class, result);
    }

    @Test
    public void testFindDefaultComponentTypeByTag_ReturnsCanonicalName() {
        DefaultNestedComponentRegistry registry = createRegistry();
        registry.add(BaseHost.class, "testTag", ComponentA.class);

        String canonical = registry.findDefaultComponentTypeByTag("testTag");
        assertThat(canonical, Matchers.equalTo(ComponentA.class.getCanonicalName()));
    }

    @Test
    public void testDuplicateDoesNotShareInternalMapsBetweenInstances() {
        DefaultNestedComponentRegistry original = createRegistry();
        original.add(BaseHost.class, "origTag", ComponentA.class);

        DefaultNestedComponentRegistry copy = createRegistry();
        copy.duplicate(original);

        // Mutate the original after duplication
        original.add(BaseHost.class, "newTag", ComponentB.class);

        // The copy must NOT see the new entry
        assertNull(copy.findDefaultComponentTypeByTag("newTag"));
        // The original should see both entries
        assertEquals(ComponentB.class.getCanonicalName(),
                original.findDefaultComponentTypeByTag("newTag"));
    }
}
