package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#toString()}.
 */
public class SimpleRuleStore_toString_12_STest {

    @Test
    public void testToString() {
        // Create an empty store and verify that it does not contain a known element name.
        SimpleRuleStore store = new SimpleRuleStore();
        String emptyRepresentation = store.toString();
        assertThat(emptyRepresentation, Matchers.not(Matchers.containsString("myElement")));

        // Add a rule with a mock Action.
        Action mockAction = Mockito.mock(Action.class);
        store.addRule("myElement", mockAction);

        // The string representation should now contain the element path we added.
        String populatedRepresentation = store.toString();
        assertThat(populatedRepresentation, Matchers.containsString("myElement"));

        // It should also contain some indication of the Action class (the mock's class name).
        assertThat(populatedRepresentation,
                Matchers.containsString(mockAction.getClass().getSimpleName()));
    }
}
