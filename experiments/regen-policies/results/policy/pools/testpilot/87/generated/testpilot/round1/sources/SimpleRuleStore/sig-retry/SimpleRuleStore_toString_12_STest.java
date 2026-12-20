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
 * <p>The original test failed because {@link SimpleRuleStore} no longer has a
 * no‑arg constructor and its {@code addRule} method now expects an
 * {@link ElementSelector} together with a {@link Supplier} of {@link Action}.
 * This version creates a mock {@link Context}, builds an {@link ElementSelector}
 * from the string path and supplies the mocked {@link Action} via a lambda.</p>
 */
public class SimpleRuleStore_toString_12_STest {

    @Test
    public void testToString() {
        // Create a mock Context required by SimpleRuleStore's constructor.
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // Verify the empty representation.
        assertEquals("{}", store.toString());

        // Add a rule using the new API (ElementSelector + Supplier<Action>).
        Action mockAction = Mockito.mock(Action.class);
        ElementSelector selector = new ElementSelector("root/child");
        Supplier<Action> actionSupplier = () -> mockAction;
        store.addRule(selector, actionSupplier);

        // The string representation should now contain the selector's pattern.
        String representation = store.toString();
        assertThat(representation, Matchers.containsString("root/child"));
    }
}
