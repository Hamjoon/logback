package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.BasicRuleStore;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;

public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a context and a rule store
        Context context = new ContextBase();
        RuleStore ruleStore = new BasicRuleStore();

        // Act: construct the interpreter with the rule store
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, ruleStore);

        // Assert: the getter returns the exact instance supplied to the constructor
        assertSame("SaxEventInterpreter#getRuleStore should return the RuleStore passed to the constructor",
                ruleStore, interpreter.getRuleStore());
    }
}
