package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SimpleRuleStore#renamePathParts(ElementPath)}.
 */
public class SimpleRuleStore_renamePathParts_7_SBTest {

    @Test
    public void testRenamePathParts() throws Exception {
        // Arrange – create a SimpleRuleStore with a Context and inject a renaming map
        Context ctx = new ContextBase();                 // Simple concrete Context implementation
        SimpleRuleStore store = new SimpleRuleStore(ctx);

        // The map used inside SimpleRuleStore is private; set it via reflection.
        Field mapField = SimpleRuleStore.class.getDeclaredField("pathPartsMapForRenaming");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> renamingMap = (Map<String, String>) mapField.get(store);
        renamingMap.put("bar", "qux");          // rename "bar" → "qux"
        renamingMap.put("baz", "quux");         // rename "baz" → "quux"

        // Original ElementPath with three parts
        List<String> originalParts = Arrays.asList("foo", "bar", "baz");
        ElementPath originalPath = new ElementPath(originalParts);

        // Act – invoke the method under test
        ElementPath renamedPath = store.renamePathParts(originalPath);

        // Assert – the returned path should contain the renamed parts,
        // and the original path must stay unchanged.
        List<String> expectedParts = Arrays.asList("foo", "qux", "quux");
        assertEquals("Renamed path parts differ from expected", expectedParts, renamedPath.partList);
        assertEquals("Original path should not be modified", originalParts, originalPath.partList);
    }
}
