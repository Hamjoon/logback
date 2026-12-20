package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SimpleRuleStore#addPathPathMapping(String, String)}.
 */
public class SimpleRuleStore_addPathPathMapping_2_SBDTest {

    @Test
    public void testAddPathPathMapping() throws Exception {
        // Arrange: create a fresh SimpleRuleStore instance with a Context.
        SimpleRuleStore ruleStore = new SimpleRuleStore(new ContextBase());

        // Act: add a mapping and then a second mapping.
        ruleStore.addPathPathMapping("original1", "modified1");
        ruleStore.addPathPathMapping("original2", "modified2");

        // Use reflection to obtain the internal map that stores the mappings.
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> pathPartsMap = (Map<String, String>) mapField.get(ruleStore);

        // Assert: the map contains both entries with the correct values.
        assertNotNull("Internal map should not be null", pathPartsMap);
        assertEquals("Map should contain exactly two entries", 2, pathPartsMap.size());
        assertEquals("Mapping for original1 is incorrect", "modified1", pathPartsMap.get("original1"));
        assertEquals("Mapping for original2 is incorrect", "modified2", pathPartsMap.get("original2"));
    }
}
