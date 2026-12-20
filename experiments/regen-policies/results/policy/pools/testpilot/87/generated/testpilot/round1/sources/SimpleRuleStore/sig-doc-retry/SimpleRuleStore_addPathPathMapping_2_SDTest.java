package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_addPathPathMapping_2_SDTest {

    @Test
    public void testAddPathPathMapping() {
        // Mock Context – SimpleRuleStore requires it in the constructor
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // Register an Action for the "modifiedPath"
        Action mockAction = Mockito.mock(Action.class);
        Supplier<Action> mockActionSupplier = () -> mockAction;
        store.addRule(new ElementPath("modifiedPath"), mockActionSupplier);

        // Add a mapping from "originalPath" to "modifiedPath"
        store.addPathPathMapping("originalPath", "modifiedPath");

        // The store should now return the same Action when queried with the original path
        Action retrievedViaOriginal = store.getAction(new ElementPath("originalPath"));
        assertSame(
                "Action retrieved via original path should be the mapped action",
                mockAction,
                retrievedViaOriginal
        );

        // Direct lookup of the modified path must also return the same Action
        Action retrievedViaModified = store.getAction(new ElementPath("modifiedPath"));
        assertSame(
                "Direct lookup of the modified path should return the same action",
                mockAction,
                retrievedViaModified
        );

        // Add a second Action and re‑map the same original path to a new modified path
        Action anotherAction = Mockito.mock(Action.class);
        Supplier<Action> anotherActionSupplier = () -> anotherAction;
        store.addRule(new ElementPath("newModifiedPath"), anotherActionSupplier);
        store.addPathPathMapping("originalPath", "newModifiedPath");

        // The original path should now resolve to the new Action
        Action overridden = store.getAction(new ElementPath("originalPath"));
        assertSame(
                "After overriding the mapping, the original path should resolve to the new action",
                anotherAction,
                overridden
        );
    }
}
