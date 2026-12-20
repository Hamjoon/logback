package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* --------------------------------------------------------------
     * Helper classes used as host and component types in the tests.
     * -------------------------------------------------------------- */
    static class HostBase {}
    static class HostSub extends HostBase {}
    static class HostOther {}

    static class ComponentOne {}
    static class ComponentTwo {}
    static class ComponentThree {}

    /* --------------------------------------------------------------
     * 1.  Simple add + find by tag (canonical name) and missing tag.
     * -------------------------------------------------------------- */
    @Test
    public void addAndFindByTag_ShouldReturnCanonicalNameOrNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // add a mapping
        registry.add(HostBase.class, "myTag", ComponentOne.class);

        // positive lookup – canonical name must match
        String canonical = registry.findDefaultComponentTypeByTag("myTag");
        assertNotNull(canonical);
        assertEquals(ComponentOne.class.getCanonicalName(), canonical);

        // negative lookup – unknown tag returns null
        assertNull(registry.findDefaultComponentTypeByTag("unknownTag"));
    }

    /* --------------------------------------------------------------
     * 2.  Property name handling is case‑insensitive for host/property look‑up.
     * -------------------------------------------------------------- */
    @Test
    public void addIsCaseInsensitiveAndFindByHostAndProperty_ShouldIgnoreCase() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // property name recorded in lower case inside the registry
        registry.add(HostBase.class, "SomeProperty", ComponentTwo.class);

        // look‑up using different case variations
        assertEquals(ComponentTwo.class,
                registry.findDefaultComponentType(HostBase.class, "someproperty"));
        assertEquals(ComponentTwo.class,
                registry.findDefaultComponentType(HostBase.class, "SOMEPROPERTY"));
        assertEquals(ComponentTwo.class,
                registry.findDefaultComponentType(HostBase.class, "SoMePrOpErTy"));
    }

    /* --------------------------------------------------------------
     * 3.  Inheritance – a component registered for a superclass is found
     *     when searching with a subclass.
     * -------------------------------------------------------------- */
    @Test
    public void findDefaultComponentType_ShouldSearchSuperclassChain() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // register for the base class
        registry.add(HostBase.class, "prop", ComponentOne.class);

        // lookup with a subclass – should resolve to the base mapping
        assertEquals(ComponentOne.class,
                registry.findDefaultComponentType(HostSub.class, "prop"));
    }

    /* --------------------------------------------------------------
     * 4.  More specific subclass mapping overrides superclass mapping.
     * -------------------------------------------------------------- */
    @Test
    public void findDefaultComponentType_ShouldPreferMostSpecificClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // register for the base class
        registry.add(HostBase.class, "prop", ComponentOne.class);
        // register a different component for the subclass
        registry.add(HostSub.class, "prop", ComponentTwo.class);

        // lookup with subclass – should return the subclass registration
        assertEquals(ComponentTwo.class,
                registry.findDefaultComponentType(HostSub.class, "prop"));
    }

    /* --------------------------------------------------------------
     * 5.  Duplicate – merging two registries copies both maps.
     * -------------------------------------------------------------- */
    @Test
    public void duplicate_ShouldMergeMapsFromOtherRegistry() {
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        reg1.add(HostBase.class, "tagA", ComponentOne.class);
        reg2.add(HostSub.class, "tagB", ComponentTwo.class);
        // overlapping tag – reg2's entry should simply be added; no replacement logic
        reg2.add(HostOther.class, "tagA", ComponentThree.class);

        reg1.duplicate(reg2);

        // entries from reg1 remain
        assertEquals(ComponentOne.class,
                reg1.findDefaultComponentType(HostBase.class, "tagA"));
        // entries from reg2 are now visible in reg1
        assertEquals(ComponentTwo.class,
                reg1.findDefaultComponentType(HostSub.class, "tagB"));
        // overlapping tag – both entries exist because they are keyed differently
        // (one by host/property, the other by tag). The tag map will keep the last
        // put (reg2's ComponentThree) as per HashMap semantics.
        assertEquals(ComponentThree.class.getCanonicalName(),
                reg1.findDefaultComponentTypeByTag("tagA"));
    }

    /* --------------------------------------------------------------
     * 6.  Passing null hostClass to findDefaultComponentType should return null.
     * -------------------------------------------------------------- */
    @Test
    public void findDefaultComponentType_NullHostClass_ShouldReturnNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostBase.class, "prop", ComponentOne.class);

        assertNull(registry.findDefaultComponentType(null, "prop"));
    }

    /* --------------------------------------------------------------
     * 7.  Null propertyName in add or find methods must throw NPE (as per
     *     implementation that calls toLowerCase()).
     * -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void add_NullPropertyName_ShouldThrowNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(HostBase.class, null, ComponentOne.class);
    }

    @Test(expected = NullPointerException.class)
    public void findDefaultComponentType_NullPropertyName_ShouldThrowNPE() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.findDefaultComponentType(HostBase.class, null);
    }

    /* --------------------------------------------------------------
     * 8.  Adding several distinct properties for the same host class should
     *     keep them independent.
     * -------------------------------------------------------------- */
    @Test
    public void addMultiplePropertiesForSameHost_ShouldStoreSeparately() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(HostBase.class, "first", ComponentOne.class);
        registry.add(HostBase.class, "second", ComponentTwo.class);

        assertEquals(ComponentOne.class,
                registry.findDefaultComponentType(HostBase.class, "first"));
        assertEquals(ComponentTwo.class,
                registry.findDefaultComponentType(HostBase.class, "second"));
    }

    /* --------------------------------------------------------------
     * 9.  findDefaultComponentTypeByTag returns null for a tag that was never
     *     added, confirming the negative path.
     * -------------------------------------------------------------- */
    @Test
    public void findDefaultComponentTypeByTag_NonExistingTag_ShouldReturnNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("doesNotExist"));
    }
}
