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
 * Test for {@link SimpleRuleStore#toString()}.
 */
public class SimpleRuleStore_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a rule store with a mocked Context and add a single rule
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(mockContext);

        Action mockAction = Mockito.mock(Action.class);
        String elementPath = "myElement";

        // ElementSelector has a public constructor that accepts the element path string
        ElementSelector selector = new ElementSelector(elementPath);

        // addRule expects a Supplier<Action>
        Supplier<Action> actionSupplier = () -> mockAction;
        ruleStore.addRule(selector, actionSupplier);

        // Act: obtain the string representation
        String result = ruleStore.toString();

        // Assert: the result should be non‑null and contain the element path we added
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the element path", result,
                Matchers.containsString(elementPath));
    }
}
