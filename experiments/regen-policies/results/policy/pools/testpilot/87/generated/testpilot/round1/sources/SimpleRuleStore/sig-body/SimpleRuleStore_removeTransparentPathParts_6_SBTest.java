package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class SimpleRuleStore_removeTransparentPathParts_6_SBTest {

    @Test
    public void testRemoveTransparentPathParts() throws Exception {
        // Prepare a SimpleRuleStore instance
        SimpleRuleStore ruleStore = new SimpleRuleStore();

        // Inject transparent path parts via reflection (case‑insensitive test)
        List<String> transparentParts = new ArrayList<>(Arrays.asList("CONFIGURATION", "appender"));
        Field tpField = SimpleRuleStore.class.getDeclaredField("transparentPathParts");
        tpField.setAccessible(true);
        tpField.set(ruleStore, transparentParts);

        // Build the original ElementPath
        List<String> originalParts = Arrays.asList("configuration", "appender", "myAppender", "file");
        ElementPath originalPath = new ElementPath(originalParts);

        // Invoke the method under test
        ElementPath resultPath = ruleStore.removeTransparentPathParts(originalPath);

        // Verify that a new ElementPath instance is returned
        assertNotSame("Result should be a new instance", originalPath, resultPath);

        // Extract the internal part lists via reflection for verification
        Field partListField = ElementPath.class.getDeclaredField("partList");
        partListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> resultParts = (List<String>) partListField.get(resultPath);
        @SuppressWarnings("unchecked")
        List<String> originalPartsAfter = (List<String>) partListField.get(originalPath);

        // Expected parts after removal of transparent elements
        List<String> expected = Arrays.asList("myAppender", "file");

        // Assert the result contains only the non‑transparent parts
        assertEquals("Transparent parts should be removed (case‑insensitive)", expected, resultParts);

        // Ensure the original ElementPath has not been mutated
        assertEquals("Original ElementPath must remain unchanged", originalParts, originalPartsAfter);
    }
}
