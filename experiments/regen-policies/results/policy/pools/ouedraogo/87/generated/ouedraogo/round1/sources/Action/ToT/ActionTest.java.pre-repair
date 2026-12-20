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

public class ActionTest {

    /**
     * Minimal concrete Action used for testing the non‑abstract behaviour.
     */
    private static class DummyAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op
        }
    }

    /**
     * Simple {@link Locator} implementation that returns the line/column we give it.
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
        @Override public String getXMLVersion() { return null; }
        @Override public String getEncoding() { return null; }
        @Override public boolean getCertifiedText() { return false; }
    }

    /**
     * Helper that builds a fully‑initialised {@link SaxEventInterpretationContext}
     * with a locator that reports the supplied line/column numbers.
     */
    private SaxEventInterpretationContext buildContext(int line, int column) {
        // Context is an abstract class in Logback; we can instantiate an anonymous subclass.
        Context dummyContext = new Context() {};

        // RuleStore, ElementPath and the list of events are not used by the methods under test,
        // therefore we can safely pass {@code null} / empty values.
        RuleStore ruleStore = null;
        ElementPath elementPath = null;
        List<SaxEvent> events = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(dummyContext, ruleStore, elementPath, events);
        interpreter.setDocumentLocator(new SimpleLocator(line, column));

        return new SaxEventInterpretationContext(dummyContext, interpreter);
    }

    @Test
    public void testToStringReturnsClassName() {
        DummyAction action = new DummyAction();
        assertEquals(DummyAction.class.getName(), action.toString());
    }

    @Test
    public void testBodyDoesNothing() throws ActionException {
        DummyAction action = new DummyAction();
        // Build a usable context (line/column values are irrelevant for this test)
        SaxEventInterpretationContext ctx = buildContext(1, 1);
        // The default implementation does nothing and must not throw.
        action.body(ctx, "any body");
    }

    @Test
    public void testGetColumnNumberWhenInterpreterIsNull() {
        // Build a context with a null interpreter
        Context dummyContext = new Context() {};
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(dummyContext, null);
        DummyAction action = new DummyAction();

        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumberWhenLocatorIsNull() {
        // Interpreter without a locator
        Context dummyContext = new Context() {};
        RuleStore ruleStore = null;
        ElementPath elementPath = null;
        List<SaxEvent> events = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(dummyContext, ruleStore, elementPath, events);
        // Do NOT set a locator – it will be null inside the interpreter
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(dummyContext, interpreter);
        DummyAction action = new DummyAction();

        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumberReturnsLocatorValue() {
        SaxEventInterpretationContext ctx = buildContext(10, 42);
        DummyAction action = new DummyAction();

        assertEquals(42, action.getColumnNumber(ctx));
    }

    @Test
    public void testStaticGetLineNumberWhenInterpreterIsNull() {
        Context dummyContext = new Context() {};
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(dummyContext, null);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testStaticGetLineNumberWhenLocatorIsNull() {
        Context dummyContext = new Context() {};
        RuleStore ruleStore = null;
        ElementPath elementPath = null;
        List<SaxEvent> events = Collections.emptyList();

        SaxEventInterpreter interpreter = new SaxEventInterpreter(dummyContext, ruleStore, elementPath, events);
        // No locator set
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(dummyContext, interpreter);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testStaticGetLineNumberReturnsLocatorValue() {
        SaxEventInterpretationContext ctx = buildContext(123, 7);
        assertEquals(123, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineColStrCombinesLineAndColumn() {
        SaxEventInterpretationContext ctx = buildContext(5, 9);
        DummyAction action = new DummyAction();

        String expected = "line: 5, column: 9";
        assertEquals(expected, action.getLineColStr(ctx));
    }

    @Test
    public void testAtLineAndNearLineFormatsCorrectly() {
        SaxEventInterpretationContext ctx = buildContext(77, 0);
        DummyAction action = new DummyAction();

        assertEquals("At line 77", action.atLine(ctx));
        assertEquals("Near line 77", action.nearLine(ctx));
    }

    @Test
    public void testBeginAndEndCanBeInvokedWithoutException() throws ActionException {
        DummyAction action = new DummyAction();
        SaxEventInterpretationContext ctx = buildContext(1, 1);
        // The dummy implementation does nothing, we merely verify that the calls succeed.
        action.begin(ctx, "element", null);
        action.end(ctx, "element");
    }
}
