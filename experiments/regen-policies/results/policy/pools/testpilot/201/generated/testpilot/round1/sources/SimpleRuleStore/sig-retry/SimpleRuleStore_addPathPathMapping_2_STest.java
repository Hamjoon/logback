package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#addPathPathMapping(String, String)}.
 */
public class SimpleRuleStore_addPathPathMapping_2_STest {

    @Test
    public void testAddPathPathMapping() {
        // Arrange: create a rule store with a context
        SimpleRuleStore store = new SimpleRuleStore(new ContextBase());

        // Create a mock Action and register it under the "modified" path
        Action mockAction = Mockito.mock(Action.class);
        String modifiedPath = "some/modified/path";

        // SimpleRuleStore expects an {@link ElementSelector}.  An {@link ElementPath}
        // implements that interface and can be built directly from the textual path.
        ElementPath modifiedElementPath = new ElementPath(modifiedPath);
        store.addRule(modifiedElementPath, () -> mockAction);

        // Act: add a mapping from an original path to the modified path
        String originalPath = "some/original/path";
        store.addPathPathMapping(originalPath, modifiedPath);

        // Assert: retrieving the action via the original path yields the same Action
        ElementPath originalElementPath = new ElementPath(originalPath);
        Action retrievedViaOriginal = store.getAction(originalElementPath);
        assertSame(
                "The action retrieved via the original path should be the mock action",
                mockAction,
                retrievedViaOriginal
        );

        // Also verify that the modified path still returns the same Action
        Action retrievedViaModified = store.getAction(modifiedElementPath);
        assertSame(
                "The action retrieved via the modified path should be the mock action",
                mockAction,
                retrievedViaModified
        );
    }
}
