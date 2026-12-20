package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.helpers.LocatorImpl;

import java.util.ArrayList;

import static org.junit.Assert.*;

public class ActionTest {

    /**
     * Minimal concrete implementation of the abstract {@link Action} class.
     * All abstract methods are no‑ops – we only need an instance to exercise the
     * protected helper methods defined in {@link Action}.
     */
    private static final class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name)
                throws ActionException {
            // no‑op
        }
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} whose
     * underlying {@link SaxEventInterpreter} contains the supplied {@link Locator}.
     *
     * @param line   line number to be reported by the locator (or {@code -1} for none)
     * @param column column number to be reported by the locator (or {@code -1} for none)
     * @return a fully initialised interpretation context
     */
    private SaxEventInterpretationContext createContext(int line, int column) {
        // Build a simple Locator implementation.
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(line);
        locator.setColumnNumber(column);

        // SaxEventInterpreter can be constructed with nulls for the other arguments
        // because the Action class only queries the Locator.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                /* context */ null,
                /* ruleStore */ null,
                /* initialElementPath */ null,
                /* saxEvents */ new ArrayList<>()
        );
        interpreter.setDocumentLocator(locator);

        // The interpretation context simply wraps the interpreter.
        return new SaxEventInterpretationContext(null, interpreter);
    }

    @Test
    public void testToStringReturnsClassName() {
        DummyAction action = new DummyAction();
        assertEquals(DummyAction.class.getName(), action.toString());
    }

    @Test
    public void testGetColumnNumberWhenLocatorPresent() {
        // line 10, column 20 – only column is relevant for this test
        SaxEventInterpretationContext ic = createContext(10, 20);
        DummyAction action = new DummyAction();
        int column = action.getColumnNumber(ic);
        assertEquals(20, column);
    }

    @Test
    public void testGetColumnNumberWhenLocatorMissing() {
        // Build a context whose interpreter has no locator set.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, new ArrayList<>());
        // Do NOT call setDocumentLocator – locator stays null.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, interpreter);
        DummyAction action = new DummyAction();
        int column = action.getColumnNumber(ic);
        assertEquals(-1, column);
    }

    @Test
    public void testGetColumnNumberWhenInterpreterMissing() {
        // The interpretation context is constructed with a null interpreter.
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        DummyAction action = new DummyAction();
        int column = action.getColumnNumber(ic);
        assertEquals(-1, column);
    }

    @Test
    public void testGetLineNumberWhenLocatorPresent() {
        // line 42, column 7 – only line is relevant for this test
        SaxEventInterpretationContext ic = createContext(42, 7);
        int line = Action.getLineNumber(ic);
        assertEquals(42, line);
    }

    @Test
    public void testGetLineNumberWhenLocatorMissing() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, new ArrayList<>());
        // No locator attached
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, interpreter);
        int line = Action.getLineNumber(ic);
        assertEquals(-1, line);
    }

    @Test
    public void testGetLineNumberWhenInterpreterMissing() {
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        int line = Action.getLineNumber(ic);
        assertEquals(-1, line);
    }

    @Test
    public void testGetLineColStrCombinesLineAndColumn() {
        SaxEventInterpretationContext ic = createContext(5, 12);
        DummyAction action = new DummyAction();
        String expected = "line: 5, column: 12";
        assertEquals(expected, action.getLineColStr(ic));
    }

    @Test
    public void testGetLineColStrWhenInfoMissing() {
        // Both line and column are unavailable → both should be -1
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, new ArrayList<>());
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, interpreter);
        DummyAction action = new DummyAction();
        String expected = "line: -1, column: -1";
        assertEquals(expected, action.getLineColStr(ic));
    }

    @Test
    public void testAtLineMessage() {
        SaxEventInterpretationContext ic = createContext(99, 0);
        DummyAction action = new DummyAction();
        String expected = "At line 99";
        assertEquals(expected, action.atLine(ic));
    }

    @Test
    public void testNearLineMessageWhenLineMissing() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, new ArrayList<>());
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, interpreter);
        DummyAction action = new DummyAction();
        String expected = "Near line -1";
        assertEquals(expected, action.nearLine(ic));
    }
}
