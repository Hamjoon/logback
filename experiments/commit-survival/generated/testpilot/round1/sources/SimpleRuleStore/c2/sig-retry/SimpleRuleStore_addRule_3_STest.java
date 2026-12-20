package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests for {@link SimpleRuleStore#addRule(ElementSelector, String)}.
 */
public class SimpleRuleStore_addRule_3_STest {

    @Test
    public void testAddRule() {
        // Arrange – create a rule store and a dummy context (required by SimpleRuleStore)
        Context dummyContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(dummyContext);

        // First rule
        ElementSelector selector = new ElementSelector("test");
        String firstAction = "ch.qos.logback.core.joran.action.NOPAction";

        // Act – add the first rule
        store.addRule(selector, firstAction);

        // Assert – the rule map contains exactly the added rule
        Map<ElementSelector, String> ruleMap = store.getInstanceMap();
        assertNotNull("Rule map should not be null after adding a rule", ruleMap);
        assertThat("Rule map should contain exactly one entry", ruleMap.size(), Matchers.is(1));
        assertThat("Stored action class name should match the one added",
                ruleMap.get(selector), Matchers.is(firstAction));

        // Act – add a second rule with the same selector but a different action class
        String secondAction = "ch.qos.logback.core.joran.action.NOPAction2";
        store.addRule(selector, secondAction);

        // Assert – the map still contains a single entry and the value has been replaced
        assertThat("Rule map should still contain exactly one entry after replacement",
                ruleMap.size(), Matchers.is(1));
        assertThat("Stored action class name should be the most recently added one",
                ruleMap.get(selector), Matchers.is(secondAction));
    }
}
