package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.helpers.LocatorImpl;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ActionTest {

    /**
     * Minimal concrete implementation of the abstract {@link Action} class.
     * It simply exposes the protected helper methods so that the test can invoke them.
     */
    private static class SimpleAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op for testing
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op for testing
        }

        // expose protected helpers for the test suite
        public int publicGetColumnNumber(SaxEventInterpretationContext ic) {
            return getColumnNumber(ic);
        }

        public String publicGetLineColStr(SaxEventInterpretationContext ic) {
            return getLineColStr(ic);
        }

        public String publicAtLine(SaxEventInterpretationContext ic) {
            return atLine(ic);
        }

        public String publicNearLine(SaxEventInterpretationContext ic) {
            return nearLine(ic);
        }
    }

    /**
     * Helper that builds a {@link SaxEventInterpretationContext} together with a
     * {@link SaxEventInterpreter} that contains a {@link LocatorImpl} reporting the
     * supplied line/column numbers.  All other constructor arguments are passed as {@code null}
     * because the {@code Action} helpers only need the locator.
     */
    private SaxEventInterpretationContext createContextWithLocator(int lineNumber, int columnNumber) {
        // Create a Locator that reports the desired line/column.
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(lineNumber);
        locator.setColumnNumber(columnNumber);

        // Build a SaxEventInterpreter – the constructor permits null values for the
        // auxiliary arguments (Context, RuleStore, ElementPath, List<SaxEvent>).
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                (Context) null,
                (RuleStore) null,
                (ElementPath) null,
                (List<SaxEvent>) null
        );
        interpreter.setDocumentLocator(locator);

        // The InterpretationContext wraps the interpreter.
        return new SaxEventInterpretationContext(null, interpreter);
    }

    /**
     * Builds a {@link SaxEventInterpretationContext} that has **no** interpreter attached.
     * This allows us to verify the fallback behaviour (‑1) when the interpreter is absent.
     */
    private SaxEventInterpretationContext createContextWithoutInterpreter() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void testToStringReturnsClassName() {
        SimpleAction action = new SimpleAction();
        assertEquals(SimpleAction.class.getName(), action.toString());
    }

    @Test
    public void testBodyDoesNothing() throws ActionException {
        SimpleAction action = new SimpleAction();
        // body is a protected method in the base class, but it is public in Action;
        // invoking it should not throw and should have no side‑effects.
        action.body(null, "any text");
    }

    @Test
    public void testGetColumnNumber_WithLocator() {
        SaxEventInterpretationContext ic = createContextWithLocator(10, 25);
        SimpleAction action = new SimpleAction();
        assertEquals(25, action.publicGetColumnNumber(ic));
    }

    @Test
    public void testGetColumnNumber_NoInterpreter() {
        SaxEventInterpretationContext ic = createContextWithoutInterpreter();
        SimpleAction action = new SimpleAction();
        assertEquals(-1, action.publicGetColumnNumber(ic));
    }

    @Test
    public void testGetLineNumber_WithLocator() {
        SaxEventInterpretationContext ic = createContextWithLocator(42, 7);
        // getLineNumber is static; it should return the line from the locator.
        assertEquals(42, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineNumber_NoInterpreter() {
        SaxEventInterpretationContext ic = createContextWithoutInterpreter();
        assertEquals(-1, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineColStr_WithLocator() {
        int line = 3;
        int col = 15;
        SaxEventInterpretationContext ic = createContextWithLocator(line, col);
        SimpleAction action = new SimpleAction();
        String expected = "line: " + line + ", column: " + col;
        assertEquals(expected, action.publicGetLineColStr(ic));
    }

    @Test
    public void testGetLineColStr_NoLocator() {
        // When there is no interpreter (hence no locator) both numbers are -1.
        SaxEventInterpretationContext ic = createContextWithoutInterpreter();
        SimpleAction action = new SimpleAction();
        assertEquals("line: -1, column: -1", action.publicGetLineColStr(ic));
    }

    @Test
    public void testAtLineMessage() {
        int line = 8;
        SaxEventInterpretationContext ic = createContextWithLocator(line, 0);
        SimpleAction action = new SimpleAction();
        assertEquals("At line " + line, action.publicAtLine(ic));
    }

    @Test
    public void testNearLineMessage() {
        int line = 99;
        SaxEventInterpretationContext ic = createContextWithLocator(line, 0);
        SimpleAction action = new SimpleAction();
        assertEquals("Near line " + line, action.publicNearLine(ic));
    }
}
