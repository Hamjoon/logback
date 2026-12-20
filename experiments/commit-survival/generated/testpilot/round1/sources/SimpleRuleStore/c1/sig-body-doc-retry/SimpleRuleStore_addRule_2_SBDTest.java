package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, Supplier)}.
 */
public class SimpleRuleStore_addRule_2_SBDTest {

    @Test
    public void testAddRule() {
        // Arrange
        SimpleRuleStore ruleStore = new SimpleRuleStore(new ContextBase());
        ElementSelector selector = new ElementSelector("testPattern");

        // Supplier that returns a mock Action
        Supplier<Action> actionSupplier = () -> Mockito.mock(Action.class);

        // Act – first addition should succeed
        ruleStore.addRule(selector, actionSupplier);

        // Assert – the rule is stored and the same supplier is returned
        // SimpleRuleStore exposes the stored supplier via getAction (not getRule)
        Supplier<Action> retrievedSupplier = ruleStore.getAction(selector);
        assertNotNull("Retrieved supplier should not be null", retrievedSupplier);
        assertSame("The stored supplier should be the same instance that was added",
                actionSupplier, retrievedSupplier);
        assertThat("The supplied Action should be a mock",
                retrievedSupplier.get(), instanceOf(Action.class));

        // Act & Assert – adding a rule with the same selector must fail
        try {
            ruleStore.addRule(selector, actionSupplier);
            fail("Expected IllegalStateException when adding a duplicate rule for the same selector");
        } catch (IllegalStateException ise) {
            assertThat(ise.getMessage(),
                    containsString("already has an associated action supplier"));
        }
    }
}
