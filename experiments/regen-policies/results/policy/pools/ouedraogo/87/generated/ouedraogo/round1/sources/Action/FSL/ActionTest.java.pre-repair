package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class ActionTest {

    /**
     * Minimal concrete Action implementation so that we can instantiate the abstract class.
     */
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext ic, String name, org.xml.sax.Attributes attributes)
                throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            // no‑op
        }
    }

    /**
     * Simple {@link Locator} implementation that returns configurable line/column numbers.
     */
    private static class SimpleLocator implements Locator {
        private final int lineNumber;
        private final int columnNumber;

        SimpleLocator(int lineNumber, int columnNumber) {
            this.lineNumber = lineNumber;
            this.columnNumber = columnNumber;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return lineNumber; }
        @Override public int getColumnNumber() { return columnNumber; }
        @Override public int getCharacterOffset() { return -1; }
    }

    /**
     * Helper to build a {@link SaxEventInterpretationContext} that contains a
     * {@link SaxEventInterpreter} with the supplied {@link Locator}.
     */
    private SaxEventInterpretationContext makeContextWithLocator(Locator locator) {
        // All constructor arguments that are not needed for the test can be null.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        interpreter.setDocumentLocator(locator);
        // The SaxEventInterpretationContext receives the interpreter (second argument).
        return new SaxEventInterpretContext(null, interpreter);
    }

    /** Test that {@code toString()} returns the fully‑qualified class name. */
    @Test
    public void testToString() {
        Action a = new DummyAction();
        assertEquals(DummyAction.class.getName(), a.toString());
    }

    /** When the interpretation context has no interpreter, column number should be –1. */
    @Test
    public void testGetColumnNumber_NoInterpreter() {
        SaxEventInterpretationContext ic = new SaxEventInterpretContext(null, null);
        Action a = new DummyAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    /** When the interpreter exists but its locator is null, column number should be –1. */
    @Test
    public void testGetColumnNumber_NoLocator() {
        // interpreter with no locator
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        SaxEventInterpretationContext ic = new SaxEventInterpretContext(null, interpreter);
        Action a = new DummyAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    /** Normal case: column number is taken from the locator. */
    @Test
    public void testGetColumnNumber_Normal() {
        Locator loc = new SimpleLocator(10, 42);
        SaxEventInterpretationContext ic = makeContextWithLocator(loc);
        Action a = new DummyAction();
        assertEquals(42, a.getColumnNumber(ic));
    }

    /** When the interpretation context has no interpreter, line number should be –1. */
    @Test
    public void testGetLineNumber_NoInterpreter() {
        SaxEventInterpretationContext ic = new SaxEventInterpretContext(null, null);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    /** When the interpreter exists but its locator is null, line number should be –1. */
    @Test
    public void testGetLineNumber_NoLocator() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        SaxEventInterpretationContext ic = new SaxEventInterpretContext(null, interpreter);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    /** Normal case: line number is taken from the locator. */
    @Test
    public void testGetLineNumber_Normal() {
        Locator loc = new SimpleLocator(123, 7);
        SaxEventInterpretationContext ic = makeContextWithLocator(loc);
        assertEquals(123, Action.getLineNumber(ic));
    }

    /** The combined line/column string reflects the values supplied by the locator. */
    @Test
    public void testGetLineColStr() {
        Locator loc = new SimpleLocator(5, 17);
        SaxEventInterpretationContext ic = makeContextWithLocator(loc);
        Action a = new DummyAction();
        String expected = "line: 5, column: 17";
        assertEquals(expected, a.getLineColStr(ic));
    }

    /** {@code atLine} should prefix the line number with “At line”. */
    @Test
    public void testAtLine() {
        Locator loc = new SimpleLocator(77, 0);
        SaxEventInterpretationContext ic = makeContextWithLocator(loc);
        Action a = new DummyAction();
        assertEquals("At line 77", a.atLine(ic));
    }

    /** {@code nearLine} should prefix the line number with “Near line”. */
    @Test
    public void testNearLine() {
        Locator loc = new SimpleLocator(33, 0);
        SaxEventInterpretationContext ic = makeContextWithLocator(loc);
        Action a = new DummyAction();
        assertEquals("Near line 33", a.nearLine(ic));
    }

    // -------------------------------------------------------------------------
    // Helper class to expose the protected constructor of SaxEventInterpretationContext
    // -------------------------------------------------------------------------
    private static class SaxEventInterpretContext extends SaxEventInterpretationContext {
        SaxEventInterpretContext(ch.qos.logback.core.Context context,
                                 SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }
    }
}
