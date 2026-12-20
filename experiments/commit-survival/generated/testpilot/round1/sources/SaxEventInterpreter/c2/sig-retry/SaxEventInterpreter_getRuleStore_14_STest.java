package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

/**
 * Test that {@link SaxEventInterpreter#getRuleStore()} returns the exact {@link RuleStore}
 * instance supplied to the constructor.
 *
 * The original test failed because:
 * <ul>
 *   <li> {@code BasicRuleStore} is not available in the classpath of the kata.</li>
 *   <li> {@link SaxEventInterpreter} requires additional constructor arguments
 *        (an {@link ElementPath} and a {@code List<SaxEvent>}) which were omitted.</li>
 * </ul>
 *
 * This fixed version supplies a minimal {@link RuleStore} implementation via an anonymous
 * class, creates the required {@link ElementPath} and passes an empty event list.
 */
public class SaxEventInterpreter_getRuleStore_14_STest {

    @Test
    public void testGetRuleStore() {
        // Arrange: create a context and a minimal RuleStore implementation
        Context context = new ContextBase();

        RuleStore ruleStore = new RuleStore() {
            // The methods below are part of the RuleStore contract.
            // For the purpose of this test they can be no‑ops or return null.
            @Override
            public void addRule(ElementPath elementPath, Action action) { }

            @Override
            public Action getAction(ElementPath elementPath) { return null; }

            @Override
            public void addInstanceRule(ElementPath elementPath, Action action) { }

            @Override
            public Action getInstanceAction(ElementPath elementPath) { return null; }

            @Override
            public void clear() { }
        };

        // Required additional constructor arguments
        ElementPath elementPath = new ElementPath();               // empty path
        List<SaxEvent> emptyEventList = Collections.emptyList();   // no events

        // Act: construct the interpreter with all required arguments
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                context,
                ruleStore,
                elementPath,
                emptyEventList
        );

        // Assert: the getter returns the exact instance supplied to the constructor
        assertSame(
                "SaxEventInterpreter#getRuleStore should return the RuleStore passed to the constructor",
                ruleStore,
                interpreter.getRuleStore()
        );
    }
}
