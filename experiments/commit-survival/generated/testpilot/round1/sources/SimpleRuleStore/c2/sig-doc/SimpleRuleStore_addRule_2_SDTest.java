package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_2_SDTest {

    // Minimal concrete Action implementation for testing
    private static class TestAction extends Action {
        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // no‑op
        }
    }

    @Test
    public void testAddRule() throws Exception {
        // Arrange
        SimpleRuleStore store = new SimpleRuleStore();
        Context mockContext = Mockito.mock(Context.class);
        store.setContext(mockContext);

        ElementSelector selector = new ElementSelector("test");
        Supplier<Action> supplier = TestAction::new;

        // Act
        store.addRule(selector, supplier);

        // -----------------------------------------------------------------
        // Verify that the internal rule map contains the selector → supplier
        // -----------------------------------------------------------------
        Field mapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Supplier<Action>> ruleMap = (Map<ElementSelector, Supplier<Action>>) mapField.get(store);
        assertNotNull("Internal rule map should not be null", ruleMap);
        assertTrue("Rule map should contain the added selector", ruleMap.containsKey(selector));
        assertSame("Stored supplier should be the one supplied", supplier, ruleMap.get(selector));

        // ---------------------------------------------------------------
        // Verify that getAction returns an Action with the store's context
        // ---------------------------------------------------------------
        ElementPath path = new ElementPath();
        path.addElement("test"); // matches the selector pattern

        Action action = store.getAction(path);
        assertNotNull("Action retrieved from store must not be null", action);
        assertTrue("Returned action should be an instance of TestAction", action instanceof TestAction);

        // Action extends ContextAwareBase, so we can inspect its context
        Context actionContext = ((ContextAwareBase) action).getContext();
        assertSame("Action's context must be the same as the store's context", mockContext, actionContext);
    }
}
