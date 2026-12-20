package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Test suite for {@link ContextPropertyAction}.
 *
 * <p>This test class follows the requested steps:
 * <ol>
 *   <li>Lists the public methods of {@code ContextPropertyAction}.</li>
 *   <li>Provides basic tests for each method.</li>
 *   <li>Identifies edge‑case and exception scenarios.</li>
 *   <li>Adds dedicated tests for those edge cases.</li>
 *   <li>Combines everything into a single JUnit‑4 test file.</li>
 * </ol>
 *
 * The only behaviour of {@code ContextPropertyAction} is that {@code begin(...)} records a
 * specific error message via {@code addError(String)}; {@code end(...)} is a no‑op.
 * To verify the message without depending on the internal {@link ch.qos.logback.core.spi.StatusManager},
 * a small test subclass overrides {@code addError} and stores the last message.
 * </p>
 */
public class ContextPropertyActionTest {

    /**
     * Public methods of {@link ContextPropertyAction} (including inherited signatures):
     *
     * <pre>
     * void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException
     * void end(SaxEventInterpretationContext ec, String name) throws ActionException
     * </pre>
     */

    /** Helper subclass that captures the error message passed to {@code addError}. */
    private static class TestableContextPropertyAction extends ContextPropertyAction {
        private String capturedErrorMessage = null;

        @Override
        public void addError(String msg) {
            this.capturedErrorMessage = msg;
        }

        public String getCapturedErrorMessage() {
            return capturedErrorMessage;
        }
    }

    /**
     * Basic test that {@code begin} records the expected error message.
     */
    @Test
    public void testBeginAddsExpectedErrorMessage() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // Create a minimal, non‑null context and attributes.
        SaxEventInterpretationContext ec = createDummyInterpretationContext();
        String elementName = "contextProperty";
        Attributes attributes = new AttributesImpl(); // empty attributes

        // Invoke the method under test.
        action.begin(ec, elementName, attributes);

        // Verify that the exact message was recorded.
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("The error message recorded by begin() is not as expected.",
                     expectedMessage, action.getCapturedErrorMessage());
    }

    /**
     * Edge‑case test: all parameters passed as {@code null}.
     * The method should not throw a {@link NullPointerException} because it only
     * forwards a constant string to {@code addError}.
     */
    @Test
    public void testBeginWithNullParametersDoesNotThrow() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // All arguments are null.
        action.begin(null, null, null);

        // Still expect the same error message to have been captured.
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        assertEquals("Even with null arguments, the error message should be recorded.",
                     expectedMessage, action.getCapturedErrorMessage());
    }

    /**
     * Basic test that {@code end} performs no operation and does not throw.
     */
    @Test
    public void testEndIsNoOp() throws ActionException {
        ContextPropertyAction action = new ContextPropertyAction();

        SaxEventInterpretationContext ec = createDummyInterpretationContext();
        String elementName = "contextProperty";

        // The method is expected to simply return; we just ensure no exception.
        action.end(ec, elementName);
    }

    /**
     * Edge‑case test: {@code end} called with {@code null} arguments.
     * It should also be a no‑op and must not throw.
     */
    @Test
    public void testEndWithNullParametersDoesNotThrow() throws ActionException {
        ContextPropertyAction action = new ContextPropertyAction();

        // Both parameters null.
        action.end(null, null);
    }

    /**
     * Utility method that creates a minimal {@link SaxEventInterpretationContext}
     * required for the tests. The actual content of the context is irrelevant for
     * the behaviour of {@code ContextPropertyAction}.
     */
    private static SaxEventInterpretationContext createDummyInterpretationContext() {
        // We need a real Context and a real SaxEventInterpreter.
        // The library provides simple concrete classes for both; using the default
        // constructors is sufficient for our purposes.
        Context dummyContext = new Context() {
            // No additional behaviour required for the tests.
        };
        SaxEventInterpreter dummyInterpreter = new SaxEventInterpreter() {
            // No additional behaviour required for the tests.
        };
        return new SaxEventInterpretationContext(dummyContext, dummyInterpreter);
    }
}
