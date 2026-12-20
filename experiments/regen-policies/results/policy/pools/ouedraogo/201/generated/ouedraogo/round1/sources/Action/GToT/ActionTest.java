package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;

import static org.junit.Assert.*;

public class ActionTest {

    /** --------------------------------------------------------------------
     *  Helper concrete Action used for testing the non‑abstract members.
     * -------------------------------------------------------------------- */
    private static class SimpleAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for test
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op for test
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal Locator implementation that lets us control line/column numbers.
     * -------------------------------------------------------------------- */
    private static class DummyLocator implements Locator {
        private final int line;
        private final int column;

        DummyLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
        @Override public String getXMLVersion() { return null; }
    }

    /** --------------------------------------------------------------------
     *  SaxEventInterpreter subclass that returns a controllable Locator.
     * -------------------------------------------------------------------- */
    private static class DummyInterpreter extends SaxEventInterpreter {
        private final Locator locator;

        DummyInterpreter(Locator locator) {
            // The real constructor needs many arguments; we pass nulls because they are
            // not used by the methods we test.
            super(null, null, null, null);
            this.locator = locator;
        }

        @Override
        public Locator getLocator() {
            return locator;
        }
    }

    /** --------------------------------------------------------------------
     *  SaxEventInterpretationContext subclass that returns our DummyInterpreter.
     * -------------------------------------------------------------------- */
    private static class DummyInterpretationContext extends SaxEventInterpretationContext {
        private final SaxEventInterpreter interpreter;

        DummyInterpretationContext(SaxEventInterpreter interpreter) {
            // Context argument is not needed for the line/column logic, pass null.
            super(null, interpreter);
            this.interpreter = interpreter;
        }

        @Override
        public SaxEventInterpreter getSaxEventInterpreter() {
            return interpreter;
        }
    }

    /** --------------------------------------------------------------------
     *  1.  Public method signatures extracted from Action
     * --------------------------------------------------------------------
     *  abstract void begin(SaxEventInterpretationContext, String, Attributes) throws ActionException
     *  void body(SaxEventInterpretationContext, String) throws ActionException
     *  abstract void end(SaxEventInterpretationContext, String) throws ActionException
     *  public String toString()
     *  protected int getColumnNumber(SaxEventInterpretationContext)
     *  public static int getLineNumber(SaxEventInterpretationContext)
     *  protected String getLineColStr(SaxEventInterpretationContext)
     *  protected String atLine(SaxEventInterpretationContext)
     *  protected String nearLine(SaxEventInterpretationContext)
     */

    /** --------------------------------------------------------------------
     *  Basic test for toString()
     * -------------------------------------------------------------------- */
    @Test
    public void testToString_returnsClassName() {
        Action a = new SimpleAction();
        assertEquals(SimpleAction.class.getName(), a.toString());
    }

    /** --------------------------------------------------------------------
     *  Verify that the default body implementation does nothing (no exception).
     * -------------------------------------------------------------------- */
    @Test
    public void testBodyDoesNothing() throws ActionException {
        Action a = new SimpleAction();
        // passing null context is acceptable because the default implementation ignores it
        a.body(null, "any body text");
        // nothing to assert – test passes if no exception is thrown
    }

    /** --------------------------------------------------------------------
     *  getLineNumber – normal case (locator present)
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLineNumber_withLocator() {
        Locator loc = new DummyLocator(42, 7);
        SaxEventInterpreter interpreter = new DummyInterpreter(loc);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);

        int line = Action.getLineNumber(ic);
        assertEquals(42, line);
    }

    /** --------------------------------------------------------------------
     *  getLineNumber – interpreter is null
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLineNumber_interpreterNull() {
        SaxEventInterpretationContext ic = new DummyInterpretationContext(null);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    /** --------------------------------------------------------------------
     *  getLineNumber – locator is null
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLineNumber_locatorNull() {
        SaxEventInterpreter interpreter = new DummyInterpreter(null);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    /** --------------------------------------------------------------------
     *  getColumnNumber – normal case (locator present)
     * -------------------------------------------------------------------- */
    @Test
    public void testGetColumnNumber_withLocator() {
        Locator loc = new DummyLocator(10, 25);
        SaxEventInterpreter interpreter = new DummyInterpreter(loc);
        SaxEventInterpretationContext ic = new DummyInterpretContext(interpreter);

        Action a = new SimpleAction();
        int col = a.getColumnNumber(ic);
        assertEquals(25, col);
    }

    /** --------------------------------------------------------------------
     *  getColumnNumber – interpreter null
     * -------------------------------------------------------------------- */
    @Test
    public void testGetColumnNumber_interpreterNull() {
        SaxEventInterpretationContext ic = new DummyInterpretationContext(null);
        Action a = new SimpleAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    /** --------------------------------------------------------------------
     *  getColumnNumber – locator null
     * -------------------------------------------------------------------- */
    @Test
    public void testGetColumnNumber_locatorNull() {
        SaxEventInterpreter interpreter = new DummyInterpreter(null);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);
        Action a = new SimpleAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    /** --------------------------------------------------------------------
     *  getLineColStr – combines line and column correctly
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLineColStr_normal() {
        Locator loc = new DummyLocator(5, 12);
        SaxEventInterpreter interpreter = new DummyInterpreter(loc);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);
        Action a = new SimpleAction();

        String expected = "line: 5, column: 12";
        assertEquals(expected, a.getLineColStr(ic));
    }

    /** --------------------------------------------------------------------
     *  getLineColStr – when line/column are unavailable (-1)
     * -------------------------------------------------------------------- */
    @Test
    public void testGetLineColStr_missingInfo() {
        SaxEventInterpretationContext ic = new DummyInterpretationContext(null);
        Action a = new SimpleAction();
        String expected = "line: -1, column: -1";
        assertEquals(expected, a.getLineColStr(ic));
    }

    /** --------------------------------------------------------------------
     *  atLine – formatted message
     * -------------------------------------------------------------------- */
    @Test
    public void testAtLine() {
        Locator loc = new DummyLocator(88, 3);
        SaxEventInterpreter interpreter = new DummyInterpreter(loc);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);
        Action a = new SimpleAction();

        assertEquals("At line 88", a.atLine(ic));
    }

    /** --------------------------------------------------------------------
     *  nearLine – formatted message
     * -------------------------------------------------------------------- */
    @Test
    public void testNearLine() {
        Locator loc = new DummyLocator(33, 0);
        SaxEventInterpreter interpreter = new DummyInterpreter(loc);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);
        Action a = new SimpleAction();

        assertEquals("Near line 33", a.nearLine(ic));
    }

    /** --------------------------------------------------------------------
     *  Edge case: Locator returns zero for line/column (allowed by SAX spec)
     * -------------------------------------------------------------------- */
    @Test
    public void testZeroLineAndColumn() {
        Locator loc = new DummyLocator(0, 0);
        SaxEventInterpreter interpreter = new DummyInterpreter(loc);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);
        Action a = new SimpleAction();

        assertEquals(0, Action.getLineNumber(ic));
        assertEquals(0, a.getColumnNumber(ic));
        assertEquals("line: 0, column: 0", a.getLineColStr(ic));
        assertEquals("At line 0", a.atLine(ic));
        assertEquals("Near line 0", a.nearLine(ic));
    }

    /** --------------------------------------------------------------------
     *  Edge case: Locator returns negative values (should be propagated)
     * -------------------------------------------------------------------- */
    @Test
    public void testNegativeLineAndColumn() {
        Locator loc = new DummyLocator(-5, -10);
        SaxEventInterpreter interpreter = new DummyInterpreter(loc);
        SaxEventInterpretationContext ic = new DummyInterpretationContext(interpreter);
        Action a = new SimpleAction();

        assertEquals(-5, Action.getLineNumber(ic));
        assertEquals(-10, a.getColumnNumber(ic));
        assertEquals("line: -5, column: -10", a.getLineColStr(ic));
        assertEquals("At line -5", a.atLine(ic));
        assertEquals("Near line -5", a.nearLine(ic));
    }
}
