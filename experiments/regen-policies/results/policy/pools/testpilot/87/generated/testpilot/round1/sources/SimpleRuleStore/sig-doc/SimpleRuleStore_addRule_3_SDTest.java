package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_3_SDTest {

    /**
     * A minimal concrete Action implementation that simply inherits the
     * {@link ContextAwareBase} behaviour. This allows us to inspect the
     * {@link Context} that is set on the Action after the rule is added.
     */
    private static class TestAction extends Action {
        // No additional behaviour required for the test.
    }

    @Test
    public void testAddRule() throws Exception {
        // -----------------------------------------------------------------
        // Arrange: create the SimpleRuleStore and a mock Context.
        // -----------------------------------------------------------------
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        Context mockContext = Mockito.mock(Context.class);
        ruleStore.setContext(mockContext);

        // Create a selector that will be used as the key.
        ElementSelector selector = new ElementSelector("test");

        // Supplier that creates a fresh TestAction instance.
        Supplier<Action> actionSupplier = TestAction::new;

        // -----------------------------------------------------------------
        // Act: add the rule to the store.
        // -----------------------------------------------------------------
        ruleStore.addRule(selector, actionSupplier);

        // -----------------------------------------------------------------
        // Assert: the internal rule map contains the selector and the
        // supplied Action receives the same Context as the store.
        // -----------------------------------------------------------------
        // Use reflection to access the private 'ruleMap' field.
        Field ruleMapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        ruleMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, List<Supplier<Action>>> ruleMap =
                (Map<ElementSelector, List<Supplier<Action>>>) ruleMapField.get(ruleStore);

        // The map must contain exactly one entry for our selector.
        assertTrue("Rule map should contain the selector", ruleMap.containsKey(selector));
        List<Supplier<Action>> suppliers = ruleMap.get(selector);
        assertNotNull("Suppliers list should not be null", suppliers);
        assertEquals("Suppliers list should contain exactly one supplier", 1, suppliers.size());

        // Retrieve the Action from the stored supplier and verify its context.
        Action createdAction = suppliers.get(0).get();
        assertNotNull("Created Action should not be null", createdAction);
        assertSame("Action's context must be the same as the store's context",
                mockContext, createdAction.getContext());
    }
}
