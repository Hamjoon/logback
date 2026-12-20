package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ActionTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal concrete implementation of {@link Action} so that we can
     * instantiate the abstract class and test the non‑abstract behaviour.
     */
    private static class TestAction extends Action {
        boolean beginCalled = false;
        boolean endCalled = false;
        SaxEventInterpretationContext beginContext;
        String beginName;
        org.xml.sax.Attributes beginAttributes;

        SaxEventInterpretationContext endContext;
        String endName;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name,
                          org.xml.sax.Attributes attributes) throws ActionException {
            beginCalled = true;
            beginContext = intercon;
            beginName = name;
            beginAttributes = attributes;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
            endContext = intercon;
            endName = name;
        }
    }

    /**
     * Very small {@link Locator} implementation that lets us control the
     * line/column numbers returned by {@link SaxEventInterpreter#getLocator()}.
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
    }

    /**
     * Helper that builds a {@link SaxEventInterpretationContext} whose
     * {@link SaxEventInterpreter} returns a {@link SimpleLocator}
     * with the supplied line/column numbers.
     */
    private static SaxEventInterpretationContext buildContext(int line, int column) {
        // Context argument may be null – the interpreter does not use it for the tests.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null,
                Collections.<SaxEvent>emptyList());
        interpreter.setDocumentLocator(new SimpleLocator(line, column));
        return new SaxEventInterpretationContext(null, interpreter);
    }

    /* --------------------------------------------------------------------- */
    /* 1.  toString() – should return the fully‑qualified class name           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testToString() {
        TestAction action = new TestAction();
        assertEquals(TestAction.class.getName(), action.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  body() – default implementation does nothing and does not throw   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testBodyDoesNothing() throws ActionException {
        TestAction action = new TestAction();
        // No exception should be thrown; return type is void.
        action.body(null, "any body");
    }

    /* --------------------------------------------------------------------- */
    /* 3.  getColumnNumber() – normal case (interpreter + locator present)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetColumnNumberWithLocator() {
        SaxEventInterpretationContext ctx = buildContext(10, 42);
        TestAction action = new TestAction();
        assertEquals(42, action.getColumnNumber(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 4.  getColumnNumber() – interpreter is null                           */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetColumnNumberNoInterpreter() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        TestAction action = new TestAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 5.  getColumnNumber() – interpreter present but locator is null       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetColumnNumberNoLocator() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null,
                Collections.<SaxEvent>emptyList());
        // do NOT set a locator – it stays null
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, interpreter);
        TestAction action = new TestAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 6.  getLineNumber() – normal case (static method)                     */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetLineNumberWithLocator() {
        SaxEventInterpretationContext ctx = buildContext(13, 7);
        assertEquals(13, Action.getLineNumber(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 7.  getLineNumber() – interpreter null                                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetLineNumberNoInterpreter() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 8.  getLineNumber() – interpreter present but locator is null         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetLineNumberNoLocator() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null,
                Collections.<SaxEvent>emptyList());
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 9.  getLineColStr() – combines line and column numbers                 */
    /* --------------------------------------------------------------------- */
    @Test
    public void testGetLineColStr() {
        SaxEventInterpretationContext ctx = buildContext(5, 3);
        TestAction action = new TestAction();
        String expected = "line: 5, column: 3";
        assertEquals(expected, action.getLineColStr(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 10. atLine() – only line number                                         */
    /* --------------------------------------------------------------------- */
    @Test
    public void testAtLine() {
        SaxEventInterpretationContext ctx = buildContext(99, 0);
        TestAction action = new TestAction();
        assertEquals("At line 99", action.atLine(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 11. nearLine() – only line number                                       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testNearLine() {
        SaxEventInterpretationContext ctx = buildContext(1, 0);
        TestAction action = new TestAction();
        assertEquals("Near line 1", action.nearLine(ctx));
    }

    /* --------------------------------------------------------------------- */
    /* 12. begin() and end() – ensure the concrete subclass receives the      */
    /*     correct arguments.                                                */
    /* --------------------------------------------------------------------- */
    @Test
    public void testBeginAndEndInvocation() throws ActionException {
        TestAction action = new TestAction();
        SaxEventInterpretationContext ctx = buildContext(20, 8);
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();

        action.begin(ctx, "testElement", attrs);
        assertTrue(action.beginCalled);
        assertSame(ctx, action.beginContext);
        assertEquals("testElement", action.beginName);
        assertSame(attrs, action.beginAttributes);

        action.end(ctx, "testElement");
        assertTrue(action.endCalled);
        assertSame(ctx, action.endContext);
        assertEquals("testElement", action.endName);
    }

    /* --------------------------------------------------------------------- */
    /* 13. Defensive null‑check – passing null to the protected helpers       */
    /*     should result in a NullPointerException (as per current code).   */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testGetColumnNumberNullContext() {
        new TestAction().getColumnNumber(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetLineNumberNullContext() {
        Action.getLineNumber(null);
    }

    @Test(expected = NullPointerException.class)
    public void testGetLineColStrNullContext() {
        new TestAction().getLineColStr(null);
    }

    @Test(expected = NullPointerException.class)
    public void testAtLineNullContext() {
        new TestAction().atLine(null);
    }

    @Test(expected = NullPointerException.class)
    public void testNearLineNullContext() {
        new TestAction().nearLine(null);
    }
}
