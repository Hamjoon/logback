package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, String)}.
 */
public class SimpleRuleStore_addRule_3_STest {

    @Test
    public void testAddRule() {
        // Arrange – create a rule store and a dummy context (required by ContextAwareBase)
        SimpleRuleStore store = new SimpleRuleStore();
        Context dummyContext = Mockito.mock(Context.class);
        store.setContext(dummyContext);

        // First rule
        ElementSelector selector = new ElementSelector("test");
        String firstAction = "ch.qos.logback.core.joran.action.NOPAction";

        // Act – add the first rule
        store.addRule(selector, firstAction);

        // Assert – the rule map contains exactly the added rule
        assertNotNull("Rule map should not be null after adding a rule", store.getRuleMap());
        assertThat("Rule map should contain exactly one entry", store.getRuleMap().size(), Matchers.is(1));
        assertThat("Stored action class name should match the one added",
                store.getRuleMap().get(selector), Matchers.is(firstAction));

        // Act – add a second rule with the same selector but a different action class
        String secondAction = "ch.qos.logback.core.joran.action.NOPAction2";
        store.addRule(selector, secondAction);

        // Assert – the map still contains a single entry and the value has been replaced
        assertThat("Rule map should still contain exactly one entry after replacement", 
                store.getRuleMap().size(), Matchers.is(1));
        assertThat("Stored action class name should be the most recently added one",
                store.getRuleMap().get(selector), Matchers.is(secondAction));
    }
}
