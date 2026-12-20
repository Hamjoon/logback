package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultNestedComponentRegistryTest {

    /* --------------------------------------------------------------------- *
     * Helper host classes used for inheritance based tests
     * --------------------------------------------------------------------- */
    public static class BaseHost {}
    public static class SubHost extends BaseHost {}
    public static class UnrelatedHost {}

    /* --------------------------------------------------------------------- *
     * 1. Tests for the {@code add} method
     * --------------------------------------------------------------------- */
    @Test
    public void add_ShouldStoreMapping_WithCaseInsensitivePropertyForLookup()
            throws Exception {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // property name mixed case, host class BaseHost, component class String
        registry.add(BaseHost.class, "MyProp", String.class);

        // The tag map keeps the original case, so lookup by exact tag works
        String canonical = registry.findDefaultComponentTypeByTag("MyProp");
        assertEquals(String.class.getCanonicalName(), canonical);

        // The tag map is case‑sensitive – different case must return null
        assertNull(registry.findDefaultComponentTypeByTag("myprop"));

        // The host‑property map is case‑insensitive – lookup with different case works
        Class<?> found = registry.findDefaultComponentType(BaseHost.class, "myPROP");
        assertSame(String.class, found);
    }

    @Test(expected = NullPointerException.class)
    public void add_ShouldThrowWhenHostClassIsNull() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        // HostClassAndPropertyDouble constructor will NPE because hostClass is null
        registry.add(null, "any", Integer.class);
    }

    /* --------------------------------------------------------------------- *
     * 2. Tests for the {@code findDefaultComponentTypeByTag} method
     * --------------------------------------------------------------------- */
    @Test
    public void findDefaultComponentTypeByTag_ShouldReturnNullWhenTagMissing() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        assertNull(registry.findDefaultComponentTypeByTag("nonExistingTag"));
    }

    @Test
    public void findDefaultComponentTypeByTag_ShouldReturnCanonicalNameWhenTagExists() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();
        registry.add(UnrelatedHost.class, "SpecialTag", Integer.class);
        String name = registry.findDefaultComponentTypeByTag("SpecialTag");
        assertEquals(Integer.class.getCanonicalName(), name);
    }

    /* --------------------------------------------------------------------- *
     * 3. Tests for the {@code findDefaultComponentType} method
     * --------------------------------------------------------------------- */
    @Test
    public void findDefaultComponentType_ShouldSearchSuperclassWhenNotFoundInExactClass() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register only for BaseHost
        registry.add(BaseHost.class, "sharedProp", Double.class);

        // Query with SubHost (which extends BaseHost) – should find via superclass
        Class<?> result = registry.findDefaultComponentType(SubHost.class, "SHAREDPROP");
        assertSame(Double.class, result);
    }

    @Test
    public void findDefaultComponentType_ShouldReturnNullWhenNoMatchInHierarchy() {
        DefaultNestedComponentRegistry registry = new DefaultNestedComponentRegistry();

        // Register for BaseHost, but query with an unrelated class
        registry.add(BaseHost.class, "prop", Float.class);
        Class<?> result = registry.findDefaultComponentType(UnrelatedHost.class, "prop");
        assertNull(result);
    }

    /* --------------------------------------------------------------------- *
     * 4. Tests for the {@code duplicate} method
     * --------------------------------------------------------------------- */
    @Test
    public void duplicate_ShouldMergeBothMaps_AndOverwriteExistingEntries() {
        DefaultNestedComponentRegistry regA = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry regB = new DefaultNestedComponentRegistry();

        // regA has one mapping
        regA.add(BaseHost.class, "alpha", String.class);
        // regB has two mappings, one of which collides with regA (same host+property)
        regB.add(BaseHost.class, "alpha", Integer.class); // should overwrite
        regB.add(SubHost.class, "beta", Float.class);     // new entry

        // Perform duplication (regA absorbs regB)
        regA.duplicate(regB);

        // Colliding entry should now be the one from regB (Integer)
        Class<?> colliding = regA.findDefaultComponentType(BaseHost.class, "ALPHA");
        assertSame(Integer.class, colliding);

        // New entry from regB should be present
        Class<?> newEntry = regA.findDefaultComponentType(SubHost.class, "beta");
        assertSame(Float.class, newEntry);

        // Tag‑based lookup must also reflect the merge
        assertEquals(Integer.class.getCanonicalName(),
                     regA.findDefaultComponentTypeByTag("alpha"));
        assertEquals(Float.class.getCanonicalName(),
                     regA.findDefaultComponentTypeByTag("beta"));
    }

    @Test
    public void duplicate_ShouldLeaveOriginalRegistryIntactWhenOtherIsEmpty() {
        DefaultNestedComponentRegistry original = new DefaultNestedComponentRegistry();
        original.add(BaseHost.class, "only", Long.class);

        DefaultNestedComponentRegistry empty = new DefaultNestedComponentRegistry();
        original.duplicate(empty); // nothing to merge

        // Original mapping must still be there
        assertSame(Long.class,
                   original.findDefaultComponentType(BaseHost.class, "only"));
        assertEquals(Long.class.getCanonicalName(),
                     original.findDefaultComponentTypeByTag("only"));
    }
}
