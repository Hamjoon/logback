package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.classic.LoggerContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.function.Supplier;

/**
 * Tests for {@link SimpleRuleStore#toString()}.
 */
public class SimpleRuleStore_toString_12_STest {

    @Test
    public void testToString() {
        // SimpleRuleStore requires a Context in its constructor.
        LoggerContext context = new LoggerContext();
        SimpleRuleStore store = new SimpleRuleStore(context);

        // Verify that an empty store does not contain a known element name.
        String emptyRepresentation = store.toString();
        assertThat(emptyRepresentation, Matchers.not(Matchers.containsString("myElement")));

        // Add a rule with a mock Action.  The current API expects an ElementSelector
        // and a Supplier<Action>.
        Action mockAction = Mockito.mock(Action.class);
        ElementSelector selector = new ElementSelector("myElement");
        Supplier<Action> actionSupplier = () -> mockAction;
        store.addRule(selector, actionSupplier);

        // The string representation should now contain the element selector we added.
        String populatedRepresentation = store.toString();
        assertThat(populatedRepresentation, Matchers.containsString("myElement"));

        // It should also contain some indication of the Action class (the mock's class name).
        assertThat(populatedRepresentation,
                Matchers.containsString(mockAction.getClass().getSimpleName()));
    }
}
