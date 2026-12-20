package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Tests for {@link ContextPropertyAction}.
 *
 * The tests focus on the behaviour of the {@code begin} and {@code end}
 * methods.  The {@code begin} method must record a specific error message
 * via {@link ch.qos.logback.core.spi.ContextAwareBase#addError(String)}.
 * To verify that the message is indeed recorded we subclass the action
 * and override {@code addError} to capture the supplied text.
 *
 * The {@code end} method is a no‑op; the test simply verifies that it
 * completes without throwing.
 */
public class ContextPropertyActionTest {

    /**
     * A thin wrapper around {@link ContextPropertyAction} that captures the
     * message passed to {@code addError}.  Sub‑classing is allowed because
     * {@code ContextAwareBase} (the superclass that implements {@code addError})
     * is a concrete class, not an abstract class or interface.
     */
    private static class TestableContextPropertyAction extends ContextPropertyAction {
        private String capturedErrorMessage = null;

        @Override
        public void addError(String msg) {
            // Capture the message before delegating to the real implementation.
            this.capturedErrorMessage = msg;
            super.addError(msg);
        }

        public String getCapturedErrorMessage() {
            return capturedErrorMessage;
        }
    }

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}.
     * The context does not need a real {@link ch.qos.logback.core.Context}
     * nor a real {@link SaxEventInterpreter} for the behaviour we are testing.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments are allowed to be {@code null} because the
        // {@code ContextPropertyAction} does not interact with them.
        return new SaxEventInterpretationContext(null, (SaxEventInterpreter) null);
    }

    /**
     * Verifies that {@code begin} records the exact deprecation error message
     * when invoked with a normal (non‑null) {@link Attributes} instance.
     */
    @Test
    public void begin_withAttributes_recordsDeprecationMessage() throws ActionException {
        // Arrange
        TestableContextPropertyAction action = new TestableContextPropertyAction();
        SaxEventInterpretationContext ec = createInterpretationContext();
        AttributesImpl attrs = new AttributesImpl(); // empty but non‑null

        // Act
        action.begin(ec, "contextProperty", attrs);

        // Assert
        String expected = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("The error message recorded by begin() is not as expected",
                expected, action.getCapturedErrorMessage());
    }

    /**
     * Verifies that {@code begin} also records the correct message when the
     * {@link Attributes} argument is {@code null}.  The implementation does
     * not dereference the argument, so a {@code null} value must be tolerated.
     */
    @Test
    public void begin_withNullAttributes_recordsDeprecationMessage() throws ActionException {
        // Arrange
        TestableContextPropertyAction action = new TestableContextPropertyAction();
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Act
        action.begin(ec, "contextProperty", null);

        // Assert
        String expected = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("The error message should be recorded even when attributes are null",
                expected, action.getCapturedErrorMessage());
    }

    /**
     * Ensures that calling {@code end} does not throw any exception.
     * The method is intentionally a no‑op, so the test simply verifies
     * that the call completes successfully.
     */
    @Test
    public void end_doesNothingAndDoesNotThrow() throws ActionException {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Act & Assert
        // No exception means the test passes.
        action.end(ec, "contextProperty");
    }

    /**
     * Defensive test: passing a {@code null} {@link SaxEventInterpretationContext}
     * to {@code begin} should result in a {@link NullPointerException}.
     * The current implementation accesses no members of the context, but
     * the contract of {@code Action#begin} expects a non‑null interpretation
     * context, therefore we validate that a NPE is thrown to surface misuse.
     */
    @Test(expected = NullPointerException.class)
    public void begin_withNullInterpretationContext_throwsNullPointerException() throws ActionException {
        // Arrange
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // Act
        action.begin(null, "contextProperty", new AttributesImpl());
        // Expect NPE
    }
}
