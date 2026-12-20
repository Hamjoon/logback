package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SimpleRuleStore_removeTransparentPathParts_6_SBTest {

    @Test
    public void testRemoveTransparentPathParts() {
        // Arrange: create a SimpleRuleStore and register transparent path parts
        SimpleRuleStore store = new SimpleRuleStore();
        store.addTransparentPathPart("appender");
        store.addTransparentPathPart("filter");

        // 1) Path that contains a transparent part – it should be removed
        ElementPath original1 = new ElementPath(Arrays.asList("configuration", "appender", "file"));
        ElementPath result1 = store.removeTransparentPathParts(original1);
        List<String> expected1 = Arrays.asList("configuration", "file");
        assertEquals("Transparent part 'appender' should be removed", expected1, result1.partList);

        // 2) Path that contains multiple transparent parts – all should be removed
        ElementPath original2 = new ElementPath(Arrays.asList("configuration", "filter", "appender", "encoder"));
        ElementPath result2 = store.removeTransparentPathParts(original2);
        List<String> expected2 = Collections.singletonList("configuration");
        assertEquals("Both 'filter' and 'appender' should be removed", expected2, result2.partList);

        // 3) Path that contains no transparent parts – it should stay unchanged
        ElementPath original3 = new ElementPath(Arrays.asList("configuration", "encoder"));
        ElementPath result3 = store.removeTransparentPathParts(original3);
        List<String> expected3 = Arrays.asList("configuration", "encoder");
        assertEquals("Path without transparent parts should be unchanged", expected3, result3.partList);
    }
}
