package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.Interpreter;
import ch.qos.logback.core.joran.spi.Rule;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit test for {@link NewRuleAction#end(SaxEventInterpretationContext, String)}.
 */
public class NewRuleAction_end_2_SDTest {

    /**
     * Verifies that {@code end()} retrieves the {@link Rule} that was placed on the
     * interpretation context's object stack, registers it with the {@link RuleStore},
     * and finally removes the rule from the stack.
     */
    @Test
    public void testEnd() {
        // -----------------------------------------------------------------
        // Arrange – create all collaborators as mocks and configure their
        // behaviour to mimic the real Joran environment.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Interpreter interpreter = Mockito.mock(Interpreter.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Rule rule = Mockito.mock(Rule.class);

        // a realistic selector and a dummy Action class
        ElementSelector selector = new ElementSelector("someSelector");
        Class<? extends Action> dummyActionClass = DummyAction.class;

        // Mock the navigation chain: ec -> interpreter -> ruleStore
        Mockito.when(ec.getInterpreter()).thenReturn(interpreter);
        Mockito.when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // The rule that NewRuleAction is supposed to pop from the stack
        Mockito.when(ec.peekObject()).thenReturn(rule);
        Mockito.when(rule.getElementSelector()).thenReturn(selector);
        // NewRuleAction uses the class name (String) when registering the rule
        Mockito.when(rule.getActionClassName()).thenReturn(dummyActionClass.getName());

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        NewRuleAction action = new NewRuleAction();
        action.end(ec, "newRule");

        // -----------------------------------------------------------------
        // Assert – verify interactions with the mocked collaborators.
        // -----------------------------------------------------------------
        // The rule must be registered with the RuleStore.
        Mockito.verify(ruleStore).addRule(selector, dummyActionClass.getName());
        // The rule must be removed from the context's object stack.
        Mockito.verify(ec).popObject();
    }

    /**
     * Minimal {@link Action} implementation used only as a type token for the
     * {@code Class<? extends Action>} parameter of {@link RuleStore#addRule}.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ec, String name,
                          org.xml.sax.Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ec, String name) {
            // no‑op
        }
    }
}
