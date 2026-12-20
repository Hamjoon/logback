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
 * Fixed test for {@link SimpleRuleStore#toString()}.
 *
 * <p>The original test failed because {@code SimpleRuleStore} requires a {@code Context}
 * in its constructor and its {@code addRule} method expects an {@code ElementSelector}
 * together with a {@code Supplier<Action>} (or a {@code String} for the class name).
 * This version creates the necessary objects using Mockito and the proper API.</p>
 */
public class SimpleRuleStore_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a SimpleRuleStore with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // Mock an Action that will be supplied to the rule store
        Action mockAction = Mockito.mock(Action.class);
        String elementPath = "myElement";

        // Create the selector expected by SimpleRuleStore and add the rule using a Supplier
        ElementSelector selector = new ElementSelector(elementPath);
        Supplier<Action> actionSupplier = () -> mockAction;
        store.addRule(selector, actionSupplier);

        // Act: obtain the string representation
        String result = store.toString();

        // Assert: the result should not be null and must contain the element path
        assertNotNull("toString() should not return null", result);
        assertThat("toString() should contain the element path",
                result, Matchers.containsString(elementPath));

        // Verify that the class name of the stored action appears in the string representation
        assertThat("toString() should contain the action's class name",
                result, Matchers.containsString(mockAction.getClass().getName()));
    }
}
