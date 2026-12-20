package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import java.util.Map;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SimpleRuleStore_addRule_2_STest {

    @Test
    public void testAddRule() throws Exception {
        // Arrange: create the store and the objects needed for the rule
        SimpleRuleStore ruleStore = new SimpleRuleStore();
        ElementSelector selector = new ElementSelector("test");

        Supplier<Action> actionSupplier = () -> new Action() {
            @Override
            public void begin(InterpretationContext ic, String name, Attributes attributes) {
                // no‑op for test
            }

            @Override
            public void end(InterpretationContext ic, String name) {
                // no‑op for test
            }
        };

        // Act: add the rule
        ruleStore.addRule(selector, actionSupplier);

        // Assert: the internal map now contains the selector and the exact supplier instance
        Field mapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Supplier<Action>> internalMap = (Map<ElementSelector, Supplier<Action>>) mapField.get(ruleStore);

        assertThat("Rule map should contain the selector after addRule", internalMap, hasKey(selector));
        assertSame("Stored supplier should be the same instance supplied", actionSupplier, internalMap.get(selector));

        // Additionally verify that the supplier actually creates an Action instance
        Action createdAction = internalMap.get(selector).get();
        assertNotNull("Supplier should produce a non‑null Action", createdAction);
        assertThat("Created object should be an instance of Action", createdAction, instanceOf(Action.class));
    }
}
