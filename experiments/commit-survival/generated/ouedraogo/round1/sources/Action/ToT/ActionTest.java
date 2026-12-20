package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ActionTest {

    /** Simple concrete Action used for testing the abstract class. */
    private static class TestAction extends Action {
        boolean beginCalled = false;
        boolean endCalled = false;

        @Override
        public void begin(SaxEventInterpretationContext ic, String name, org.xml.sax.Attributes attributes)
                throws ActionException {
            beginCalled = true;
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            endCalled = true;
        }
    }

    /** Minimal Locator implementation allowing us to control line/column numbers. */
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
        @Override public void setPublicId(String publicId) { }
        @Override public void setSystemId(String systemId) { }
        @Override public void setLineNumber(int lineNumber) { }
        @Override public void setColumnNumber(int columnNumber) { }
        @Override public void setCharacterOffset(int offset) { }
    }

    /** Helper to build a SaxEventInterpretationContext with a given locator (or none). */
    private SaxEventInterpretationContext createContextWithLocator(Integer line, Integer column) {
        // Build a SaxEventInterpreter – we can safely pass nulls because we will only use its locator.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                (Context) null,
                null,
                null,
                Collections.<SaxEvent>emptyList()
        );

        if (line != null && column != null) {
            interpreter.setDocumentLocator(new SimpleLocator(line, column));
        }

        // Context may be null – the Action methods we test do not require a real Context.
        return new SaxEventInterpretationContext(null, interpreter);
    }

    @Test
    public void testToStringReturnsFullClassName() {
        Action a = new TestAction();
        assertEquals(TestAction.class.getName(), a.toString());
    }

    @Test
    public void testGetColumnNumberWithLocator() {
        SaxEventInterpretationContext ic = createContextWithLocator(10, 42);
        Action a = new TestAction();
        assertEquals(42, a.getColumnNumber(ic));
    }

    @Test
    public void testGetColumnNumberNoLocator() {
        // Interpreter exists but no locator was set.
        SaxEventInterpretationContext ic = createContextWithLocator(null, null);
        Action a = new TestAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    @Test
    public void testGetColumnNumberNoInterpreter() {
        // Build a context with a null interpreter.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        Action a = new TestAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    @Test
    public void testGetLineNumberWithLocator() {
        SaxEventInterpretationContext ic = createContextWithLocator(13, 7);
        assertEquals(13, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineNumberNoLocator() {
        SaxEventInterpretationContext ic = createContextWithLocator(null, null);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineNumberNoInterpreter() {
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineColStr() {
        SaxEventInterpretationContext ic = createContextWithLocator(99, 15);
        Action a = new TestAction();
        String expected = "line: 99, column: 15";
        assertEquals(expected, a.getLineColStr(ic));
    }

    @Test
    public void testAtLineString() {
        SaxEventInterpretationContext ic = createContextWithLocator(55, 0);
        Action a = new TestAction();
        assertEquals("At line 55", a.atLine(ic));
    }

    @Test
    public void testNearLineString() {
        SaxEventInterpretationContext ic = createContextWithLocator(77, 0);
        Action a = new TestAction();
        assertEquals("Near line 77", a.nearLine(ic));
    }

    @Test
    public void testBodyDoesNothingEvenWithNull() throws ActionException {
        Action a = new TestAction();
        // Should not throw NullPointerException.
        a.body(new SaxEventInterpretationContext(null, null), null);
        a.body(new SaxEventInterpretationContext(null, null), "some text");
    }

    @Test
    public void testBeginAndEndAreInvoked() throws ActionException {
        TestAction a = new TestAction();
        SaxEventInterpretationContext ic = createContextWithLocator(1, 1);
        a.begin(ic, "element", null);
        a.end(ic, "element");
        assertTrue("begin should have been called", a.beginCalled);
        assertTrue("end should have been called", a.endCalled);
    }

    @Test
    public void testBeginAndEndDoNotThrowWhenContextIsNull() throws ActionException {
        TestAction a = new TestAction();
        // Context and interpreter are both null – we only verify that no NPE is thrown.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        a.begin(ic, "elem", null);
        a.end(ic, "elem");
        // Flags should still be true.
        assertTrue(a.beginCalled);
        assertTrue(a.endCalled);
    }
}
