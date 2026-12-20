package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.xml.sax.Attributes;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, String)}.
 */
public class SimpleRuleStore_addRule_4_STest {

    /**
     * Verifies that a rule added via {@code addRule} can later be retrieved
     * through {@link SimpleRuleStore#getAction(ElementPath)} and that the
     * returned {@link Action} instance is of the expected class.
     */
    @Test
    public void testAddRule() {
        // Arrange: create the store with a dummy context and the selector/action class name.
        Context context = new ContextBase();
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);
        ElementSelector selector = new ElementSelector("foo");
        String actionClassName = DummyAction.class.getName();

        // Act: add the rule.
        ruleStore.addRule(selector, actionClassName);

        // Build an ElementPath that matches the selector.
        ElementPath path = new ElementPath();
        path.add(new ElementSelector("foo"));

        // Retrieve the Action instance.
        Action action = ruleStore.getAction(path);

        // Assert: the action is not null and is an instance of DummyAction.
        assertNotNull("Action should not be null after adding a matching rule", action);
        assertThat("Returned action should be of type DummyAction",
                action, Matchers.instanceOf(DummyAction.class));
    }

    /**
     * Minimal {@link Action} implementation used only for testing the rule‑store
     * mechanism. All lifecycle methods are no‑ops.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(InterpretationContext ic, String name, Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(InterpretationContext ic, String name) {
            // no‑op
        }
    }
}
