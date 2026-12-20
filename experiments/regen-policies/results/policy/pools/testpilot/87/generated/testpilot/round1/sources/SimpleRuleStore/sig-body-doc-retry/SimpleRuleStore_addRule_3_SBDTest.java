package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.junit.Assert;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.Supplier;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, Supplier)}.
 */
public class SimpleRuleStore_addRule_3_SBDTest {

    @Test
    public void testAddRule() {
        // Arrange
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);
        ElementSelector selector = new ElementSelector("testPattern");

        // Create a mock Action that will be returned by the supplier
        Action mockAction = Mockito.mock(Action.class);
        Supplier<Action> firstSupplier = () -> mockAction;
        Supplier<Action> secondSupplier = () -> Mockito.mock(Action.class);

        // Act – add the first rule
        store.addRule(selector, firstSupplier);

        // Assert – the rule is stored and can be retrieved via getAction
        Action retrievedAction = store.getAction(selector);
        Assert.assertSame("The stored action should be the one supplied by the first supplier",
                mockAction, retrievedAction);

        // Act & Assert – adding a rule with the same selector must fail
        IllegalStateException thrown = Assert.assertThrows(
                IllegalStateException.class,
                () -> store.addRule(selector, secondSupplier));

        assertThat(thrown.getMessage(),
                Matchers.containsString("already has an associated action supplier"));
    }
}
