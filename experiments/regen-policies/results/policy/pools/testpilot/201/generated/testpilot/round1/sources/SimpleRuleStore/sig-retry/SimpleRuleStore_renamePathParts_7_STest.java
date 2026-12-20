package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code renamePathParts} method of {@link SimpleRuleStore}.
 * The method is expected to rename known legacy element names to their
 * current equivalents (e.g. {@code "appender-ref"} → {@code "appender"}).
 */
public class SimpleRuleStore_renamePathParts_7_STest {

    @Test
    public void testRenamePathParts() {
        // Arrange: create a SimpleRuleStore with a minimal Context and an
        // ElementPath that contains a legacy element name.
        Context context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);

        // The original path mimics a typical Logback configuration fragment:
        // <configuration><appender-ref/></configuration>
        ElementPath originalPath = ElementPath.create("configuration", "appender-ref");

        // Act: invoke the method under test.
        ElementPath renamedPath = ruleStore.renamePathParts(originalPath);

        // Assert: the returned path must contain the renamed element.
        List<String> expectedParts = Arrays.asList("configuration", "appender");
        assertEquals(
                "The path parts should be renamed according to the store's rules",
                expectedParts,
                renamedPath.getParts()
        );

        // Also verify that the original path is left untouched (method should be pure).
        List<String> originalParts = Arrays.asList("configuration", "appender-ref");
        assertEquals(
                "Original path must remain unchanged",
                originalParts,
                originalPath.getParts()
        );
    }
}
