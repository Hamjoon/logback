package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, String)}.
 */
public class SimpleRuleStore_addRule_3_SBTest {

    @Test
    public void testAddRule() {
        // -----------------------------------------------------------------
        // Arrange – create a SimpleRuleStore with a mocked Context
        // -----------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();
        Context mockContext = Mockito.mock(Context.class);
        store.setContext(mockContext);

        // -----------------------------------------------------------------
        // Act – add a rule using a valid Action class name
        // -----------------------------------------------------------------
        ElementSelector validSelector = new ElementSelector("valid");
        String validClassName = "ch.qos.logback.core.joran.action.NOPAction"; // a real Action implementation
        store.addRule(validSelector, validClassName);

        // -----------------------------------------------------------------
        // Assert – the rule should be present and the Action instantiated
        // -----------------------------------------------------------------
        Action validAction = store.getAction(validSelector);
        assertNotNull("Action should be added for a valid class name", validAction);
        assertThat(validAction, instanceOf(Action.class));

        // -----------------------------------------------------------------
        // Act – add a rule using an invalid (non‑existent) class name
        // -----------------------------------------------------------------
        ElementSelector invalidSelector = new ElementSelector("invalid");
        String invalidClassName = "non.existent.FooBar";
        store.addRule(invalidSelector, invalidClassName);

        // -----------------------------------------------------------------
        // Assert – no rule should be added and no exception should be thrown
        // -----------------------------------------------------------------
        Action invalidAction = store.getAction(invalidSelector);
        assertNull("No Action should be added for an invalid class name", invalidAction);
    }
}
