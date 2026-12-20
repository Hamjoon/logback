package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore.Rule;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import org.mockito.Mockito;

/**
 * Test for {@link SimpleRuleStore#addRule(ElementSelector, Supplier)}.
 */
public class SimpleRuleStore_addRule_2_STest {

    @Test
    public void testAddRule() {
        // Arrange: create a rule store, a selector and a supplier that returns a mock Action
        SimpleRuleStore store = new SimpleRuleStore();
        ElementSelector selector = new ElementSelector("test");
        Action mockAction = Mockito.mock(Action.class);
        Supplier<Action> supplier = () -> mockAction;

        // Act: add the rule
        store.addRule(selector, supplier);

        // Assert: the rule store now contains exactly one rule
        assertEquals("Rule store should contain exactly one rule after addRule", 1, store.getRules().size());

        // Retrieve the stored rule
        Rule storedRule = store.getRules().get(0);

        // The selector stored in the rule must be the same instance we supplied
        assertSame("The selector stored in the rule must be the same as the one supplied", selector,
                storedRule.getElementSelector());

        // The action returned by the rule must be the one supplied by the Supplier
        Action actionFromRule = storedRule.getAction();
        assertNotNull("Action returned by the rule must not be null", actionFromRule);
        assertSame("The action returned by the rule must be the same instance supplied by the Supplier",
                mockAction, actionFromRule);
    }
}
