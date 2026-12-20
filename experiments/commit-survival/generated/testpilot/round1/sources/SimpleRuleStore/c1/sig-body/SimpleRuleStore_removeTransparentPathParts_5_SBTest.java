package ch.qos.logback.core.joran.spi;

// ch.qos.logback.core.joran.spi.SimpleRuleStore
// ElementPath removeTransparentPathParts(ElementPath originalElementPath)
// ElementPath removeTransparentPathParts(ElementPath originalElementPath) {
// 
//         List<String> preservedElementList = new ArrayList<>(originalElementPath.partList.size());
// 
//         for (String part : originalElementPath.partList) {
//             boolean shouldKeep = transparentPathParts.stream().noneMatch(p -> p.equalsIgnoreCase(part));
//             if (shouldKeep)
//                 preservedElementList.add(part);
//         }
// 
//         return new ElementPath(preservedElementList);
// 
//     }

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class SimpleRuleStore_removeTransparentPathParts_5_SBTest {

    @Test
    public void testRemoveTransparentPathParts() {
        // Arrange – create a SimpleRuleStore and configure transparent parts (case‑insensitive)
        SimpleRuleStore store = new SimpleRuleStore();
        Context ctx = new ContextBase();
        store.setContext(ctx);
        store.addTransparentPathPart("ignore");   // lower case
        store.addTransparentPathPart("SKIP");    // upper case to test case‑insensitivity

        // Original ElementPath containing a mixture of transparent and non‑transparent parts
        List<String> originalParts = Arrays.asList("root", "ignore", "child", "skip", "leaf");
        ElementPath originalPath = new ElementPath(originalParts);

        // Act – invoke the method under test
        ElementPath filteredPath = store.removeTransparentPathParts(originalPath);

        // Assert – the returned path should contain only the non‑transparent parts,
        // preserving order, and the original path must stay unchanged.
        List<String> expectedParts = Arrays.asList("root", "child", "leaf");
        assertEquals("Filtered path should contain only non‑transparent parts",
                     expectedParts, filteredPath.getPartList());

        // Verify immutability of the original ElementPath
        assertEquals("Original path must remain unchanged",
                     originalParts, originalPath.getPartList());
    }
}
