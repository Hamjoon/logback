package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.InterpretationContext; // not needed for the test but kept for completeness
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_2_SDTest {

    @Test
    public void testAddRule() throws Exception {
        // -------------------------------------------------
        // Arrange – create store and a mock Context
        // -------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);

        // SimpleRuleStore in this code‑base requires a Context in its constructor
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // The selector we will register
        ElementSelector selector = new ElementSelector("test");

        // Use Logback's built‑in NOPAction (concrete, no‑op implementation)
        Supplier<Action> supplier = NOPAction::new;

        // -------------------------------------------------
        // Act – add the rule
        // -------------------------------------------------
        store.addRule(selector, supplier);

        // -------------------------------------------------
        // Verify – internal rule map contains the selector → supplier
        // -------------------------------------------------
        Field mapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Supplier<Action>> ruleMap =
                (Map<ElementSelector, Supplier<Action>>) mapField.get(store);

        assertNotNull("Internal rule map should not be null", ruleMap);
        assertTrue("Rule map should contain the added selector", ruleMap.containsKey(selector));
        assertSame("Stored supplier should be the one supplied", supplier, ruleMap.get(selector));

        // -------------------------------------------------
        // Verify – getAction returns an Action whose context is the store's context
        // -------------------------------------------------
        ElementPath path = new ElementPath();
        path.addElement("test");               // matches the selector pattern

        Action action = store.getAction(path);
        assertNotNull("Action retrieved from store must not be null", action);
        assertTrue("Returned action should be an instance of NOPAction", action instanceof NOPAction);

        // Action extends ContextAwareBase, so we can inspect its context
        Context actionContext = ((ContextAwareBase) action).getContext();
        assertSame("Action's context must be the same as the store's context", mockContext, actionContext);
    }
}
