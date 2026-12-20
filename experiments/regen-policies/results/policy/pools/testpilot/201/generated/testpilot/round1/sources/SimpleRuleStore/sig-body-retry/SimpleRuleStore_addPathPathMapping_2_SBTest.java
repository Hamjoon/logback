package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SimpleRuleStore_addPathPathMapping_2_SBTest {

    @Test
    public void testAddPathPathMapping() throws Exception {
        // Arrange – create a Context (required by SimpleRuleStore constructor)
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // Act – first insertion
        store.addPathPathMapping("originalName", "modifiedName");

        // Use reflection to obtain the private map that stores the mappings
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> pathMap = (Map<String, String>) mapField.get(store);

        // Assert – map contains the expected entry
        assertEquals("Map should contain exactly one entry after first insertion", 1, pathMap.size());
        assertEquals("modifiedName", pathMap.get("originalName"));

        // Act – overwrite the same original name with a new modified name
        store.addPathPathMapping("originalName", "newModifiedName");

        // Assert – map size stays the same and value is updated
        assertEquals("Map size should remain one after overwriting an existing key", 1, pathMap.size());
        assertEquals("newModifiedName", pathMap.get("originalName"));
    }
}
