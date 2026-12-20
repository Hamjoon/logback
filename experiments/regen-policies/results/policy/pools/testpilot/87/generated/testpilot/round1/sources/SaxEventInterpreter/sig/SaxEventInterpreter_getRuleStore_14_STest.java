package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a mock RuleStore and a real Context
        Context context = new ContextBase();
        RuleStore mockRuleStore = Mockito.mock(RuleStore.class);

        // Act: instantiate the interpreter with the mock RuleStore
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context, mockRuleStore);

        // Assert: getRuleStore should return the same instance that was supplied
        assertSame("The RuleStore returned by getRuleStore() should be the same instance passed to the constructor",
                mockRuleStore, interpreter.getRuleStore());
    }
}
