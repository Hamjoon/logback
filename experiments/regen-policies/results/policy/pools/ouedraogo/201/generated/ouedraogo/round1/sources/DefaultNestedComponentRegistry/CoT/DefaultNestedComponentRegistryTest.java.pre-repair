package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.spi.HostClassAndPropertyDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* -------------------------------------------------------------
     * Helper classes used as host classes and component classes in
     * the tests.  They are simple POJOs – the registry only cares
     * about their Class objects.
     * ------------------------------------------------------------- */
    static class ParentHost {}
    static class ChildHost extends ParentHost {}
    static class UnrelatedHost {}

    static class ComponentA {}
    static class ComponentB {}
    static class ComponentC {}

    /* -------------------------------------------------------------
     * 1.  PUBLIC METHOD SIGNATURES (extracted from the source)
     * ------------------------------------------------------------- */
    // public void duplicate(DefaultNestedComponentRegistry other)
    // public void add(Class<?> hostClass, String propertyName, Class<?> componentClass)
    // public String findDefaultComponentTypeByTag(String tagName)
    // public Class<?> findDefaultComponentType(Class<?> hostClass, String propertyName)

    /* -------------------------------------------------------------
     * 2.  BASIC FUNCTIONALITY TESTS
     * ------------------------------------------------------------- */

    @Test
    public void testAddAndFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(ParentHost.class, "myTag", ComponentA.class);

        // tag lookup should be case‑sensitive and return the canonical name
        String canonicalName = registry.findDefaultComponentTypeByTag("myTag");
        assertEquals(ComponentA.class.getCanonicalName(), canonicalName);
    }

    @Test
    public void testFindDefaultComponentType_CaseInsensitivePropertyName() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(ParentHost.class, "SomeProp", ComponentA.class);

        // property name lookup should be case‑insensitive
        Class<?> found = registry.findDefaultComponentType(ParentHost.class, "someprop");
        assertEquals(ComponentA.class, found);
    }

    @Test
    public void testFindDefaultComponentType_InheritanceLookup() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(ParentHost.class, "prop", ComponentA.class);

        // ChildHost does not have its own mapping, should inherit from ParentHost
        Class<?> found = registry.findDefaultComponentType(ChildHost.class, "PROP");
        assertEquals(ComponentA.class, found);
    }

    @Test
    public void testFindDefaultComponentType_NotFoundReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        Class<?> found = registry.findDefaultComponentType(UnrelatedHost.class, "nonexistent");
        assertNull(found);
    }

    @Test
    public void testFindDefaultComponentTypeByTag_NotFoundReturnsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        String result = registry.findDefaultComponentTypeByTag("unknownTag");
        assertNull(result);
    }

    @Test
    public void testDuplicate_MergesMaps() {
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        reg1.add(ParentHost.class, "tag1", ComponentA.class);
        reg1.add(ChildHost.class, "tag2", ComponentB.class);

        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();
        reg2.add(UnrelatedHost.class, "tag3", ComponentC.class);
        // overlapping key – should overwrite the entry from reg1 after duplicate()
        reg2.add(ParentHost.class, "tag1", ComponentB.class);

        reg1.duplicate(reg2);

        // original entries that are not overridden must still be present
        assertEquals(ComponentB.class.getCanonicalName(),
                reg1.findDefaultComponentTypeByTag("tag3"));
        // overridden entry must reflect the value from reg2
        assertEquals(ComponentB.class.getCanonicalName(),
                reg1.findDefaultComponentTypeByTag("tag1"));
        // entry that existed only in reg1 must remain unchanged
        assertEquals(ComponentB.class.getCanonicalName(),
                reg1.findDefaultComponentTypeByTag("tag2"));
    }

    /* -------------------------------------------------------------
     * 3.  EDGE‑CASE & EXCEPTION HANDLING TESTS
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testAdd_NullHostClassThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // hostClass is null – HostClassAndPropertyDouble constructor will NPE on .hashCode() usage
        registry.add(null, "prop", ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAdd_NullPropertyNameThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // propertyName is null – toLowerCase() call will NPE
        registry.add(ParentHost.class, null, ComponentA.class);
    }

    @Test(expected = NullPointerException.class)
    public void testAdd_NullComponentClassThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // componentClass is null – it will be stored as null, but retrieval works;
        // however, the map itself accepts null values, so no NPE here.
        // To provoke NPE we rely on later usage: findDefaultComponentTypeByTag will
        // attempt to call getCanonicalName() on a null value.
        registry.add(ParentHost.class, "prop", null);
        registry.findDefaultComponentTypeByTag("prop"); // should NPE because defaultClass is null
    }

    @Test(expected = NullPointerException.class)
    public void testFindDefaultComponentType_NullHostClassThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.findDefaultComponentType(null, "any");
    }

    @Test(expected = NullPointerException.class)
    public void testFindDefaultComponentType_NullPropertyNameThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.findDefaultComponentType(ParentHost.class, null);
    }

    @Test(expected = NullPointerException.class)
    public void testFindDefaultComponentTypeByTag_NullTagThrowsNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.findDefaultComponentTypeByTag(null);
    }

    @Test
    public void testDuplicate_WithEmptyOtherDoesNotAlterOriginal() {
        DefaultNestedComponentRegistry original = new DefaultNestedComponentRegistry();
        original.add(ParentHost.class, "tagX", ComponentA.class);

        DefaultNestedComponentRegistry empty = new DefaultNestedComponentRegistry();
        original.duplicate(empty);

        assertEquals(ComponentA.class.getCanonicalName(),
                original.findDefaultComponentTypeByTag("tagX"));
    }

    @Test
    public void testDuplicate_OverwritesExistingEntries() {
        DefaultNestedComponentRegistry src = new DefaultNestedComponentRegistry();
        src.add(ParentHost.class, "commonTag", ComponentA.class);

        DefaultNestedComponentRegistry dst = new DefaultNestedComponentRegistry();
        dst.add(ParentHost.class, "commonTag", ComponentB.class); // same key, different component

        dst.duplicate(src); // src should win

        assertEquals(ComponentA.class.getCanonicalName(),
                dst.findDefaultComponentTypeByTag("commonTag"));
    }

    /* -------------------------------------------------------------
     * 4.  VERIFICATION OF INTERNAL KEY CASE HANDLING
     * ------------------------------------------------------------- */
    @Test
    public void testTagMapIsCaseSensitiveWhilePropertyMapIsCaseInsensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(ParentHost.class, "MiXeDCase", ComponentA.class);

        // tag lookup respects original case
        assertEquals(ComponentA.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("MiXeDCase"));
        assertNull(registry.findDefaultComponentTypeByTag("mixedcase"));

        // property lookup is case‑insensitive
        assertEquals(ComponentA.class,
                registry.findDefaultComponentType(ParentHost.class, "mixedcase"));
    }
}
