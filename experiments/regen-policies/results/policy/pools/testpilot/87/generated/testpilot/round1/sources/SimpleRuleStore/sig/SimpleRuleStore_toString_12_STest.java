package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SimpleRuleStore_toString_12_STest {

    @Test
    public void testToString() {
        // Create a fresh SimpleRuleStore and verify its empty representation.
        SimpleRuleStore store = new SimpleRuleStore();
        assertEquals("{}", store.toString());

        // Add a rule and verify that the element path appears in the string representation.
        Action mockAction = Mockito.mock(Action.class);
        store.addRule("root/child", mockAction);
        String representation = store.toString();

        // The toString() should contain the key we added.
        assertThat(representation, Matchers.containsString("root/child"));
    }
}
