package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.function.Supplier;

/**
 * Tests the {@link SimpleRuleStore#toString()} implementation.
 */
public class SimpleRuleStore_toString_10_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a store with a Context and add a single rule
        Context context = new ContextBase();
        SimpleRuleStore store = new SimpleRuleStore(context);

        Action mockAction = Mockito.mock(Action.class);
        String pattern = "myPattern";

        // ElementSelector is the key type used by SimpleRuleStore
        ElementSelector selector = new ElementSelector(pattern);
        Supplier<Action> actionSupplier = () -> mockAction;

        store.addRule(selector, actionSupplier);

        // Act: obtain the string representation
        String result = store.toString();

        // Assert: the format must follow the implementation contract
        assertNotNull("toString() must not return null", result);
        // must start with the fixed prefix
        assertTrue("Result should start with the expected prefix",
                result.startsWith("SimpleRuleStore ( rules = "));
        // must contain the pattern we added
        assertTrue("Result should contain the added pattern",
                result.contains(pattern + "="));
        // must end with the two‑space TAB followed by a closing parenthesis
        assertTrue("Result should end with the expected suffix",
                result.endsWith("  )"));
    }
}
