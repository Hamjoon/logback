package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * Test suite for {@link ContextPropertyAction}.
 *
 * <p>The class under test only overrides {@code begin} to emit a specific error
 * message and provides a no‑op {@code end}.  The tests therefore focus on
 * verifying that the expected error message is recorded and that the methods
 * behave correctly when supplied with normal and edge‑case arguments.</p>
 *
 * <p>Because {@code ContextPropertyAction} inherits the {@code addError}
 * implementation from {@link ch.qos.logback.core.spi.ContextAwareBase}, we
 * subclass the action in the test and override {@code addError(String)} to
 * capture the message without needing a real {@link ch.qos.logback.core.Context}
 * or {@link ch.qos.logback.core.status.StatusManager}.</p>
 */
public class ContextPropertyActionTest {

    /**
     * Helper subclass that intercepts calls to {@code addError(String)} so that
     * the test can assert on the exact message that was logged.
     */
    private static class TestableContextPropertyAction extends ContextPropertyAction {
        private String capturedErrorMessage = null;

        @Override
        public void addError(String msg) {
            // Capture the message instead of delegating to the real implementation.
            this.capturedErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // Not used in the current tests but overridden for completeness.
            this.capturedErrorMessage = msg;
        }

        public String getCapturedErrorMessage() {
            return capturedErrorMessage;
        }
    }

    /**
     * ------------------------------------------------------------
     *  List of public methods in {@link ContextPropertyAction}
     * ------------------------------------------------------------
     *
     * <ul>
     *   <li>
     *     {@code public void begin(SaxEventInterpretationContext ec,
     *                              String name,
     *                              Attributes attributes) throws ActionException}
     *   </li>
     *   <li>
     *     {@code public void end(SaxEventInterpretationContext ec,
     *                            String name) throws ActionException}
     *   </li>
     * </ul>
     */

    /** Expected error message produced by {@code begin}. */
    private static final String EXPECTED_ERROR_MESSAGE =
            "The [contextProperty] element has been removed. Please use [property] element instead";

    /**
     * Basic test that verifies {@code begin} records the expected error message.
     */
    @Test
    public void testBeginAddsExpectedErrorMessage() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // Normal (non‑null) arguments – the actual values are irrelevant for the
        // current implementation.
        SaxEventInterpretationContext ctx = null; // not used by the method
        String elementName = "contextProperty";
        Attributes attrs = null; // not used

        action.begin(ctx, elementName, attrs);

        assertEquals("begin() should capture the predefined error message",
                EXPECTED_ERROR_MESSAGE, action.getCapturedErrorMessage());
    }

    /**
     * Edge‑case test: all arguments are {@code null}.
     * The method should still record the error message and must not throw
     * {@link NullPointerException}.
     */
    @Test
    public void testBeginWithNullArguments() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        action.begin(null, null, null);

        assertEquals("begin(null, null, null) must still produce the error message",
                EXPECTED_ERROR_MESSAGE, action.getCapturedErrorMessage());
    }

    /**
     * Edge‑case test: empty element name and empty attributes implementation.
     * The method does not depend on these values, so the behaviour must be
     * identical to the normal case.
     */
    @Test
    public void testBeginWithEmptyNameAndAttributes() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // Provide a minimal Attributes implementation that returns empty strings.
        Attributes emptyAttrs = new Attributes() {
            @Override public int getLength() { return 0; }
            @Override public String getURI(int index) { return ""; }
            @Override public String getLocalName(int index) { return ""; }
            @Override public String getQName(int index) { return ""; }
            @Override public String getType(int index) { return ""; }
            @Override public String getValue(int index) { return ""; }
            @Override public int getIndex(String uri, String localName) { return -1; }
            @Override public int getIndex(String qName) { return -1; }
            @Override public String getType(String uri, String localName) { return ""; }
            @Override public String getType(String qName) { return ""; }
            @Override public String getValue(String uri, String localName) { return ""; }
            @Override public String getValue(String qName) { return ""; }
        };

        action.begin(new SaxEventInterpretationContext(null, null), "", emptyAttrs);

        assertEquals("begin with empty name/attributes must still produce the error message",
                EXPECTED_ERROR_MESSAGE, action.getCapturedErrorMessage());
    }

    /**
     * Basic test for {@code end}. The method is a no‑op and must not throw any
     * exception regardless of the supplied arguments.
     */
    @Test
    public void testEndDoesNothing() throws ActionException {
        ContextPropertyAction action = new ContextPropertyAction();

        // Normal arguments – the method should simply return.
        SaxEventInterpretationContext ctx = null;
        String elementName = "contextProperty";

        // No exception expected.
        action.end(ctx, elementName);
    }

    /**
     * Edge‑case test for {@code end} with {@code null} arguments.
     * The method should still be a no‑op and must not throw.
     */
    @Test
    public void testEndWithNullArguments() throws ActionException {
        ContextPropertyAction action = new ContextPropertyAction();

        // Both arguments null – should not cause any exception.
        action.end(null, null);
    }
}
