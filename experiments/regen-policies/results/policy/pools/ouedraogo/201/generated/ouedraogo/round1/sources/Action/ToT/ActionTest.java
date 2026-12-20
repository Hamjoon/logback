package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.Collections;

import static org.junit.Assert.*;

public class ActionTest {

    /**
     * Minimal concrete implementation of the abstract {@link Action} class.
     * The {@code begin} and {@code end} methods are deliberately empty because
     * the tests focus on the protected utility methods defined in {@link Action}.
     */
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes)
                throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op
        }
    }

    /**
     * Simple {@link Locator} implementation that returns configurable line and column numbers.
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
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
        @Override public void setLineNumber(int lineNumber) {}
        @Override public void setColumnNumber(int columnNumber) {}
        @Override public void setCharacterOffset(int offset) {}
    }

    /**
     * Helper method to build a {@link SaxEventInterpretationContext} that contains a
     * {@link SaxEventInterpreter} with a configurable {@link Locator}.
     *
     * @param locator the locator to be returned by the interpreter (may be {@code null})
     * @return a ready‑to‑use interpretation context
     */
    private static SaxEventInterpretationContext buildContext(Locator locator) {
        // The constructor of SaxEventInterpreter allows null arguments for the purpose of these tests.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                /* context */ null,
                /* ruleStore */ null,
                /* initialElementPath */ null,
                /* saxEvents */ Collections.emptyList()
        );
        interpreter.setDocumentLocator(locator);
        // The SaxEventInterpretationContext needs a Context (can be null for our usage) and the interpreter.
        return new SaxEventInterpretationContext(null, interpreter);
    }

    @Test
    public void testToStringReturnsClassName() {
        DummyAction action = new DummyAction();
        assertEquals(DummyAction.class.getName(), action.toString());
    }

    @Test
    public void testGetColumnNumber_WithValidLocator() {
        Locator locator = new SimpleLocator(10, 42);
        SaxEventInterpretationContext ctx = buildContext(locator);
        DummyAction action = new DummyAction();

        int column = action.getColumnNumber(ctx);
        assertEquals(42, column);
    }

    @Test
    public void testGetColumnNumber_WithNullLocator() {
        // Interpreter exists but its locator is null
        Locator locator = null;
        SaxEventInterpretationContext ctx = buildContext(locator);
        DummyAction action = new DummyAction();

        int column = action.getColumnNumber(ctx);
        assertEquals(-1, column);
    }

    @Test
    public void testGetColumnNumber_WithNullInterpreter() {
        // Build a context whose interpreter is deliberately set to null.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        DummyAction action = new DummyAction();

        int column = action.getColumnNumber(ctx);
        assertEquals(-1, column);
    }

    @Test
    public void testGetLineNumber_WithValidLocator() {
        Locator locator = new SimpleLocator(123, 7);
        SaxEventInterpretationContext ctx = buildContext(locator);

        int line = Action.getLineNumber(ctx);
        assertEquals(123, line);
    }

    @Test
    public void testGetLineNumber_WithNullLocator() {
        SaxEventInterpretationContext ctx = buildContext(null);
        int line = Action.getLineNumber(ctx);
        assertEquals(-1, line);
    }

    @Test
    public void testGetLineNumber_WithNullInterpreter() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        int line = Action.getLineNumber(ctx);
        assertEquals(-1, line);
    }

    @Test
    public void testGetLineColStr_ComposesCorrectString() {
        Locator locator = new SimpleLocator(5, 20);
        SaxEventInterpretationContext ctx = buildContext(locator);
        DummyAction action = new DummyAction();

        String expected = "line: 5, column: 20";
        assertEquals(expected, action.getLineColStr(ctx));
    }

    @Test
    public void testGetLineColStr_WithMissingInfo() {
        // Both line and column are unavailable → both should be -1
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        DummyAction action = new DummyAction();

        String expected = "line: -1, column: -1";
        assertEquals(expected, action.getLineColStr(ctx));
    }

    @Test
    public void testAtLine_MessageFormatting() {
        Locator locator = new SimpleLocator(77, 0);
        SaxEventInterpretationContext ctx = buildContext(locator);
        DummyAction action = new DummyAction();

        assertEquals("At line 77", action.atLine(ctx));
    }

    @Test
    public void testNearLine_MessageFormatting() {
        Locator locator = new SimpleLocator(33, 0);
        SaxEventInterpretationContext ctx = buildContext(locator);
        DummyAction action = new DummyAction();

        assertEquals("Near line 33", action.nearLine(ctx));
    }
}
