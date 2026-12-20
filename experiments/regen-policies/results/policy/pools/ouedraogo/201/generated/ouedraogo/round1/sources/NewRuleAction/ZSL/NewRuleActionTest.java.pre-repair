/**
 * JUnit4 test suite for {@link ch.qos.logback.core.joran.action.NewRuleAction}.
 *
 * The tests cover the following scenarios:
 *
 * 1. Successful rule addition when both required attributes are present.
 * 2. Missing {@code pattern} attribute – the action should go into error state.
 * 3. Missing {@code actionClass} attribute – the action should go into error state.
 * 4. Exception thrown by the {@code RuleStore} while adding a rule – the action
 *    should catch the exception and go into error state.
 *
 * The test uses only the public APIs listed in the problem statement.
 * No external mocking frameworks are used for library classes; a tiny concrete
 * {@code TestRuleStore} implementation is provided instead.
 */
package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Before;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Minimal concrete {@link RuleStore} used for testing.
 */
class TestRuleStore implements RuleStore {

    /** Records the pairs that have been added. */
    static class Entry {
        final ElementSelector selector;
        final String actionClass;

        Entry(ElementSelector selector, String actionClass) {
            this.selector = selector;
            this.actionClass = actionClass;
        }
    }

    private final List<Entry> entries = new ArrayList<>();
    /** When true, {@link #addRule(ElementSelector, String)} throws a {@link RuntimeException}. */
    boolean failOnAdd = false;

    @Override
    public void addRule(ElementSelector selector, String actionClass) {
        if (failOnAdd) {
            throw new RuntimeException("simulated rule store failure");
        }
        entries.add(new Entry(selector, actionClass));
    }

    List<Entry> getEntries() {
        return entries;
    }
}

/**
 * Minimal concrete {@link SaxEventInterpreter} that returns our {@link TestRuleStore}.
 */
class TestSaxEventInterpreter extends SaxEventInterpreter {

    private final TestRuleStore ruleStore = new TestRuleStore();

    public TestSaxEventInterpreter() {
        // The real SaxEventInterpreter has a no‑arg constructor in Logback.
        // If a different constructor is required, this class can be adapted.
    }

    @Override
    public RuleStore getRuleStore() {
        return ruleStore;
    }
}

/**
 * Test suite for {@link NewRuleAction}.
 */
public class NewRuleActionTest {

    private NewRuleAction action;
    private SaxEventInterpretationContext ec;
    private TestSaxEventInterpreter interpreter;
    private TestRuleStore ruleStore;

    @Before
    public void setUp() {
        // Context is not needed for the behaviour we verify, so we pass {@code null}.
        // The constructor of SaxEventInterpretationContext only needs a Context and a
        // SaxEventInterpreter.
        interpreter = new TestSaxEventInterpreter();
        ruleStore = (TestRuleStore) interpreter.getRuleStore();
        ec = new SaxEventInterpretationContext(null, interpreter);
        action = new NewRuleAction();
    }

    /**
     * Helper that creates an {@link AttributesImpl} containing the given
     * {@code pattern} and {@code actionClass} values.
     */
    private AttributesImpl makeAttributes(String pattern, String actionClass) {
        AttributesImpl attrs = new AttributesImpl();
        if (pattern != null) {
            attrs.addAttribute("", Action.PATTERN_ATTRIBUTE,
                    Action.PATTERN_ATTRIBUTE, "CDATA", pattern);
        }
        if (actionClass != null) {
            attrs.addAttribute("", Action.ACTION_CLASS_ATTRIBUTE,
                    Action.ACTION_CLASS_ATTRIBUTE, "CDATA", actionClass);
        }
        return attrs;
    }

    @Test
    public void testBeginAddsRuleWhenAttributesAreValid() {
        String pattern = "myPattern";
        String actionClass = "my.package.MyAction";
        AttributesImpl attrs = makeAttributes(pattern, actionClass);

        action.begin(ec, "newRule", attrs);

        // No error should have been recorded.
        assertFalse("Action should not be in error state", action.inError);

        // The rule store must contain exactly one entry with the supplied values.
        assertEquals("Exactly one rule should have been added", 1, ruleStore.getEntries().size());
        TestRuleStore.Entry entry = ruleStore.getEntries().get(0);
        assertEquals("Pattern stored in selector must match", pattern, entry.selector.getPattern());
        assertEquals("Action class stored must match", actionClass, entry.actionClass);
    }

    @Test
    public void testBeginSetsErrorWhenPatternMissing() {
        String actionClass = "my.package.MyAction";
        // pattern attribute omitted (null)
        AttributesImpl attrs = makeAttributes(null, actionClass);

        action.begin(ec, "newRule", attrs);

        assertTrue("Action must be in error state when pattern is missing", action.inError);
        assertTrue("No rule should have been added", ruleStore.getEntries().isEmpty());
    }

    @Test
    public void testBeginSetsErrorWhenActionClassMissing() {
        String pattern = "myPattern";
        // actionClass attribute omitted (null)
        AttributesImpl attrs = makeAttributes(pattern, null);

        action.begin(ec, "newRule", attrs);

        assertTrue("Action must be in error state when actionClass is missing", action.inError);
        assertTrue("No rule should have been added", ruleStore.getEntries().isEmpty());
    }

    @Test
    public void testBeginCatchesExceptionFromRuleStore() {
        // Configure the rule store to throw an exception on addRule.
        ruleStore.failOnAdd = true;

        String pattern = "myPattern";
        String actionClass = "my.package.MyAction";
        AttributesImpl attrs = makeAttributes(pattern, actionClass);

        action.begin(ec, "newRule", attrs);

        // The action must have recorded an error.
        assertTrue("Action must be in error state when RuleStore throws", action.inError);
        // No entry should have been successfully stored.
        assertTrue("RuleStore should not contain any successful entries", ruleStore.getEntries().isEmpty());
    }

    @Test
    public void testEndDoesNothing() {
        // The end method is a no‑op; we simply verify that it does not throw.
        action.end(ec, "newRule");
    }

    @Test
    public void testFinishDoesNothing() {
        // The finish method is a no‑op; we simply verify that it does not throw.
        action.finish(ec);
    }
}
