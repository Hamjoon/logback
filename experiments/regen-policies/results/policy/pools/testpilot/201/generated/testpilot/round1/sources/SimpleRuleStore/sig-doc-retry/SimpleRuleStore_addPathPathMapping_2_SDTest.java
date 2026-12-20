package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SimpleRuleStore#addPathPathMapping(String, String)}.
 */
public class SimpleRuleStore_addPathPathMapping_2_SDTest {

    @Test
    public void testAddPathPathMapping() throws Exception {
        // Arrange: create a fresh SimpleRuleStore instance with a Context
        Context context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);

        // Act: add a mapping from "original" to "modified"
        String original = "myApp.logger";
        String modified = "myApp.loggerRenamed";
        ruleStore.addPathPathMapping(original, modified);

        // Use reflection to obtain the private pathMap field
        Field pathMapField = SimpleRuleStore.class.getDeclaredField("pathMap");
        pathMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> pathMap = (Map<String, String>) pathMapField.get(ruleStore);

        // Assert: the map contains the expected entry
        assertNotNull("pathMap should not be null", pathMap);
        assertTrue("pathMap should contain the original key", pathMap.containsKey(original));
        assertEquals("The value associated with the original key should be the modified name",
                modified, pathMap.get(original));

        // Additional sanity check: adding a second mapping does not affect the first one
        String original2 = "another.path";
        String modified2 = "another.pathRenamed";
        ruleStore.addPathPathMapping(original2, modified2);
        assertEquals("First mapping should remain unchanged after adding a second mapping",
                modified, pathMap.get(original));
        assertEquals("Second mapping should be stored correctly",
                modified2, pathMap.get(original2));
    }
}
