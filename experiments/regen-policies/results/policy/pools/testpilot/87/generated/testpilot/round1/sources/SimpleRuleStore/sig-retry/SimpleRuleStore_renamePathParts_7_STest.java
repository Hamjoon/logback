package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleRuleStore_renamePathParts_7_STest {

    @Test
    public void testRenamePathParts() {
        // Create a SimpleRuleStore with a dummy Context and register a rename rule
        ContextBase context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);
        store.addRenameRule("old", "new");

        // Build an ElementPath that contains a part that should be renamed
        ElementPath original = new ElementPath();
        original.addElement("old");
        original.addElement("child");

        // Apply the rename logic
        ElementPath renamed = store.renamePathParts(original);

        // Verify that the part was renamed while the rest stayed the same
        assertEquals("new/child", renamed.getElementPath());

        // Ensure the original path was not mutated
        assertEquals("old/child", original.getElementPath());

        // Also verify behaviour when no rename rule matches
        ElementPath untouchedOriginal = new ElementPath();
        untouchedOriginal.addElement("foo");
        ElementPath untouchedRenamed = store.renamePathParts(untouchedOriginal);

        // The path string should be unchanged
        assertEquals("foo", untouchedRenamed.getElementPath());
        // In the current implementation the same instance is returned when nothing changes
        assertSame(untouchedOriginal, untouchedRenamed);
    }
}
