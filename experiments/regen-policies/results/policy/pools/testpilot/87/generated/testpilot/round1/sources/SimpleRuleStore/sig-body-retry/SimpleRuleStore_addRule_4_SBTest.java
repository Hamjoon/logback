package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.NOPAction;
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
     * instantiates a valid {@link NOPAction} class and does **not** record any error status.
     * Because the original implementation has the call to {@code addRule(elementSelector, action)}
     * commented out, the internal rule map remains empty after the call.
     */
    @Test
    public void testAddRule() throws Exception {
        // Arrange ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        // SimpleRuleStore requires a Context in its constructor
        SimpleRuleStore store = new SimpleRuleStore(mockContext);

        // Act ----------------------------------------------------------------
        ElementSelector selector = new ElementSelector("dummy");
        // Use a concrete Action implementation that has a public no‑arg constructor
        store.addRule(selector, NOPAction.class.getName());

        // Assert -------------------------------------------------------------
        // 1. No error status should have been added to the store's StatusManager
        assertTrue("Expected no error statuses",
                store.getStatusManager().getCopyOfStatusList().isEmpty());

        // 2. The internal rule map must still be empty because the call that would
        //    store the rule is commented out in the source under test.
        Field ruleMapField = SimpleRuleStore.class.getDeclaredField("ruleMap");
        ruleMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<ElementSelector, Object> ruleMap = (Map<ElementSelector, Object>) ruleMapField.get(store);
        assertTrue("Rule map should be empty after addRule", ruleMap.isEmpty());

        // 3. The method completed without throwing, which implies that
        //    OptionHelper.instantiateByClassName succeeded in creating the Action.
    }
}
