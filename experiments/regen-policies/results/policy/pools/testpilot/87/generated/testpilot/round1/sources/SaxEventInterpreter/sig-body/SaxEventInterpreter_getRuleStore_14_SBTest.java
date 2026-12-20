package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.action.NOPAction;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link SaxEventInterpreter#getRuleStore()}.
 */
public class SaxEventInterpreter_getRuleStore_14_SBTest {

    @Test
    public void testGetRuleStore() {
        // Create the interpreter instance.
        SaxEventInterpreter interpreter = new SaxEventInterpreter();

        // By default the rule store should be null.
        assertNull("RuleStore should be null before it is set", interpreter.getRuleStore());

        // Create a mock RuleStore and assign it.
        RuleStore mockStore = Mockito.mock(RuleStore.class);
        interpreter.setRuleStore(mockStore);

        // Verify that the getter returns the same instance that was set.
        assertSame("getRuleStore should return the RuleStore that was set", mockStore, interpreter.getRuleStore());
    }
}
