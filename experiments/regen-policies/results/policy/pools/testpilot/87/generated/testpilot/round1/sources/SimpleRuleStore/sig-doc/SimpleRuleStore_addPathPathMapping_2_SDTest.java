package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SimpleRuleStore_addPathPathMapping_2_SDTest {

    @Test
    public void testAddPathPathMapping() {
        // Create the store and give it a mock Context (required for error handling)
        SimpleRuleStore store = new SimpleRuleStore();
        Context mockContext = Mockito.mock(Context.class);
        store.setContext(mockContext);

        // Register an Action for the "modified" path
        Action mockAction = Mockito.mock(Action.class);
        store.addRule("modifiedPath", mockAction);

        // Add a mapping from "originalPath" to "modifiedPath"
        store.addPathPathMapping("originalPath", "modifiedPath");

        // The store should now return the same Action when queried with the original path
        Action retrievedViaOriginal = store.getActionForPath("originalPath");
        assertSame("Action retrieved via original path should be the mapped action",
                mockAction, retrievedViaOriginal);

        // Direct lookup of the modified path must also return the same Action
        Action retrievedViaModified = store.getActionForPath("modifiedPath");
        assertSame("Direct lookup of the modified path should return the same action",
                mockAction, retrievedViaModified);

        // Add a second Action and re‑map the same original path to a new modified path
        Action anotherAction = Mockito.mock(Action.class);
        store.addRule("newModifiedPath", anotherAction);
        store.addPathPathMapping("originalPath", "newModifiedPath");

        // The original path should now resolve to the new Action
        Action overridden = store.getActionForPath("originalPath");
        assertSame("After overriding the mapping, the original path should resolve to the new action",
                anotherAction, overridden);
    }
}
