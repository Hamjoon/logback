package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link SimpleRuleStore#toString()}.
 */
public class SimpleRuleStore_toString_10_STest {

    @Test
    public void testToString() {
        // Arrange: create a rule store and add a single rule
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        Action mockAction = Mockito.mock(Action.class);
        String elementPath = "myElement";

        ruleStore.addRule(elementPath, mockAction);

        // Act: obtain the string representation
        String result = ruleStore.toString();

        // Assert: the result should be non‑null and contain the element path we added
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the element path", result,
                Matchers.containsString(elementPath));
    }
}
