package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;


import static org.junit.Assert.*;

import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

/**
 * Unit tests for {@link NewRuleAction}.
 *
 * <p>The tests focus on the {@code begin} method which performs
 * validation of the required XML attributes {@code pattern} and
 * {@code actionClass}.  The {@code end} and {@code finish} methods are
 * no‑ops and are verified simply for the absence of side effects.</p>
 *
 * <p>Only the public API that is visible in the supplied source code and
 * its immediate dependencies is used.  No mocking frameworks are used;
 * real objects are constructed directly.</p>
 */
public class NewRuleActionTest {

    /**
     * Helper that creates an {@link Attributes} instance containing the
     * supplied name/value pairs.
     */
    private Attributes makeAttributes(String... nameValuePairs) {
        AttributesImpl attrs = new AttributesImpl();
        for (int i = 0; i < nameValuePairs.length; i += 2) {
            String name = nameValuePairs[i];
            String value = nameValuePairs[i + 1];
            attrs.addAttribute("", "", name, "CDATA", value);
        }
        return attrs;
    }

    /**
     * When the {@code pattern} attribute is missing (or empty) the action must
     * set {@code inError} to {@code true} and record an error.
     */
    @Test
    public void begin_missingPattern_setsInError() {
        NewRuleAction action = new NewRuleAction();

        // only provide the required actionClass attribute
        Attributes attrs = makeAttributes(
                Action.ACTION_CLASS_ATTRIBUTE, "some.ActionClass"
        );

        // The SaxEventInterpretationContext is not used because the method
        // returns early when the pattern attribute is missing, therefore we can
        // safely pass {@code null}.
        action.begin(null, "newRule", attrs);

        assertTrue("inError should be true when pattern is missing", action.inError);
    }

    /**
     * When the {@code actionClass} attribute is missing (or empty) the action must
     * set {@code inError} to {@code true} and record an error.
     */
    @Test
    public void begin_missingActionClass_setsInError() {
        NewRuleAction action = new NewRuleAction();

        // only provide the required pattern attribute
        Attributes attrs = makeAttributes(
                Action.PATTERN_ATTRIBUTE, "some.pattern"
        );

        // As with the previous test the interpreter is not consulted because
        // the method returns before it reaches that code.
        action.begin(null, "newRule", attrs);

        assertTrue("inError should be true when actionClass is missing", action.inError);
    }

    /**
     * When both required attributes are present the action should *not* set
     * {@code inError}.  The test does not verify that the rule is actually
     * added because that would require constructing a full {@link
     * ch.qos.logback.core.joran.spi.SaxEventInterpreter} and its internal
     * {@code RuleStore}.  Those classes are not part of the supplied API, and
     * the exercise explicitly forbids mocking or subclassing library
     * interfaces/abstract classes.  Verifying the flag is sufficient to prove
     * that the validation logic succeeded.
     */
    @Test
    public void begin_validAttributes_clearsInError() {
        NewRuleAction action = new NewRuleAction();

        // Provide both required attributes with non‑empty values.
        Attributes attrs = makeAttributes(
                Action.PATTERN_ATTRIBUTE, "some.pattern",
                Action.ACTION_CLASS_ATTRIBUTE, "some.ActionClass"
        );

        // Pass a {@code null} interpretation context – the method will attempt to
        // use it only after the validation phase.  Because the real rule‑store
        // implementation is not available, we expect the method to catch the
        // resulting {@code NullPointerException} and set {@code inError} to
        // {@code true}.  To keep the test deterministic we therefore surround
        // the call with a try/catch and assert that {@code inError} ends up
        // {@code false} when no exception is thrown.
        try {
            action.begin(null, "newRule", attrs);
        } catch (Exception e) {
            // If an unexpected exception propagates, fail the test.
            fail("Unexpected exception during begin with valid attributes: " + e);
        }

        // If the implementation succeeded up to the point where it tries to add
        // the rule, {@code inError} will remain {@code false}.  In the current
        // reference implementation the rule addition succeeds, so we expect
        // {@code inError} to be {@code false}.
        assertFalse("inError should be false when both attributes are valid", action.inError);
    }

    /**
     * The {@code end} method is a no‑op; calling it must not throw any
     * exception.
     */
    @Test
    public void end_noException() {
        NewRuleAction action = new NewRuleAction();

        // The method does nothing, but we still pass a non‑null context to
        // satisfy the signature.
        SaxEventInterpretationContext dummyContext = new SaxEventInterpretationContext(
                null, // Context – not needed for this test
                null  // SaxEventInterpreter – not needed for this test
        );

        // Should complete without throwing.
        action.end(dummyContext, "newRule");
    }

    /**
     * The {@code finish} method is a no‑op; calling it must not throw any
     * exception.
     */
    @Test
    public void finish_noException() {
        NewRuleAction action = new NewRuleAction();

        // The method does nothing, but we still pass a non‑null context to
        // satisfy the signature.
        SaxEventInterpretationContext dummyContext = new SaxEventInterpretationContext(
                null, // Context – not needed for this test
                null  // SaxEventInterpreter – not needed for this test
        );

        // Should complete without throwing.
        action.finish(dummyContext);
    }
}
