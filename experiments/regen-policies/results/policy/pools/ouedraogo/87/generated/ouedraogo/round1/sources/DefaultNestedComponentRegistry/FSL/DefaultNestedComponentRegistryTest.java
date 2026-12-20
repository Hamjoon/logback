package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* -------------------------------------------------------------
     * Helper classes used as host classes and component classes
     * ------------------------------------------------------------- */
    public static class BaseHost {}
    public static class SubHost extends BaseHost {}
    public static class UnrelatedHost {}

    public static class ComponentA {}
    public static class ComponentB {}
    public static class ComponentC {}
    public static class ComponentD {}

    /* -------------------------------------------------------------
     * 1. Basic add / findDefaultComponentTypeByTag behaviour
     * ------------------------------------------------------------- */
    @Test
    public void testAddAndFindByTag_Simple() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "myProp", ComponentA.class);

        // tag map is case‑sensitive – the exact tag used at add time must be supplied
        assertEquals(ComponentA.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("myProp"));

        // unknown tag returns null
        assertNull(registry.findDefaultComponentTypeByTag("unknown"));
    }

    /* -------------------------------------------------------------
     * 2. Tag name case‑sensitivity vs property name case‑insensitivity
     * ------------------------------------------------------------- */
    @Test
    public void testTagCaseSensitivityAndPropertyCaseInsensitivity() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // add with mixed case tag
        registry.add(BaseHost.class, "MyMixedCase", ComponentB.class);

        // tag lookup respects the original case
        assertEquals(ComponentB.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("MyMixedCase"));
        assertNull(registry.findDefaultComponentTypeByTag("mymixedcase"));

        // property lookup is case‑insensitive (stored lower‑cased internally)
        Class<?> found = registry.findDefaultComponentType(BaseHost.class, "mYmIxEdCaSe");
        assertSame(ComponentB.class, found);
    }

    /* -------------------------------------------------------------
     * 3. Inheritance handling – lookup walks up the class hierarchy
     * ------------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentType_Inheritance() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // register for the base class
        registry.add(BaseHost.class, "baseProp", ComponentC.class);

        // lookup from a subclass should succeed
        Class<?> foundFromSub = registry.findDefaultComponentType(SubHost.class, "baseProp");
        assertSame(ComponentC.class, foundFromSub);

        // lookup with different case for the property name
        Class<?> foundCaseInsensitive = registry.findDefaultComponentType(SubHost.class, "BASEPROP");
        assertSame(ComponentC.class, foundCaseInsensitive);

        // lookup for an unrelated host returns null
        assertNull(registry.findDefaultComponentType(UnrelatedHost.class, "baseProp"));
    }

    /* -------------------------------------------------------------
     * 4. duplicate() merges two registries and overwrites existing keys
     * ------------------------------------------------------------- */
    @Test
    public void testDuplicate_MergesAndOverrides() {
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        // reg1 gets one mapping
        reg1.add(BaseHost.class, "prop1", ComponentA.class);
        // reg2 gets two mappings, one overlapping with reg1 but different component
        reg2.add(BaseHost.class, "prop1", ComponentB.class); // overlapping key
        reg2.add(SubHost.class, "prop2", ComponentC.class);   // distinct key

        // before duplicate, reg1 does NOT see reg2's entries
        assertSame(ComponentA.class, reg1.findDefaultComponentType(BaseHost.class, "prop1"));
        assertNull(reg1.findDefaultComponentType(SubHost.class, "prop2"));
        assertNull(reg1.findDefaultComponentTypeByTag("prop2"));

        // perform duplicate – reg1 should now contain reg2's entries
        reg1.duplicate(reg2);

        // overlapping entry must be overwritten by reg2's component
        assertSame(ComponentB.class, reg1.findDefaultComponentType(BaseHost.class, "prop1"));
        // new entry from reg2 must be present
        assertSame(ComponentC.class, reg1.findDefaultComponentType(SubHost.class, "prop2"));
        assertEquals(ComponentC.class.getCanonicalName(),
                reg1.findDefaultComponentTypeByTag("prop2"));

        // reg2 must remain unchanged
        assertSame(ComponentA.class, // reg2 never had this mapping
                reg2.findDefaultComponentType(BaseHost.class, "prop1"));
    }

    /* -------------------------------------------------------------
     * 5. Edge cases – null tag name and null host class handling
     * ------------------------------------------------------------- */
    @Test
    public void testFindDefaultComponentTypeByTag_NullTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // map.get(null) returns null – the method should simply return null
        assertNull(registry.findDefaultComponentTypeByTag(null));
    }

    @Test
    public void testFindDefaultComponentType_NullHostClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // Adding a mapping for a concrete host class
        registry.add(BaseHost.class, "someProp", ComponentD.class);

        // Passing null as hostClass should immediately return null (no NPE)
        assertNull(registry.findDefaultComponentType(null, "someProp"));
    }

    /* -------------------------------------------------------------
     * 6. Internal consistency – the private oneShotFind is exercised
     *    indirectly via findDefaultComponentType when the host class
     *    is found on the first iteration.
     * ------------------------------------------------------------- */
    @Test
    public void testOneShotFind_IsUsedWhenHostClassMatchesDirectly() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(SubHost.class, "directProp", ComponentA.class);

        // The host class matches exactly; the loop in findDefaultComponentType
        // should return after the first oneShotFind call.
        Class<?> result = registry.findDefaultComponentType(SubHost.class, "directProp");
        assertSame(ComponentA.class, result);
    }

    /* -------------------------------------------------------------
     * 7. Verify that add stores the property name lower‑cased for the
     *    defaultComponentMap but preserves the original case for the
     *    tag map.
     * ------------------------------------------------------------- */
    @Test
    public void testAdd_StoresLowerCaseForDefaultMap_OriginalCaseForTagMap() throws Exception {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "MiXeD", ComponentB.class);

        // Access the private map via reflection to inspect the key
        java.lang.reflect.Field defaultMapField = DefaultNestedComponentRegistry.class
                .getDeclaredField("defaultComponentMap");
        defaultMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.Map<HostClassAndPropertyDouble, Class<?>> defaultMap =
                (java.util.Map<HostClassAndPropertyDouble, Class<?>>) defaultMapField.get(registry);

        // There should be exactly one entry
        assertThat(defaultMap.keySet(), hasSize(1));
        HostClassAndPropertyDouble key = defaultMap.keySet().iterator().next();

        // The stored property name must be lower‑cased
        assertEquals("mixed", key.getPropertyName());

        // The tag map should still contain the original mixed‑case key
        assertEquals(ComponentB.class.getCanonicalName(),
                registry.findDefaultComponentTypeByTag("MiXeD"));
    }
}
