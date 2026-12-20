package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 tests for {@link NewRuleAction}.
 *
 * The tests verify:
 * <ul>
 *   <li>that {@code begin()} correctly resets the {@code inError} flag,</li>
 *   <li>behaviour when required attributes are missing,</li>
 *   <li>the happy path (both attributes supplied and no exception),</li>
 *   <li>handling of an exception thrown while adding a rule.</li>
 * </ul>
 *
 * No mocking frameworks are used – real Logback objects are instantiated.
 */
public class NewRuleActionTest {

    /** Helper to create a minimal {@link Context}. */
    private Context createContext() {
        return new ContextBase();
    }

    /** Helper to create a {@link SaxEventInterpretationContext} with a standard interpreter. */
    private SaxEventInterpretationContext createInterpretationContext(Context ctx) {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx);
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /** Helper to create an {@link AttributesImpl} populated with the given values. */
    private AttributesImpl attrs(String pattern, String actionClass) {
        AttributesImpl a = new AttributesImpl();
        if (pattern != null) {
            a.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", pattern);
        }
        if (actionClass != null) {
            a.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", actionClass);
        }
        return a;
    }

    /** A {@link RuleStore} implementation whose {@code addRule} always throws an exception. */
    private static class ThrowingRuleStore implements RuleStore {
        @Override
        public void addRule(ElementSelector selector, String actionClassName) {
            throw new RuntimeException("simulated failure");
        }

        // The remaining RuleStore methods are not used by NewRuleAction.
        // Providing empty implementations satisfies the compiler.
        @Override public void clear() {}
        @Override public void addRule(ElementSelector selector, Class<?> actionClass) {}
        @Override public void addInstanceRule(ElementSelector selector, Object action) {}
        @Override public void addInstanceRule(ElementSelector selector, Class<?> actionClass) {}
        @Override public void addRule(ElementSelector selector, Object action) {}
        @Override public void addRule(ElementSelector selector, Class<?> actionClass, int depth) {}
        @Override public void addInstanceRule(ElementSelector selector, Object action, int depth) {}
    }

    /** A {@link SaxEventInterpreter} that returns the {@link ThrowingRuleStore}. */
    private static class ThrowingSaxEventInterpreter extends SaxEventInterpreter {
        public ThrowingSaxEventInterpreter(Context ctx) {
            super(ctx);
        }

        @Override
        public RuleStore getRuleStore() {
            return new ThrowingRuleStore();
        }
    }

    /** A {@link SaxEventInterpretationContext} that uses the {@link ThrowingSaxEventInterpreter}. */
    private SaxEventInterpretationContext createThrowingInterpretationContext(Context ctx) {
        ThrowingSaxEventInterpreter interpreter = new ThrowingSaxEventInterpreter(ctx);
        return new SaxEventInterpretationContext(ctx, interpreter);
    }

    /** Test that {@code begin()} clears a previously set error flag. */
    @Test
    public void testBeginResetsErrorFlag() {
        Context ctx = createContext();
        SaxEventInterpretationContext ec = createInterpretationContext(ctx);
        NewRuleAction action = new NewRuleAction();

        // Simulate a previous error.
        action.inError = true;

        // Supply valid attributes – we expect no error after the call.
        action.begin(ec, "newRule", attrs("somePattern", "java.lang.String"));
        assertFalse("inError should be cleared at the start of begin()", action.inError);
    }

    /** Test that missing 'pattern' attribute puts the action into error state. */
    @Test
    public void testBeginMissingPattern() {
        Context ctx = createContext();
        SaxEventInterpretationContext ec = createInterpretationContext(ctx);
        NewRuleAction action = new NewRuleAction();

        // No pattern attribute, actionClass is present.
        action.begin(ec, "newRule", attrs(null, "java.lang.String"));
        assertTrue("Missing pattern should set inError to true", action.inError);
    }

    /** Test that missing 'actionClass' attribute puts the action into error state. */
    @Test
    public void testBeginMissingActionClass() {
        Context ctx = createContext();
        SaxEventInterpretationContext ec = createInterpretationContext(ctx);
        NewRuleAction action = new NewRuleAction();

        // Pattern attribute is present, actionClass is missing.
        action.begin(ec, "newRule", attrs("somePattern", null));
        assertTrue("Missing actionClass should set inError to true", action.inError);
    }

    /** Test the happy path – both attributes present and no exception thrown. */
    @Test
    public void testBeginSuccess() {
        Context ctx = createContext();
        SaxEventInterpretationContext ec = createInterpretationContext(ctx);
        NewRuleAction action = new NewRuleAction();

        // Both attributes are valid.
        action.begin(ec, "newRule", attrs("somePattern", "java.lang.String"));
        assertFalse("Valid attributes should leave inError false", action.inError);
    }

    /** Test that an exception while adding a rule is caught and results in an error state. */
    @Test
    public void testBeginExceptionDuringAddRule() {
        Context ctx = createContext();
        SaxEventInterpretationContext ec = createThrowingInterpretationContext(ctx);
        NewRuleAction action = new NewRuleAction();

        // Both attributes are present, but the underlying RuleStore will throw.
        action.begin(ec, "newRule", attrs("somePattern", "java.lang.String"));
        assertTrue("Exception from RuleStore should set inError to true", action.inError);
    }

    /** The {@code end()} method is a no‑op; ensure it does not change the error flag. */
    @Test
    public void testEndDoesNotAlterState() {
        Context ctx = createContext();
        SaxEventInterpretationContext ec = createInterpretationContext(ctx);
        NewRuleAction action = new NewRuleAction();

        // Simulate a prior error.
        action.inError = true;
        action.end(ec, "newRule");
        assertTrue("end() must not modify inError flag", action.inError);
    }

    /** The {@code finish()} method is also a no‑op; verify it leaves state untouched. */
    @Test
    public void testFinishDoesNotAlterState() {
        Context ctx = createContext();
        SaxEventInterpretationContext ec = createInterpretationContext(ctx);
        NewRuleAction action = new NewRuleAction();

        // Simulate a prior error.
        action.inError = true;
        action.finish(ec);
        assertTrue("finish() must not modify inError flag", action.inError);
    }
}
