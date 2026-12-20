package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SimpleRuleStore_toString_10_SBTest {

    @Test
    public void testToString() {
        // Create a fresh store – its internal rule map should be empty.
        SimpleRuleStore store = new SimpleRuleStore();

        // Verify the representation when no rules have been added.
        String emptyRepresentation = store.toString();
        assertEquals("SimpleRuleStore ( rules = {}  )", emptyRepresentation);

        // Add a rule and verify that the string reflects the new content.
        Action mockAction = Mockito.mock(Action.class);
        store.addRule("myPattern", mockAction);

        String representation = store.toString();

        // The string must start with the fixed prefix.
        assertThat(representation, Matchers.startsWith("SimpleRuleStore ( rules = "));
        // It must contain the pattern we added (the mock's toString is unpredictable, so we only check the key part).
        assertThat(representation, Matchers.containsString("{myPattern="));
        // It must end with the expected suffix (two spaces before the closing parenthesis).
        assertThat(representation, Matchers.endsWith("  )"));
    }
}
