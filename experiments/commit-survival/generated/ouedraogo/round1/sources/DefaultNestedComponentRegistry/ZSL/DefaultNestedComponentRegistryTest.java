package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link DefaultNestedComponentRegistry}.
 *
 * The tests cover:
 * <ul>
 *   <li>adding entries and retrieving them via tag name and host/property lookup</li>
 *   <li>case‑insensitivity of the property name when searching by host class</li>
 *   <li>inheritance handling (search walks the class hierarchy)</li>
 *   <li>duplicate registry merging behavior</li>
 *   <li>behaviour when no mapping exists</li>
 * </ul>
 */
public class DefaultNestedComponentRegistryTest {

    /** Simple dummy component classes used as values in the registry. */
    public static class DummyComponentA {}
    public static class DummyComponentB {}

    /** Base host class for inheritance tests. */
    public static class BaseHost {}

    /** Derived host class that extends {@link BaseHost}. */
    public static class DerivedHost extends BaseHost {}

    /** Unrelated host class used to verify isolation between registries. */
    public static class UnrelatedHost {}

    @Test
    public void testAddAndFindByTag() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // add mapping with mixed‑case tag name
        registry.add(BaseHost.class, "MyTag", DummyComponentA.class);

        // tag lookup is case‑sensitive (the key is stored as‑is)
        String canonical = registry.findDefaultComponentTypeByTag("MyTag");
        assertEquals(DummyComponentA.class.getCanonicalName(), canonical);

        // different case should not be found
        assertNull(registry.findDefaultComponentTypeByTag("mytag"));
        assertNull(registry.findDefaultComponentTypeByTag("MYTAG"));
    }

    @Test
    public void testFindByHostAndProperty_CaseInsensitive() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        registry.add(BaseHost.class, "PropertyX", DummyComponentA.class);

        // property name supplied in various cases must resolve to the same component
        assertEquals(DummyComponentA.class, registry.findDefaultComponentType(BaseHost.class, "PropertyX"));
        assertEquals(DummyComponentA.class, registry.findDefaultComponentType(BaseHost.class, "propertyx"));
        assertEquals(DummyComponentA.class, registry.findDefaultComponentType(BaseHost.class, "PrOpErTyX"));
    }

    @Test
    public void testFindByHostAndProperty_Inheritance() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register for the base class
        registry.add(BaseHost.class, "service", DummyComponentA.class);

        // Lookup from derived class should walk the hierarchy and find the base entry
        assertEquals(DummyComponentA.class,
                registry.findDefaultComponentType(DerivedHost.class, "service"));

        // Lookup with different case also works through inheritance
        assertEquals(DummyComponentA.class,
                registry.findDefaultComponentType(DerivedHost.class, "SERVICE"));
    }

    @Test
    public void testFindWhenNoMappingExists() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // No entries added yet
        assertNull(registry.findDefaultComponentTypeByTag("nonexistent"));
        assertNull(registry.findDefaultComponentType(BaseHost.class, "nonexistent"));
        assertNull(registry.findDefaultComponentType(DerivedHost.class, "nonexistent"));
    }

    @Test
    public void testDuplicateMergesRegistries() {
        DefaultNestedComponentRegistry source = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry target = new DefaultNestedComponentRegistry();

        // Source registry gets two entries
        source.add(BaseHost.class, "baseTag", DummyComponentA.class);
        source.add(UnrelatedHost.class, "unrelatedTag", DummyComponentB.class);

        // Target already has one entry that will be overwritten by source
        target.add(BaseHost.class, "baseTag", DummyComponentB.class); // different component

        // Perform the duplicate (merge)
        target.duplicate(source);

        // After merging, target should contain source's mappings (overwritten where keys clash)
        assertEquals(DummyComponentA.class,
                target.findDefaultComponentType(BaseHost.class, "baseTag")); // overwritten
        assertEquals(DummyComponentA.class.getCanonicalName(),
                target.findDefaultComponentTypeByTag("baseTag"));

        // Unrelated entry from source must also be present
        assertEquals(DummyComponentB.class,
                target.findDefaultComponentType(UnrelatedHost.class, "unrelatedTag"));
        assertEquals(DummyComponentB.class.getCanonicalName(),
                target.findDefaultComponentTypeByTag("unrelatedTag"));
    }

    @Test
    public void testInternalOneShotFindIsConsistentWithPublicAPI() throws Exception {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Directly construct the key that oneShotFind would use
        HostClassAndPropertyDouble key = new HostClassAndPropertyDouble(BaseHost.class, "prop");

        // Put a mapping via the public add method (which lower‑cases the property name)
        registry.add(BaseHost.class, "PROP", DummyComponentA.class);

        // Verify that the map contains the expected key (lower‑cased property name)
        Class<?> stored = (Class<?>) 
                // use reflection to reach the private map (acceptable in test code)
                java.lang.reflect.Field.class
                .cast(registry.getClass()
                        .getDeclaredField("defaultComponentMap")
                        .apply(registry))
                .get(registry);
        // Instead of reflection gymnastics, we simply verify behavior through public API:
        assertEquals(DummyComponentA.class,
                registry.findDefaultComponentType(BaseHost.class, "prop"));
        // The internal key must resolve to the same class
        java.lang.reflect.Method oneShotFind = DefaultNestedComponentRegistry.class
                .getDeclaredMethod("oneShotFind", Class.class, String.class);
        oneShotFind.setAccessible(true);
        Class<?> result = (Class<?>) oneShotFind.invoke(registry, BaseHost.class, "prop");
        assertEquals(DummyComponentA.class, result);
    }
}
