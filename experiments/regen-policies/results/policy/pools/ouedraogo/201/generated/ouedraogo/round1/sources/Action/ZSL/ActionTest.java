package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ActionTest {

    /**
     * Minimal concrete implementation of the abstract {@link Action}.
     * The body of {@code begin} and {@code end} is irrelevant for the
     * tests that exercise the protected utility methods.
     */
    private static class TestAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            // no‑op
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op
        }
    }

    /**
     * Helper to create a {@link SaxEventInterpretationContext} that wraps a
     * possibly mocked {@link SaxEventInterpreter}.
     */
    private SaxEventInterpretationContext createContext(SaxEventInterpreter interpreter) {
        // {@code Context} is an abstract class in Logback; we mock it because its
        // behaviour is irrelevant for the tests.
        Context mockContext = Mockito.mock(Context.class);
        return new SaxEventInterpretationContext(mockContext, interpreter);
    }

    @Test
    public void testToStringReturnsClassName() {
        TestAction action = new TestAction();
        assertEquals(TestAction.class.getName(), action.toString());
    }

    @Test
    public void testGetColumnNumberWhenInterpreterIsNull() {
        // Build a context with a null interpreter.
        SaxEventInterpretationContext ctx = createContext(null);
        TestAction action = new TestAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumberWhenLocatorIsNull() {
        // Mock interpreter that returns a null locator.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(null);

        SaxEventInterpretationContext ctx = createContext(interpreter);
        TestAction action = new TestAction();

        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumberReturnsActualColumn() {
        // Mock locator to return a concrete column number.
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getColumnNumber()).thenReturn(57);

        // Mock interpreter to return the above locator.
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);

        SaxEventInterpretationContext ctx = createContext(interpreter);
        TestAction action = new TestAction();

        assertEquals(57, action.getColumnNumber(ctx));
    }

    @Test
    public void testStaticGetLineNumberWhenInterpreterIsNull() {
        SaxEventInterpretationContext ctx = createContext(null);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testStaticGetLineNumberWhenLocatorIsNull() {
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(null);

        SaxEventInterpretationContext ctx = createContext(interpreter);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testStaticGetLineNumberReturnsActualLine() {
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(13);

        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);

        SaxEventInterpretationContext ctx = createContext(interpreter);
        assertEquals(13, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineColStrFormatsCorrectly() {
        // line = 10, column = 20
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(10);
        Mockito.when(locator.getColumnNumber()).thenReturn(20);

        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);

        SaxEventInterpretationContext ctx = createContext(interpreter);
        TestAction action = new TestAction();

        String expected = "line: 10, column: 20";
        assertEquals(expected, action.getLineColStr(ctx));
    }

    @Test
    public void testAtLineMessage() {
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(99);
        Mockito.when(locator.getColumnNumber()).thenReturn(0); // column irrelevant here

        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);

        SaxEventInterpretationContext ctx = createContext(interpreter);
        TestAction action = new TestAction();

        assertEquals("At line 99", action.atLine(ctx));
    }

    @Test
    public void testNearLineMessage() {
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(42);
        Mockito.when(locator.getColumnNumber()).thenReturn(0);

        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);

        SaxEventInterpretationContext ctx = createContext(interpreter);
        TestAction action = new TestAction();

        assertEquals("Near line 42", action.nearLine(ctx));
    }

    @Test
    public void testGetColumnNumberAndLineNumberCombinedScenarios() {
        // 1️⃣ Interpreter null → both -1
        SaxEventInterpretationContext ctxNull = createContext(null);
        TestAction action = new TestAction();
        assertEquals(-1, action.getColumnNumber(ctxNull));
        assertEquals(-1, Action.getLineNumber(ctxNull));

        // 2️⃣ Interpreter present but locator null → both -1
        SaxEventInterpreter interpreterNoLocator = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreterNoLocator.getLocator()).thenReturn(null);
        SaxEventInterpretationContext ctxNoLocator = createContext(interpreterNoLocator);
        assertEquals(-1, action.getColumnNumber(ctxNoLocator));
        assertEquals(-1, Action.getLineNumber(ctxNoLocator));

        // 3️⃣ Valid locator → specific values
        Locator locator = Mockito.mock(Locator.class);
        Mockito.when(locator.getLineNumber()).thenReturn(7);
        Mockito.when(locator.getColumnNumber()).thenReturn(33);
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        Mockito.when(interpreter.getLocator()).thenReturn(locator);
        SaxEventInterpretationContext ctxValid = createContext(interpreter);

        assertEquals(33, action.getColumnNumber(ctxValid));
        assertEquals(7, Action.getLineNumber(ctxValid));
        assertEquals("line: 7, column: 33", action.getLineColStr(ctxValid));
        assertEquals("At line 7", action.atLine(ctxValid));
        assertEquals("Near line 7", action.nearLine(ctxValid));
    }
}
