package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, Supplier)}.
 */
public class SimpleRuleStore_addRule_3_SBDTest {

    @Test
    public void testAddRule() {
        // Arrange
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);
        ElementSelector selector = new ElementSelector("myElement");
        Supplier<Action> actionSupplier = () -> Mockito.mock(Action.class);

        // Act – first addition should succeed without exception
        ruleStore.addRule(selector, actionSupplier);

        // Assert – adding the same selector again must fail with IllegalStateException
        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> ruleStore.addRule(selector, actionSupplier));

        assertThat(thrown.getMessage(), containsString("already has an associated action supplier"));
    }
}
