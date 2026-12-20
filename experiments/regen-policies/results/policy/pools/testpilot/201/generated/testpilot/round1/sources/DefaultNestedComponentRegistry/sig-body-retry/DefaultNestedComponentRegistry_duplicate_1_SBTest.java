package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed version of the test that verifies the {@code duplicate} method of
 * {@link DefaultNestedComponentRegistry}. The original test tried to put a
 * {@code Class<?>} directly into {@code defaultComponentMap}, but the map
 * actually stores {@link HostClassAndPropertyDouble} instances.  This version
 * creates proper {@code HostClassAndPropertyDouble} objects, registers them,
 * and checks the host class stored inside the objects.
 */
public class DefaultNestedComponentRegistry_duplicate_1_SBTest {

    @Test
    public void testDuplicate() {
        // create two registries
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        // objects that will be stored in the defaultComponentMap
        HostClassAndPropertyDouble hcpString = new HostClassAndPropertyDouble(String.class, "propA");
        HostClassAndPropertyDouble hcpLong   = new HostClassAndPropertyDouble(Long.class,   "propB");

        // populate the first registry
        reg1.defaultComponentMap.put("CompA", hcpString);
        reg1.tagToClassMap.put("tagA", Integer.class);

        // populate the second registry
        reg2.defaultComponentMap.put("CompB", hcpLong);
        reg2.tagToClassMap.put("tagB", Double.class);

        // duplicate reg2 into reg1
        reg1.duplicate(reg2);

        // ---- verify reg1 now contains entries from both registries ----
        assertEquals("reg1 should contain two default components after duplicate",
                     2, reg1.defaultComponentMap.size());

        assertTrue("reg1 should still contain its original default component",
                   reg1.defaultComponentMap.containsKey("CompA"));
        assertTrue("reg1 should contain the duplicated default component",
                   reg1.defaultComponentMap.containsKey("CompB"));

        // verify the host classes stored inside the HostClassAndPropertyDouble objects
        assertEquals(String.class,
                     reg1.defaultComponentMap.get("CompA").getHostClass());
        assertEquals(Long.class,
                     reg1.defaultComponentMap.get("CompB").getHostClass());

        assertEquals("reg1 should contain two tag mappings after duplicate",
                     2, reg1.tagToClassMap.size());

        assertTrue("reg1 should still contain its original tag mapping",
                   reg1.tagToClassMap.containsKey("tagA"));
        assertTrue("reg1 should contain the duplicated tag mapping",
                   reg1.tagToClassMap.containsKey("tagB"));

        assertEquals(Integer.class, reg1.tagToClassMap.get("tagA"));
        assertEquals(Double.class,   reg1.tagToClassMap.get("tagB"));

        // ---- verify reg2 is unchanged ----
        assertEquals("reg2 should still contain only its original default component",
                     1, reg2.defaultComponentMap.size());
        assertTrue(reg2.defaultComponentMap.containsKey("CompB"));
        assertEquals(Long.class,
                     reg2.defaultComponentMap.get("CompB").getHostClass());

        assertEquals("reg2 should still contain only its original tag mapping",
                     1, reg2.tagToClassMap.size());
        assertTrue(reg2.tagToClassMap.containsKey("tagB"));
        assertEquals(Double.class, reg2.tagToClassMap.get("tagB"));
    }
}
