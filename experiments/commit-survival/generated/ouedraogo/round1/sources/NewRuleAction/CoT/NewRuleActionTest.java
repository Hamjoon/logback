package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NewRuleAction}.
 *
 * The tests focus on the validation logic performed in {@link NewRuleAction#begin}
 * because the successful rule‑addition path depends on internal Logback components
 * (RuleStore, SaxEventInterpreter, …) that are not part of the public API provided
 * for this exercise.  To be able to inspect the error handling without using mocks,
 * a small test subclass overrides {@code addError} and records the last error
 * message.
 *
 * Edge‑cases covered:
 * <ul>
 *   <li>Missing {@code pattern} attribute (null or empty string)</li>
 *   <li>Missing {@code actionClass} attribute (null or empty string)</li>
 *   <li>Verification that the {@code inError} flag is set correctly</li>
 *   <li>Ensuring that {@code end} and {@code finish} do not throw</li>
 * </ul>
 */
public class NewRuleActionTest {

    /**
     * A thin wrapper that records calls to {@code addError} so that the tests can
     * assert on the exact message produced by {@link NewRuleAction}.
     */
    private static class TestableNewRuleAction extends NewRuleAction {
        String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
            // Do not delegate to super – the super implementation expects a real
            // Context/StatusManager which we deliberately avoid in these unit tests.
        }

        @Override
        public void addInfo(String msg) {
            // suppress normal info logging – not needed for the tests
        }
    }

    /**
     * Minimal {@link SaxEventInterpretationContext} implementation that does not
     * require any real Logback infrastructure.  The constructor of the real class
     * only stores the supplied arguments; the {@code begin} method of
     * {@link NewRuleAction} returns early when the required attributes are missing,
     * therefore the interpreter is never consulted.
     */
    private static class DummySaxEventInterpretationContext extends SaxEventInterpretationContext {
        public DummySaxEventInterpretationContext() {
            super(null, null); // both Context and SaxEventInterpreter are irrelevant for our tests
        }
    }

    /** Helper to create an {@link Attributes} instance with the given values. */
    private Attributes makeAttributes(String pattern, String actionClass) {
        AttributesImpl attrs = new AttributesImpl();
        // pattern attribute (may be null)
        if (pattern != null) {
            attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", pattern);
        } else {
            attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", null);
        }
        // actionClass attribute (may be null)
        if (actionClass != null) {
            attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", actionClass);
        } else {
            attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", null);
        }
        return attrs;
    }

    @Test
    public void testBegin_MissingPatternAttribute() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        Attributes attrs = makeAttributes(null, "some.package.SomeAction");

        action.begin(new DummySaxEventInterpretationContext(), "newRule", attrs);

        assertTrue("inError should be true when pattern attribute is missing", action.inError);
        assertEquals("No 'pattern' attribute in <newRule>", action.lastErrorMessage);
    }

    @Test
    public void testBegin_EmptyPatternAttribute() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        Attributes attrs = makeAttributes("", "some.package.SomeAction");

        action.begin(new DummySaxEventInterpretationContext(), "newRule", attrs);

        assertTrue("inError should be true when pattern attribute is empty", action.inError);
        assertEquals("No 'pattern' attribute in <newRule>", action.lastErrorMessage);
    }

    @Test
    public void testBegin_MissingActionClassAttribute() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        Attributes attrs = makeAttributes("some.pattern", null);

        action.begin(new DummySaxEventInterpretationContext(), "newRule", attrs);

        assertTrue("inError should be true when actionClass attribute is missing", action.inError);
        assertEquals("No 'actionClass' attribute in <newRule>", action.lastErrorMessage);
    }

    @Test
    public void testBegin_EmptyActionClassAttribute() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        Attributes attrs = makeAttributes("some.pattern", "");

        action.begin(new DummySaxEventInterpretationContext(), "newRule", attrs);

        assertTrue("inError should be true when actionClass attribute is empty", action.inError);
        assertEquals("No 'actionClass' attribute in <newRule>", action.lastErrorMessage);
    }

    @Test
    public void testEnd_DoesNotThrow() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        // The end method is empty; we simply verify that invoking it does not raise an exception.
        action.end(new DummySaxEventInterpretationContext(), "newRule");
    }

    @Test
    public void testFinish_DoesNotThrow() {
        TestableNewRuleAction action = new TestableNewRuleAction();
        // The finish method is empty; we simply verify that invoking it does not raise an exception.
        action.finish(new DummySaxEventInterpretationContext());
    }
}
