package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link SimpleRuleStore#addPathPathMapping(String, String)}.
 */
public class SimpleRuleStore_addPathPathMapping_2_SBTest {

    @Test
    public void testAddPathPathMapping() throws Exception {
        // Arrange: create a fresh SimpleRuleStore instance.
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        // Act: add a mapping.
        String original = "com/example/OriginalClass";
        String modified = "com/example/ModifiedClass";
        ruleStore.addPathPathMapping(original, modified);

        // Use reflection to obtain the private map that stores the renaming information.
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> pathMap = (Map<String, String>) mapField.get(ruleStore);

        // Assert: the map contains the expected entry.
        assertNotNull("The internal pathPartsMapForRenaming should not be null", pathMap);
        assertTrue("The map should contain the original key", pathMap.containsKey(original));
        assertEquals("The value associated with the original key should be the modified name",
                modified, pathMap.get(original));

        // Add a second mapping and verify that both are present.
        String original2 = "org/example/AnotherOriginal";
        String modified2 = "org/example/AnotherModified";
        ruleStore.addPathPathMapping(original2, modified2);

        assertEquals("Map should now contain two entries", 2, pathMap.size());
        assertEquals(modified2, pathMap.get(original2));
    }
}
