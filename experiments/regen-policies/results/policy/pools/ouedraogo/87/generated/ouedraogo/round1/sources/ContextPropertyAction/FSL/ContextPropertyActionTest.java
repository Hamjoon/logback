package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ContextPropertyAction}.
 *
 * <p>
 * The class under test only implements two methods:
 * <ul>
 *   <li>{@code begin(...)} – which must add a specific error message</li>
 *   <li>{@code end(...)} – which is a no‑op</li>
 * </ul>
 * The tests therefore focus on verifying that the correct error message is
 * propagated via {@code addError(String)} and that no exception is thrown
 * by either method under normal usage.
 * </p>
 *
 * <p>
 * Because {@code addError} is defined in {@link ch.qos.logback.core.spi.ContextAwareBase}
 * (the superclass of {@link ContextPropertyAction}), we create a small concrete
 * subclass that overrides {@code addError} to capture the message for
 * assertion.  The {@code begin} method does not use the {@link SaxEventInterpretationContext}
 * argument, so we can safely pass {@code null} or a minimal {@link Attributes}
 * instance.
 * </p>
 */
public class ContextPropertyActionTest {

    /**
     * Helper subclass that records the last error message passed to
     * {@code addError(String)}.
     */
    private static class RecordingContextPropertyAction extends ContextPropertyAction {
        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            // Capture the message before delegating to the original implementation.
            this.lastErrorMessage = msg;
            super.addError(msg);
        }

        /**
         * Returns the error message that was recorded by the most recent call
         * to {@code addError}.  May be {@code null} if {@code addError}
         * has not been invoked.
         */
        String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Verifies that {@code begin(...)} records the exact deprecation message
     * via {@code addError(String)} when all arguments are {@code null}.
     */
    @Test
    public void testBeginAddsErrorMessage_WithNullArguments() throws ActionException {
        RecordingContextPropertyAction action = new RecordingContextPropertyAction();

        // The method under test does not use the context or attributes,
        // therefore passing {@code null} is valid.
        action.begin(null, "contextProperty", null);

        String expected = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("The error message added by begin() is not as expected",
                expected, action.getLastErrorMessage());
    }

    /**
     * Verifies that {@code begin(...)} records the same error message when
     * a non‑null {@link Attributes} instance is supplied.
     */
    @Test
    public void testBeginAddsErrorMessage_WithAttributes() throws ActionException {
        RecordingContextPropertyAction action = new RecordingContextPropertyAction();

        // Construct a minimal Attributes implementation (empty is sufficient).
        Attributes attrs = new AttributesImpl();

        action.begin(null, "contextProperty", attrs);

        String expected = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("The error message should be identical irrespective of the Attributes argument",
                expected, action.getLastErrorMessage());
    }

    /**
     * Ensures that invoking {@code end(...)} does not throw any exception
     * and does not modify the captured error message.
     */
    @Test
    public void testEndIsNoOp() throws ActionException {
        RecordingContextPropertyAction action = new RecordingContextPropertyAction();

        // Call begin first so that we have a known error message recorded.
        action.begin(null, "contextProperty", null);
        String beforeEnd = action.getLastErrorMessage();

        // The end method should be a no‑op and must not change the state.
        action.end(null, "contextProperty");

        String afterEnd = action.getLastErrorMessage();
        assertEquals("end() should not alter the previously recorded error message",
                beforeEnd, afterEnd);
    }

    /**
     * Checks that multiple calls to {@code begin(...)} overwrite the previously
     * stored message with the same constant text (demonstrating idempotent behaviour).
     */
    @Test
    public void testBeginMultipleCallsOverwriteMessage() throws ActionException {
        RecordingContextPropertyAction action = new RecordingContextPropertyAction();

        // First invocation
        action.begin(null, "contextProperty", null);
        String firstMessage = action.getLastErrorMessage();

        // Second invocation – should produce the same message again.
        action.begin(null, "contextProperty", null);
        String secondMessage = action.getLastErrorMessage();

        assertEquals("The error message should be identical on successive calls",
                firstMessage, secondMessage);
        assertEquals("The recorded message must match the expected constant text",
                "The [contextProperty] element has been removed. Please use [property] element instead",
                secondMessage);
    }
}
