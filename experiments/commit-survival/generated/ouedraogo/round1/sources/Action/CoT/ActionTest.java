package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.List;

import static org.junit.Assert.*;

public class ActionTest {

    /**
     * Minimal concrete subclass of the abstract {@link Action} so that we can
     * instantiate it and exercise the protected helper methods.
     */
    private static class ConcreteAction extends Action {
        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes)
                throws ActionException {
            // no‑op for testing
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            // no‑op for testing
        }
    }

    /** Simple {@link Locator} implementation used in the tests. */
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
     * Helper that creates a {@link SaxEventInterpretationContext} with the
     * supplied {@link Locator}.  All other constructor arguments are passed as
     * {@code null} because they are not needed for the helper methods under
     * test.
     */
    private SaxEventInterpretationContext createContextWithLocator(final Locator locator) {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, (List<?>)null);
        interpreter.setDocumentLocator(locator);
        return new SaxEventInterpretContext(null, interpreter);
    }

    /** Wrapper subclass exposing the protected constructor of the original class. */
    private static class SaxEventInterpretContext extends SaxEventInterpretationContext {
        public SaxEventInterpretContext(ch.qos.logback.core.Context context,
                                        SaxEventInterpreter interpreter) {
            super(context, interpreter);
        }
    }

    @Test
    public void testToString_returnsClassName() {
        ConcreteAction action = new ConcreteAction();
        assertEquals(ConcreteAction.class.getName(), action.toString());
    }

    @Test
    public void testGetColumnNumber_noInterpreter_returnsMinusOne() {
        // interpreter == null → column number must be -1
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        ConcreteAction action = new ConcreteAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumber_locatorPresent_returnsColumn() {
        Locator locator = new SimpleLocator(10, 42);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        ConcreteAction action = new ConcreteAction();
        assertEquals(42, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetColumnNumber_locatorNull_returnsMinusOne() {
        // interpreter exists but its locator is null
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, (List<?>)null);
        // do NOT set a locator
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, interpreter);
        ConcreteAction action = new ConcreteAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    @Test
    public void testGetLineNumber_noInterpreter_returnsMinusOne() {
        // static method – interpreter == null
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, null);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineNumber_locatorPresent_returnsLine() {
        Locator locator = new SimpleLocator(7, 99);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        assertEquals(7, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineNumber_locatorNull_returnsMinusOne() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, (List<?>)null);
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, interpreter);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    @Test
    public void testGetLineColStr_combinesLineAndColumn() {
        Locator locator = new SimpleLocator(3, 15);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        ConcreteAction action = new ConcreteAction();
        assertEquals("line: 3, column: 15", action.getLineColStr(ctx));
    }

    @Test
    public void testAtLine_formatsCorrectly() {
        Locator locator = new SimpleLocator(12, 0);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        ConcreteAction action = new ConcreteAction();
        assertEquals("At line 12", action.atLine(ctx));
    }

    @Test
    public void testNearLine_formatsCorrectly() {
        Locator locator = new SimpleLocator(25, 0);
        SaxEventInterpretationContext ctx = createContextWithLocator(locator);
        ConcreteAction action = new ConcreteAction();
        assertEquals("Near line 25", action.nearLine(ctx));
    }

    @Test
    public void testBodyMethodDoesNotThrow() throws ActionException {
        ConcreteAction action = new ConcreteAction();
        // body is a no‑op; we just ensure it completes without exception
        action.body(null, "any body text");
    }
}
