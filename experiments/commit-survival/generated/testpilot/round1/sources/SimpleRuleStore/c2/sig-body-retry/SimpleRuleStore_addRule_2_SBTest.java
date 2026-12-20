package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        ElementSelector selector = new ElementSelector("myElement");
        Supplier<Action> supplier = () -> Mockito.mock(Action.class);

        // Act – first addition should succeed without exception
        store.addRule(selector, supplier);

        // Assert – adding the same selector again must fail with IllegalStateException
        try {
            store.addRule(selector, supplier);
            fail("Expected IllegalStateException when adding a duplicate rule");
        } catch (IllegalStateException e) {
            // Verify that the exception message contains the selector description
            assertThat(e.getMessage(), Matchers.containsString(selector.toString()));
        }
    }
}
