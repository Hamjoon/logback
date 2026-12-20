package ch.qos.logback.core.joran.spi;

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
        SimpleRuleStore store = new SimpleRuleStore();
        ElementSelector selector = new ElementSelector("testPattern");

        Supplier<Action> firstSupplier = () -> Mockito.mock(Action.class);
        Supplier<Action> secondSupplier = () -> Mockito.mock(Action.class);

        // Act – add the first rule
        store.addRule(selector, firstSupplier);

        // Assert – the rule is stored and can be retrieved
        Supplier<Action> retrievedSupplier = store.getRule(selector);
        Assert.assertSame("The stored supplier should be the one that was added", firstSupplier, retrievedSupplier);

        // Act & Assert – adding a rule with the same selector must fail
        IllegalStateException thrown = Assert.assertThrows(
                IllegalStateException.class,
                () -> store.addRule(selector, secondSupplier));

        assertThat(thrown.getMessage(),
                Matchers.containsString("already has an associated action supplier"));
    }
}
