package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleRuleStore_removeTransparentPathParts_6_STest {

    @Test
    public void testRemoveTransparentPathParts() {
        // Arrange: create a rule store and declare "transparent" as a transparent element name
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        ruleStore.addTransparentAction("transparent");

        // Build an ElementPath that contains a transparent part in the middle
        ElementPath originalPath = new ElementPath();
        originalPath.add("root");
        originalPath.add("transparent");
        originalPath.add("child");

        // Act: invoke the method under test
        ElementPath cleanedPath = ruleStore.removeTransparentPathParts(originalPath);

        // Assert: the transparent part should be removed, preserving order of the remaining parts
        assertEquals("Expected path length after removal", 2, cleanedPath.size());
        assertEquals("root", cleanedPath.get(0));
        assertEquals("child", cleanedPath.get(1));
    }
}
