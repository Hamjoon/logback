package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.event.SaxEvent;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link Action}.
 *
 * The tests cover:
 * <ul>
 *   <li>the {@code toString()} implementation</li>
 *   <li>column and line number extraction logic (including null‑safety)</li>
 *   <li>helper methods that format line/column information</li>
 *   <li>the default {@code body()} implementation (which should be a no‑op)</li>
 * </ul>
 *
 * A tiny concrete subclass {@code TestAction} is provided so that the abstract class can be instantiated.
 */
public class ActionTest {

    /**
     * Minimal concrete implementation of {@link Action}. The {@code begin} and {@code end}
     * methods simply record that they have been invoked – this allows us to verify that a
     * subclass can be instantiated without side effects.
     */
    private static class TestAction extends Action {
        boolean beginCalled = false;
        boolean endCalled = false;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes)
                throws ActionException {
            beginCalled = true;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
        }
    }

    /**
     * Simple {@link Locator} implementation that returns configurable line/column numbers.
     */
    private static class SimpleLocator implements Locator {
        private final int line;
        private final int column;

        SimpleLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
        @Override public int getCharacterOffset() { return -1; }
    }

    /**
     * Helper that creates a {@link SaxEventInterpretationContext} backed by a
     * {@link SaxEventInterpreter} that uses the supplied {@link Locator}.
     */
    private static SaxEventInterpretationContext createContextWithLocator(final Locator locator) {
        // The constructor arguments of SaxEventInterpreter are not used by the methods we test,
        // therefore we can safely pass {@code null} for all of them.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                /* Context */ null,
                /* RuleStore */ null,
                /* ElementPath */ null,
                /* List<SaxEvent> */ (List<SaxEvent>) null
        );
        interpreter.setDocumentLocator(locator);
        // SaxEventInterpretationContext simply stores the interpreter; the other arguments are not needed.
        return new SaxEventInterpretationContext(null, interpreter);
    }

    @Test
    public void testToStringReturnsClassName() {
        TestAction action = new TestAction();
        assertEquals(TestAction.class.getName(), action.toString());
    }

    @Test
    public void testBodyIsNoOp() throws ActionException {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = createContextWithLocator(new SimpleLocator(1, 1));
        // The body method does nothing and must not throw.
        action.body(ctx, "some body text");
    }

    @Test
    public void testGetColumnNumberWhenInterpreterIsNull() {
        // Build a context with a null interpreter.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestAction action = new TestAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumberWhenLocatorIsNull() {
        // Interpreter exists but no locator has been set.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);
        TestAction action = new TestAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumberReturnsLocatorValue() {
        Locator locator = new SimpleLocator(0, 42);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        TestAction action = new TestAction();
        assertEquals(42, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetLineNumberWhenInterpreterIsNull() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        // The static method should gracefully handle a null interpreter.
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineNumberWhenLocatorIsNull() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineNumberReturnsLocatorValue() {
        Locator locator = new SimpleLocator(13, 0);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        assertEquals(13, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineColStrFormatting() {
        Locator locator = new SimpleLocator(7, 21);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        TestAction action = new TestAction();
        String expected = "line: 7, column: 21";
        assertEquals(expected, action.getLineColStr(ctx));
    }

    @Test
    public void testAtLineFormatting() {
        Locator locator = new SimpleLocator(99, 0);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        TestAction action = new TestAction();
        assertEquals("At line 99", action.atLine(ctx));
    }

    @Test
    public void testNearLineFormatting() {
        Locator locator = new SimpleLocator(55, 0);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        TestAction action = new TestAction();
        assertEquals("Near line 55", action.nearLine(ctx));
    }

    @Test
    public void testBeginAndEndAreInvoked() throws ActionException {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = createContextWithLocator(new SimpleLocator(1, 1));

        // Call the abstract methods through the concrete implementation.
        action.begin(ctx, "testElement", null);
        action.end(ctx, "testElement");

        assertTrue("begin() should have been called", action.beginCalled);
        assertTrue("end() should have been called", action.endCalled);
    }
}
