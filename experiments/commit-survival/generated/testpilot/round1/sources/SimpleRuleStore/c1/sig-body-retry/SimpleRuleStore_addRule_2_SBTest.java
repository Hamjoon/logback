package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.junit.Assert;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.assertThrows;
import org.mockito.Mockito;

import java.util.function.Supplier;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, Supplier)}.
 */
public class SimpleRuleStore_addRule_2_SBTest {

    @Test
    public void testAddRule() {
        // Arrange
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(context);
        ElementSelector selector = new ElementSelector("test");
        Supplier<Action> supplier = () -> Mockito.mock(Action.class);

        // Act – first addition should succeed without exception
        store.addRule(selector, supplier);

        // Assert – adding the same selector again must fail with IllegalStateException
        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> store.addRule(selector, supplier));

        assertThat(thrown.getMessage(),
                Matchers.containsString("already has an associated action supplier"));
    }
}
