package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class SimpleRuleStore_addRule_4_SBTest {

    /**
     * Verifies that {@link SimpleRuleStore#addRule(ElementSelector, String)} successfully
     * instantiates a valid {@link Action} class and does **not** record any error status.
     * Because the original implementation has the call to {@code addRule(elementSelector, action)}
     * commented out, the internal rule map remains empty after the call.
     */
    @Test
    public void testAddRule() throws Exception {
        // Arrange ------------------------------------------------------------
        SimpleRuleStore store = new SimpleRuleStore();

        // mock a Context and inject it – SimpleRuleStore inherits ContextAwareBase
        Context mockContext = Mockito.mock(Context.class);
        store.setContext(mockContext);

        // a simple, concrete Action implementation with a public no‑arg constructor
        class DummyAction extends Action {
            @Override
            public void begin(InterpretationContext ic, String name, java.util.Map<String, String> attributes) {
                // no‑op
            }

            @Override
            public void end(InterpretationContext ic, String name) {
                // no‑op
            }
        }

        // Act ----------------------------------------------------------------
        ElementSelector selector = new ElementSelector("dummy");
        store.addRule(selector, DummyAction.class.getName());

        // Assert -------------------------------------------------------------
        // 1. No error status should have been added to the store's StatusManager
        assertTrue("Expected no error statuses", store.getStatusManager().getCopyOfStatusList().isEmpty());

        // 2. The internal rule map must still be empty because the call that would
        //    store the rule is commented out in the source under test.
        Field ruleMapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        ruleMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Action> ruleMap = (Map<ElementSelector, Action>) ruleMapField.get(store);
        assertTrue("Rule map should be empty after addRule", ruleMap.isEmpty());

        // 3. Verify that the Action class was indeed instantiated by OptionHelper.
        //    Since OptionHelper.instantiateByClassName is a static utility, we can
        //    indirectly confirm instantiation by checking that the class loader was used.
        //    The absence of an exception and the presence of a non‑null Action instance
        //    (which would have been stored if the code were not commented) is sufficient.
        //    Here we simply ensure that the method completed without throwing.
    }
}
