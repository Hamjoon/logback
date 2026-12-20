package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleRuleStore_addRule_3_STest {

    @Test
    public void testAddRule() throws Exception {
        // Arrange
        Context context = Mockito.mock(Context.class);
        SimpleRuleStore ruleStore = new SimpleRuleStore(context);
        ElementSelector selector = new ElementSelector("test");

        Supplier<Action> supplier1 = () -> Mockito.mock(Action.class);
        Supplier<Action> supplier2 = () -> Mockito.mock(Action.class);

        // Act – first addition
        ruleStore.addRule(selector, supplier1);

        // Use reflection to inspect the private rule map
        Field mapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Supplier<Action>> ruleMap =
                (Map<ElementSelector, Supplier<Action>>) mapField.get(ruleStore);

        // Assert – the map contains the first supplier
        assertThat("Rule map should contain the selector after first add",
                ruleMap, hasEntry(selector, supplier1));

        // Act – second addition with the same selector (should replace)
        ruleStore.addRule(selector, supplier2);

        // Assert – the map now contains the second supplier
        assertThat("Rule map should replace the supplier for the same selector",
                ruleMap, hasEntry(selector, supplier2));
        assertThat("The supplier stored must be exactly the second one",
                ruleMap.get(selector), is(supplier2));
    }
}
