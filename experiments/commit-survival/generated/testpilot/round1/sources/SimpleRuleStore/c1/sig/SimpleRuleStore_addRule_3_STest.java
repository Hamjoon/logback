package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_3_STest {

    /**
     * Verifies that {@link SimpleRuleStore#addRule(ElementSelector, String)} correctly
     * registers a rule and that the corresponding {@link Action} can be retrieved
     * via {@link SimpleRuleStore#getAction(ElementPath)}.
     */
    @Test
    public void testAddRule() {
        // Arrange – create a rule store with a mocked Context
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        Context mockContext = Mockito.mock(Context.class);
        ruleStore.setContext(mockContext);

        // The selector that will trigger the rule
        ElementSelector selector = new ElementSelector("dummy");

        // Act – add a rule that maps the selector to DummyAction
        ruleStore.addRule(selector, DummyAction.class.getName());

        // Build an ElementPath that matches the selector
        ElementPath path = new ElementPath();
        path.addElement("dummy");

        // Retrieve the Action associated with the path
        Action action = ruleStore.getAction(path);

        // Assert – the action must be non‑null and of the expected type
        assertNotNull("Action should have been created for the selector", action);
        assertTrue("Action should be an instance of DummyAction", action instanceof DummyAction);
    }

    /**
     * Minimal {@link Action} implementation used only for testing.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
            // No‑op for test
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // No‑op for test
        }
    }
}
