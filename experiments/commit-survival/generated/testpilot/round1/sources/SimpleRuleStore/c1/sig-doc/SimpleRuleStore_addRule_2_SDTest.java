package ch.qos.logback.core.joran.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SimpleRuleStore;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_2_SDTest {

    @Test
    public void testAddRule() throws Exception {
        // Arrange – create a rule store and give it a mock Context
        SimpleRuleStore store = new SimpleRuleStore();
        Context mockContext = Mockito.mock(Context.class);
        store.setContext(mockContext);

        // Create a selector that will be used as the rule key
        ElementSelector selector = new ElementSelector("test");

        // Mock an Action and a Supplier<Action>
        Action mockAction = Mockito.mock(Action.class);
        @SuppressWarnings("unchecked")
        Supplier<Action> mockSupplier = Mockito.mock(Supplier.class);
        Mockito.when(mockSupplier.get()).thenReturn(mockAction);

        // Act – add the rule
        store.addRule(selector, mockSupplier);

        // Assert – the supplier must have been invoked exactly once
        Mockito.verify(mockSupplier, Mockito.times(1)).get();

        // The Action supplied must have received the store's Context
        Mockito.verify(mockAction, Mockito.times(1)).setContext(mockContext);

        // The internal rule map must contain the selector as a key
        Field mapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, ?> ruleMap = (Map<ElementSelector, ?>) mapField.get(store);
        assertTrue("Rule map should contain the selector after addRule", ruleMap.containsKey(selector));
    }
}
