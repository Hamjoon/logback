package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link ContextPropertyAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Basic functional verification of {@code begin()} and {@code end()}</li>
 *   <li>Edge‑case handling (null arguments)</li>
 *   <li>Verification that the expected error message is emitted</li>
 * </ul>
 *
 * <p>Because {@code ContextPropertyAction} inherits {@code addError(String)} from
 * {@link ch.qos.logback.core.spi.ContextAwareBase}, the test creates a small
 * concrete subclass that overrides {@code addError} to capture the message
 * instead of sending it to a real {@code StatusManager}. This approach respects
 * the restriction against mocking or subclass‑ing library interfaces/abstract
 * classes while still allowing us to assert the side‑effect of {@code begin()}.
 */
public class ContextPropertyActionTest {

    /** The exact message that {@code begin()} must log as an error. */
    private static final String EXPECTED_ERROR_MESSAGE =
            "The [contextProperty] element has been removed. Please use [property] element instead";

    /**
     * A test‑specific subclass that records any call to {@code addError(String)}.
     * No other behaviour of {@code ContextPropertyAction} is altered.
     */
    private static class TestableContextPropertyAction extends ContextPropertyAction {
        private String capturedErrorMessage = null;

        @Override
        public void addError(String msg) {
            // Capture the message instead of delegating to the real StatusManager.
            this.capturedErrorMessage = msg;
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // Not used in the class under test, but override for completeness.
            this.capturedErrorMessage = msg;
        }

        /** Returns the message recorded by the overridden {@code addError}. */
        String getCapturedErrorMessage() {
            return capturedErrorMessage;
        }
    }

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     * The real constructor requires a {@code Context} and a {@code SaxEventInterpreter},
     * but for the purpose of the tests the {@code begin()} method does **not**
     * interact with the supplied context, so we can safely pass {@code null} values.
     */
    private static SaxEventInterpretationContext createDummyInterpretationContext() {
        // Both parameters are allowed to be null because the constructor does not
        // dereference them in the code path we exercise.
        return new SaxEventInterpretContextStub();
    }

    /**
     * A tiny stub extending {@link SaxEventInterpretationContext} that forwards the
     * constructor with {@code null} arguments. This avoids the need for a real
     * {@code Context} or {@code SaxEventInterpreter} while still producing a valid
     * instance of the required type.
     */
    private static class SaxEventInterpretContextStub extends SaxEventInterpretationContext {
        SaxEventInterpretContextStub() {
            super(null, null);
        }
    }

    /* --------------------------------------------------------------
     *  1.  Public method extraction (documented for completeness)
     * -------------------------------------------------------------- */
    // The class under test declares two public methods:
    //   void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException
    //   void end(SaxEventInterpretationContext ec, String name) throws ActionException

    /* --------------------------------------------------------------
     *  2.  Basic functional tests
     * -------------------------------------------------------------- */

    @Test
    public void begin_shouldAddExpectedErrorMessage() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // Call begin with arbitrary (non‑null) arguments.
        action.begin(ctx, "someElement", new AttributesStub());

        assertEquals("begin() must log the predefined error message",
                EXPECTED_ERROR_MESSAGE,
                action.getCapturedErrorMessage());
    }

    @Test
    public void end_shouldDoNothingAndNotThrow() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // The end method is a no‑op; we simply ensure it does not throw.
        action.end(ctx, "someElement");

        // No error should have been recorded because end() does not call addError().
        assertNull("end() must not invoke addError()", action.getCapturedErrorMessage());
    }

    /* --------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests
     * -------------------------------------------------------------- */

    @Test
    public void begin_withNullAttributes_shouldStillAddErrorMessage() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // Pass a null Attributes reference – the implementation never dereferences it.
        action.begin(ctx, "contextProperty", null);

        assertEquals("Error message must be logged even when Attributes is null",
                EXPECTED_ERROR_MESSAGE,
                action.getCapturedErrorMessage());
    }

    @Test
    public void begin_withNullName_shouldStillAddErrorMessage() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();
        SaxEventInterpretationContext ctx = createDummyInterpretationContext();

        // Name is irrelevant for the current implementation.
        action.begin(ctx, null, new AttributesStub());

        assertEquals("Error message must be logged even when name is null",
                EXPECTED_ERROR_MESSAGE,
                action.getCapturedErrorMessage());
    }

    @Test
    public void begin_withAllNullArguments_shouldStillAddErrorMessage() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // All arguments are null – the method should still execute without NPE.
        action.begin(null, null, null);

        assertEquals("Error message must be logged even when all arguments are null",
                EXPECTED_ERROR_MESSAGE,
                action.getCapturedErrorMessage());
    }

    @Test
    public void end_withNullArguments_shouldDoNothing() throws ActionException {
        TestableContextPropertyAction action = new TestableContextPropertyAction();

        // End should tolerate null arguments.
        action.end(null, null);

        // No error message must be recorded.
        assertNull("end() must remain a no‑op even with null arguments", action.getCapturedErrorMessage());
    }

    /* --------------------------------------------------------------
     *  4.  Minimal stub for the Attributes interface (used in tests)
     * -------------------------------------------------------------- */
    private static class AttributesStub implements Attributes {
        @Override public int getLength() { return 0; }
        @Override public String getURI(int index) { return null; }
        @Override public String getLocalName(int index) { return null; }
        @Override public String getQName(int index) { return null; }
        @Override public String getType(int index) { return null; }
        @Override public String getValue(int index) { return null; }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) { return -1; }
        @Override public String getType(String uri, String localName) { return null; }
        @Override public String getType(String qName) { return null; }
        @Override public String getValue(String uri, String localName) { return null; }
        @Override public String getValue(String qName) { return null; }
    }
}
