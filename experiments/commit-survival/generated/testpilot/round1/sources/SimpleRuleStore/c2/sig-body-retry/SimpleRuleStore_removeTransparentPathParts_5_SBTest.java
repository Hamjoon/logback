package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class SimpleRuleStore_removeTransparentPathParts_5_SBTest {

    @Test
    public void testRemoveTransparentPathParts() {
        // Arrange: create a Context and a SimpleRuleStore, then register transparent path parts
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);
        store.addTransparentPathPart("b");      // case‑insensitive match
        store.addTransparentPathPart("skip");   // another part to be removed

        // Original ElementPath containing a mixture of parts that should be kept and removed
        List<String> originalParts = Arrays.asList("A", "b", "C", "B", "skip", "D");
        ElementPath originalPath = new ElementPath(originalParts);

        // Act: invoke the method under test
        ElementPath filteredPath = store.removeTransparentPathParts(originalPath);

        // Assert: only the non‑transparent parts remain, order preserved, case‑insensitivity respected
        List<String> expectedParts = Arrays.asList("A", "C", "D");
        assertEquals("Transparent parts should be removed (case‑insensitive)",
                expectedParts, filteredPath.partList);
    }
}
