package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.ContextBase;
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
 * The original test failed because {@link SimpleRuleStore} now requires a {@link ch.qos.logback.core.Context}
 * in its constructor and its {@code addRule} method expects an {@link ElementSelector} together with a
 * {@link java.util.function.Supplier} of {@link Action}. This version adapts to the current API.
 */
public class SimpleRuleStore_toString_10_SBTest {

    @Test
    public void testToString() {
        // SimpleRuleStore now needs a Context; ContextBase is a minimal implementation.
        SimpleRuleStore store = new SimpleRuleStore(new ContextBase());

        // Verify the representation when no rules have been added.
        String emptyRepresentation = store.toString();
        assertEquals("SimpleRuleStore ( rules = {}  )", emptyRepresentation);

        // Add a rule and verify that the string reflects the new content.
        Action mockAction = Mockito.mock(Action.class);
        // ElementSelector is the type expected by addRule; it can be built from the pattern string.
        ElementSelector selector = new ElementSelector("myPattern");
        Supplier<Action> supplier = () -> mockAction;
        store.addRule(selector, supplier);

        String representation = store.toString();

        // The string must start with the fixed prefix.
        assertThat(representation, Matchers.startsWith("SimpleRuleStore ( rules = "));
        // It must contain the pattern we added (the mock's toString is unpredictable, so we only check the key part).
        assertThat(representation, Matchers.containsString("{myPattern="));
        // It must end with the expected suffix (two spaces before the closing parenthesis).
        assertThat(representation, Matchers.endsWith("  )"));
    }
}
