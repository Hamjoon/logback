package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SimpleRuleStore_toString_12_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a SimpleRuleStore and add a single rule
        SimpleRuleStore store = new SimpleRuleStore();
        Action mockAction = Mockito.mock(Action.class);
        store.addRule("myElement", mockAction);

        // Act: obtain the string representation
        String result = store.toString();

        // Assert: verify that the format contains the expected fragments
        assertThat(result, Matchers.startsWith("SimpleRuleStore ( "));
        assertThat(result, Matchers.containsString("rules = {"));
        assertThat(result, Matchers.containsString("myElement="));
        assertThat(result, Matchers.endsWith(" )"));
    }
}
