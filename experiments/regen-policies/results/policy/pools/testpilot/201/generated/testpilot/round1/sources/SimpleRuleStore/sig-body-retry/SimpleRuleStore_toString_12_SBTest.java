package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.Supplier;

/**
 * Fixed test for {@link SimpleRuleStore#toString()}.
 *
 * The original test failed because {@link SimpleRuleStore} now requires a {@link Context}
 * in its constructor and its {@code addRule} method expects an {@link ElementSelector}
 * together with a {@link Supplier} of {@link Action}.
 */
public class SimpleRuleStore_toString_12_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a SimpleRuleStore with a mocked Context and add a single rule
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        Action mockAction = Mockito.mock(Action.class);
        ElementSelector selector = new ElementSelector("myElement");
        Supplier<Action> actionSupplier = () -> mockAction;

        store.addRule(selector, actionSupplier);

        // Act: obtain the string representation
        String result = store.toString();

        // Assert: verify that the format contains the expected fragments
        assertThat(result, Matchers.startsWith("SimpleRuleStore ( "));
        assertThat(result, Matchers.containsString("rules = {"));
        assertThat(result, Matchers.containsString("myElement="));
        assertThat(result, Matchers.endsWith(" )"));
    }
}
