package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SimpleRuleStore_addPathPathMapping_2_SBDTest {

    @Test
    public void testAddPathPathMapping() throws Exception {
        // Arrange: create a fresh SimpleRuleStore instance with a minimal Context
        SimpleRuleStore ruleStore = new SimpleRuleStore(new ContextBase());

        // Act: add a mapping and then a second mapping
        ruleStore.addPathPathMapping("original1", "modified1");
        ruleStore.addPathPathMapping("original2", "modified2");

        // Use reflection to obtain the private map that stores the mappings
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> pathPartsMap = (Map<String, String>) mapField.get(ruleStore);

        // Assert: the map contains both entries with correct values
        assertNotNull("Internal map should not be null", pathPartsMap);
        assertEquals("Map should contain exactly two entries", 2, pathPartsMap.size());
        assertEquals("modified1", pathPartsMap.get("original1"));
        assertEquals("modified2", pathPartsMap.get("original2"));
    }
}
