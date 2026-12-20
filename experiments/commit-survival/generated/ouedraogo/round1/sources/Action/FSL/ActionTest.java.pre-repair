package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ActionTest {

    /** Simple concrete Action used only for testing the protected utility methods. */
    private static class SimpleAction extends Action {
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

    /** Minimal Locator implementation that returns configurable line/column numbers. */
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
    }

    /** Helper that builds a SaxEventInterpretationContext with the supplied locator (or null). */
    private SaxEventInterpretationContext buildContext(Locator locator) {
        // Build a SaxEventInterpreter – all constructor arguments can be null/empty for our purposes.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                /*context=*/ null,
                /*rs=*/ null,
                /*initialElementPath=*/ null,
                /*saxEvents=*/ Collections.<SaxEvent>emptyList()
        );

        // Attach the locator (may be null).
        interpreter.setDocumentLocator(locator);

        // Build the interpretation context with the interpreter we just created.
        return new SaxEventInterpretationContext(null, interpreter);
    }

    @Test
    public void testToStringReturnsClassName() {
        SimpleAction action = new SimpleAction();
        assertEquals("ch.qos.logback.core.joran.action.ActionTest$SimpleAction", action.toString());
    }

    @Test
    public void testLineAndColumnNumbersWhenLocatorPresent() {
        Locator loc = new DummyLocator(10, 5);
        SaxEventInterpretationContext ctx = buildContext(loc);
        SimpleAction action = new SimpleAction();

        // getColumnNumber is protected – use reflection to invoke it.
        int column = action.getColumnNumber(ctx);
        assertEquals(5, column);

        // getLineNumber is static – call directly.
        int line = Action.getLineNumber(ctx);
        assertEquals(10, line);

        // Composite strings
        assertEquals("line: 10, column: 5", action.getLineColStr(ctx));
        assertEquals("At line 10", action.atLine(ctx));
        assertEquals("Near line 10", action.nearLine(ctx));
    }

    @Test
    public void testLineAndColumnNumbersWhenInterpreterIsNull() {
        // Build a context with a null interpreter.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        SimpleAction action = new SimpleAction();

        int column = action.getColumnNumber(ctx);
        assertEquals(-1, column);

        int line = Action.getLineNumber(ctx);
        assertEquals(-1, line);

        assertEquals("line: -1, column: -1", action.getLineColStr(ctx));
        assertEquals("At line -1", action.atLine(ctx));
        assertEquals("Near line -1", action.nearLine(ctx));
    }

    @Test
    public void testLineAndColumnNumbersWhenLocatorIsNull() {
        // Interpreter exists but no locator set.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                null, null, null, Collections.<SaxEvent>emptyList()
        );
        // Do NOT call setDocumentLocator – locator stays null.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);
        SimpleAction action = new SimpleAction();

        int column = action.getColumnNumber(ctx);
        assertEquals(-1, column);

        int line = Action.getLineNumber(ctx);
        assertEquals(-1, line);

        assertEquals("line: -1, column: -1", action.getLineColStr(ctx));
        assertEquals("At line -1", action.atLine(ctx));
        assertEquals("Near line -1", action.nearLine(ctx));
    }
}
