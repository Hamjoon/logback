package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class NewRuleActionTest {

    /**
     * Helper method that creates a minimal {@link SaxEventInterpretationContext}
     * instance.  The constructor of {@code SaxEventInterpretationContext} only
     * requires a {@link Context} and a {@link SaxEventInterpreter}.  For the
     * tests that verify the early‑error handling we do not need a real
     * interpreter, therefore {@code null} is acceptable.
     */
    private SaxEventInterpretationContext createContext() {
        // Both arguments are allowed to be {@code null} for the purpose of
        // exercising the early‑exit logic in {@link NewRuleAction#begin}.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verifies that when the required {@code pattern} attribute is missing,
     * {@code NewRuleAction.begin(...)} sets {@code inError} to {@code true}
     * and does not attempt to add a rule.
     */
    @Test
    public void testBegin_MissingPatternAttribute() {
        NewRuleAction action = new NewRuleAction();

        // Build attributes: pattern is empty, actionClass is a non‑empty string.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "   "); // all spaces → treated as missing
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "some.ActionClass");

        SaxEventInterpretationContext ctx = createContext();

        // Invoke the method under test.
        action.begin(ctx, "newRule", attrs);

        // The action must have recorded an error.
        assertTrue("inError should be true when pattern attribute is missing", action.inError);
    }

    /**
     * Verifies that when the required {@code actionClass} attribute is missing,
     * {@code NewRuleAction.begin(...)} sets {@code inError} to {@code true}
     * and does not attempt to add a rule.
     */
    @Test
    public void testBegin_MissingActionClassAttribute() {
        NewRuleAction action = new NewRuleAction();

        // Build attributes: pattern is a valid non‑empty string, actionClass is empty.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "some.pattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "   "); // all spaces → treated as missing

        SaxEventInterpretationContext ctx = createContext();

        // Invoke the method under test.
        action.begin(ctx, "newRule", attrs);

        // The action must have recorded an error.
        assertTrue("inError should be true when actionClass attribute is missing", action.inError);
    }

    /**
     * Verifies that when both required attributes are present but the
     * {@link SaxEventInterpretationContext} does not provide a usable
     * {@link SaxEventInterpreter}, the {@code begin} method catches the
     * resulting exception and sets {@code inError} to {@code true}.
     *
     * <p>This test exercises the {@code catch (Exception oops)} block without
     * needing any concrete implementation of the rule store.</p>
     */
    @Test
    public void testBegin_ExceptionDuringRuleAddition() {
        NewRuleAction action = new NewRuleAction();

        // Build attributes with valid values.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA", "valid.pattern");
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA", "valid.ActionClass");

        // Context with a {@code null} interpreter will cause a NullPointerException
        // inside the try‑block, which is caught and results in {@code inError = true}.
        SaxEventInterpretationContext ctx = createContext();

        // Invoke the method under test.
        action.begin(ctx, "newRule", attrs);

        // The action must have recorded an error because of the exception.
        assertTrue("inError should be true when an exception occurs during rule addition", action.inError);
    }

    /**
     * Calls {@link NewRuleAction#end(SaxEventInterpretationContext, String)}.
     * The method is intentionally empty; the test simply ensures that
     * invoking it does not throw any unexpected exception.
     */
    @Test
    public void testEndDoesNotThrow() {
        NewRuleAction action = new NewRuleAction();
        SaxEventInterpretationContext ctx = createContext();

        // The method should complete silently.
        action.end(ctx, "newRule");
    }

    /**
     * Calls {@link NewRuleAction#finish(SaxEventInterpretationContext)}.
     * The method is intentionally empty; the test simply ensures that
     * invoking it does not throw any unexpected exception.
     */
    @Test
    public void testFinishDoesNotThrow() {
        NewRuleAction action = new NewRuleAction();
        SaxEventInterpretationContext ctx = createContext();

        // The method should complete silently.
        action.finish(ctx);
    }
}
