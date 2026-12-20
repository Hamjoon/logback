package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext; // will be satisfied by the stub below
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_3_SDTest {

    /**
     * Verify that {@link SimpleRuleStore#addRule(ElementSelector, Supplier)} stores the rule
     * and that the supplied {@link Action} receives the {@link Context} of the store.
     */
    @Test
    public void testAddRule() throws Exception {
        // Arrange – create a rule store and give it a mock Context
        Context mockContext = Mockito.mock(Context.class);
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // a selector that will be used as the key
        ElementSelector selector = new ElementSelector("myElement");

        // a supplier that creates a fresh Action instance
        Supplier<Action> originalSupplier = () -> new Action() {
            @Override
            public void begin(InterpretationContext ic, String name, org.xml.sax.Attributes attributes) {
                // no‑op
            }

            @Override
            public void end(InterpretationContext ic, String name) {
                // no‑op
            }
        };

        // Act – add the rule to the store
        store.addRule(selector, originalSupplier);

        // Use reflection to obtain the private rule map
        Field mapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Supplier<Action>> ruleMap =
                (Map<ElementSelector, Supplier<Action>>) mapField.get(store);

        // Assert – the selector is present
        assertTrue("Rule map should contain the selector after addRule", ruleMap.containsKey(selector));

        // Retrieve the supplier that the store actually kept
        Supplier<Action> storedSupplier = ruleMap.get(selector);
        assertNotNull("Stored supplier must not be null", storedSupplier);

        // The Action produced by the stored supplier must have the store's Context set
        Action actionFromStore = storedSupplier.get();
        assertSame("Action's context must be the store's context", mockContext, actionFromStore.getContext());

        // For sanity, the original supplier (outside the store) should NOT have the context set
        Action actionFromOriginal = originalSupplier.get();
        assertNull("Action created directly from original supplier should have no context", actionFromOriginal.getContext());
    }
}

/**
 * Minimal stub for {@code InterpretationContext} to allow the test to compile when the
 * real class is not present on the class‑path.
 */
class InterpretationContext {
    // No implementation needed for the purposes of this test.
}
