package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange – create a minimal ContextAware needed by SaxEventInterpreter
        Context context = new ContextBase();
        ContextAwareImpl ca = new ContextAwareImpl(context, "test-interpreter");
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ca);

        // Act – obtain the RuleStore
        RuleStore ruleStore = interpreter.getRuleStore();

        // Assert – the RuleStore must be non‑null and of the expected type
        assertNotNull("RuleStore should not be null", ruleStore);
        assertThat(ruleStore, instanceOf(RuleStore.class));

        // The store should initially contain no rules
        assertTrue("RuleStore should be empty initially", ruleStore.getAllRules().isEmpty());

        // Add a rule and verify that it is stored correctly
        Action nop = new NOPAction();
        nop.setContext(context);
        ruleStore.addRule("testElement", nop);

        Action retrieved = ruleStore.getAction("testElement");
        assertNotNull("Retrieved action should not be null", retrieved);
        assertThat(retrieved, sameInstance(nop));
    }
}
