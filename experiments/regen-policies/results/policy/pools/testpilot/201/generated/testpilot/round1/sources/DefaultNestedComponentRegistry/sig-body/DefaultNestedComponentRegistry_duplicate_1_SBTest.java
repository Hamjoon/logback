package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultNestedComponentRegistry_duplicate_1_SBTest {

    @Test
    public void testDuplicate() {
        // create two registries
        DefaultNestedComponentRegistry reg1 = new DefaultNestedComponentRegistry();
        DefaultNestedComponentRegistry reg2 = new DefaultNestedComponentRegistry();

        // populate the first registry
        reg1.defaultComponentMap.put("CompA", String.class);
        reg1.tagToClassMap.put("tagA", Integer.class);

        // populate the second registry
        reg2.defaultComponentMap.put("CompB", Long.class);
        reg2.tagToClassMap.put("tagB", Double.class);

        // duplicate reg2 into reg1
        reg1.duplicate(reg2);

        // ---- verify reg1 now contains entries from both registries ----
        assertEquals("reg1 should contain two default components after duplicate", 2, reg1.defaultComponentMap.size());
        assertTrue("reg1 should still contain its original default component", reg1.defaultComponentMap.containsKey("CompA"));
        assertTrue("reg1 should contain the duplicated default component", reg1.defaultComponentMap.containsKey("CompB"));
        assertEquals(String.class, reg1.defaultComponentMap.get("CompA"));
        assertEquals(Long.class,   reg1.defaultComponentMap.get("CompB"));

        assertEquals("reg1 should contain two tag mappings after duplicate", 2, reg1.tagToClassMap.size());
        assertTrue("reg1 should still contain its original tag mapping", reg1.tagToClassMap.containsKey("tagA"));
        assertTrue("reg1 should contain the duplicated tag mapping", reg1.tagToClassMap.containsKey("tagB"));
        assertEquals(Integer.class, reg1.tagToClassMap.get("tagA"));
        assertEquals(Double.class,   reg1.tagToClassMap.get("tagB"));

        // ---- verify reg2 is unchanged ----
        assertEquals("reg2 should still contain only its original default component", 1, reg2.defaultComponentMap.size());
        assertTrue(reg2.defaultComponentMap.containsKey("CompB"));
        assertEquals(Long.class, reg2.defaultComponentMap.get("CompB"));

        assertEquals("reg2 should still contain only its original tag mapping", 1, reg2.tagToClassMap.size());
        assertTrue(reg2.tagToClassMap.containsKey("tagB"));
        assertEquals(Double.class, reg2.tagToClassMap.get("tagB"));
    }
}
