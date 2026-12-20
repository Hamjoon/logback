package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class ActionTest {

    /** Simple concrete implementation of the abstract {@link Action}. */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for testing
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op for testing
        }
    }

    /** Helper to build a context with a locator that returns the supplied line/column. */
    private SaxEventInterpretationContext buildContext(int line, int column) {
        // create a locator and set its line/column numbers
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(line);
        locator.setColumnNumber(column);

        // SaxEventInterpreter can be constructed with all null arguments – they are not used
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        interpreter.setDocumentLocator(locator);

        // Context argument for SaxEventInterpretationContext can be null for these tests
        return new SaxEventInterpretationContext(null, interpreter);
    }

    /** Helper to build a context where the interpreter is present but the locator is null. */
    private SaxEventInterpretationContext buildContextWithNullLocator() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        // do NOT set a locator → getLocator() will return null
        return new SaxEventInterpretationContext(null, interpreter);
    }

    /** Helper to build a context where the interpreter itself is null. */
    private SaxEventInterpretationContext buildContextWithNullInterpreter() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void testToStringReturnsClassName() {
        Action a = new TestAction();
        assertEquals(TestAction.class.getName(), a.toString());
    }

    @Test
    public void testBodyDoesNothingAndDoesNotThrow() throws ActionException {
        Action a = new TestAction();
        // body is a no‑op; just verify that it completes without exception
        a.body(new SaxEventInterpretationContext(null, null), "any body text");
    }

    @Test
    public void testGetColumnNumberNormal() {
        SaxEventInterpretationContext ic = buildContext(15, 42);
        Action a = new TestAction();
        assertEquals(42, a.getColumnNumber(ic));
    }

    @Test
    public void testGetColumnNumberWhenInterpreterIsNull() {
        SaxEventInterpretationContext ic = buildContextWithNullInterpreter();
        Action a = new TestAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    @Test
    public void testGetColumnNumberWhenLocatorIsNull() {
        SaxEventInterpretationContext ic = buildContextWithNullLocator();
        Action a = new TestAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    @Test
    public void testGetLineNumberNormal() {
        SaxEventInterpretationContext ic = buildContext(7, 99);
        // getLineNumber is static – call via class name
        assertEquals(7, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineNumberWhenInterpreterIsNull() {
        SaxEventInterpretationContext ic = buildContextWithNullInterpreter();
        assertEquals(-1, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineNumberWhenLocatorIsNull() {
        SaxEventInterpretationContext ic = buildContextWithNullLocator();
        assertEquals(-1, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineColStr() {
        SaxEventInterpretationContext ic = buildContext(3, 8);
        Action a = new TestAction();
        String expected = "line: 3, column: 8";
        assertEquals(expected, a.getLineColStr(ic));
    }

    @Test
    public void testAtLine() {
        SaxEventInterpretationContext ic = buildContext(21, 0);
        Action a = new TestAction();
        assertEquals("At line 21", a.atLine(ic));
    }

    @Test
    public void testNearLine() {
        SaxEventInterpretationContext ic = buildContext(99, 0);
        Action a = new TestAction();
        assertEquals("Near line 99", a.nearLine(ic));
    }

    @Test
    public void testLineColStrWhenLineOrColumnUnavailable() {
        // interpreter present but locator null → both numbers become -1
        SaxEventInterpretationContext ic = buildContextWithNullLocator();
        Action a = new TestAction();
        assertEquals("line: -1, column: -1", a.getLineColStr(ic));
    }

    @Test
    public void testLineColStrWhenInterpreterNull() {
        // interpreter null → both numbers become -1
        SaxEventInterpretationContext ic = buildContextWithNullInterpreter();
        Action a = new TestAction();
        assertEquals("line: -1, column: -1", a.getLineColStr(ic));
    }
}
