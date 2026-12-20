package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.event.SaxEvent;


import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;
import org.xml.sax.Locator;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link Action}.  Because {@code Action} is abstract we
 * provide a minimal concrete implementation ( {@code TestAction} ) that
 * records the parameters passed to {@code begin} and {@code end}.
 * The tests cover:
 * <ul>
 *   <li>public method signatures</li>
 *   <li>normal behaviour of each method</li>
 *   <li>edge‑cases such as null interpreter or null locator</li>
 *   <li>exception propagation from abstract methods</li>
 * </ul>
 */
public class ActionTest {

    /** --------------------------------------------------------------------
     *  Helper concrete class used for testing the protected / abstract members.
     *  ------------------------------------------------------------------*/
    private static class TestAction extends Action {
        String beginName;
        Attributes beginAttrs;
        SaxEventInterpretationContext beginIcn;
        String endName;
        SaxEventInterpretationContext endIcn;
        boolean throwOnBegin;
        boolean throwOnEnd;

        @Override
        public void begin(SaxEventInterpretationContext ic, String name, Attributes attributes) throws ActionException {
            if (throwOnBegin) {
                throw new ActionException("forced");
            }
            this.beginIcn = ic;
            this.beginName = name;
            this.beginAttrs = attributes;
        }

        @Override
        public void end(SaxEventInterpretationContext ic, String name) throws ActionException {
            if (throwOnEnd) {
                throw new ActionException("forced");
            }
            this.endIcn = ic;
            this.endName = name;
        }
    }

    /** --------------------------------------------------------------------
     *  Minimal {@link Locator} implementation used to control line/column numbers.
     *  ------------------------------------------------------------------*/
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
        @Override public void setPublicId(String publicId) {}
        @Override public void setSystemId(String systemId) {}
    }

    /** --------------------------------------------------------------------
     *  Factory method that creates a {@link SaxEventInterpretationContext}
     *  wired with a {@link SaxEventInterpreter} that returns the supplied
     *  {@link Locator}.  {@code context} may be {@code null} because the
     *  Action class never dereferences it.
     *  ------------------------------------------------------------------*/
    private static SaxEventInterpretationContext icWithLocator(Locator locator) {
        // RuleStore, ElementPath and List<SaxEvent> are not used for line/column
        // handling, therefore we can safely pass {@code null} or empty values.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                null,               // Context (unused)
                null,               // RuleStore
                null,               // ElementPath
                Collections.<SaxEvent>emptyList()
        );
        interpreter.setDocumentLocator(locator);
        return new SaxEventInterpretationContext(null, interpreter);
    }

    /** --------------------------------------------------------------------
     *  1. List of public methods (extracted manually from the source):
     *
     *  - abstract void begin(SaxEventInterpretationContext, String, Attributes)
     *    throws ActionException
     *  - void body(SaxEventInterpretationContext, String) throws ActionException
     *  - abstract void end(SaxEventInterpretationContext, String) throws ActionException
     *  - String toString()
     *  - protected int getColumnNumber(SaxEventInterpretationContext)
     *  - public static int getLineNumber(SaxEventInterpretationContext)
     *  - protected String getLineColStr(SaxEventInterpretationContext)
     *  - protected String atLine(SaxEventInterpretationContext)
     *  - protected String nearLine(SaxEventInterpretationContext)
     *  ------------------------------------------------------------------*/

    /** --------------------------------------------------------------------
     *  Basic functionality tests
     *  ------------------------------------------------------------------*/

    @Test
    public void testToStringReturnsClassName() {
        TestAction a = new TestAction();
        assertEquals(TestAction.class.getName(), a.toString());
    }

    @Test
    public void testBodyDoesNothingAndDoesNotThrow() throws ActionException {
        TestAction a = new TestAction();
        // body should be a no‑op; we simply verify that no exception is thrown
        a.body(null, null);
        a.body(null, "some text");
    }

    @Test
    public void testBeginAndEndAreInvokedWithCorrectParameters() throws ActionException {
        TestAction a = new TestAction();
        Attributes attrs = new AttributesImpl();
        ((AttributesImpl) attrs).addAttribute("", "", "id", "CDATA", "123");

        SaxEventInterpretationContext ic = icWithLocator(new SimpleLocator(10, 20));

        a.begin(ic, "testElement", attrs);
        assertSame(ic, a.beginIcn);
        assertEquals("testElement", a.beginName);
        assertSame(attrs, a.beginAttrs);

        a.end(ic, "testElement");
        assertSame(ic, a.endIcn);
        assertEquals("testElement", a.endName);
    }

    /** --------------------------------------------------------------------
     *  Edge‑case tests for line/column helpers
     *  ------------------------------------------------------------------*/

    @Test
    public void testGetColumnNumberWhenInterpreterIsNull() {
        // Build an IC with a null interpreter (allowed by the constructor)
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        TestAction a = new TestAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    @Test
    public void testGetColumnNumberWhenLocatorIsNull() {
        // Interpreter exists but returns null locator
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                null, null, null, Collections.emptyList());
        // do NOT set a locator → getLocator() returns null
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, interpreter);
        TestAction a = new TestAction();
        assertEquals(-1, a.getColumnNumber(ic));
    }

    @Test
    public void testGetColumnNumberReturnsActualValue() {
        Locator loc = new SimpleLocator(1, 42);
        SaxEventInterpretationContext ic = icWithLocator(loc);
        TestAction a = new TestAction();
        assertEquals(42, a.getColumnNumber(ic));
    }

    @Test
    public void testGetLineNumberWhenInterpreterIsNull() {
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineNumberWhenLocatorIsNull() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(
                null, null, null, Collections.emptyList());
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, interpreter);
        assertEquals(-1, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineNumberReturnsActualValue() {
        Locator loc = new SimpleLocator(77, 3);
        SaxEventInterpretationContext ic = icWithLocator(loc);
        assertEquals(77, Action.getLineNumber(ic));
    }

    @Test
    public void testGetLineColStrCombinesLineAndColumn() {
        Locator loc = new SimpleLocator(5, 9);
        SaxEventInterpretationContext ic = icWithLocator(loc);
        TestAction a = new TestAction();
        assertEquals("line: 5, column: 9", a.getLineColStr(ic));
    }

    @Test
    public void testAtLineAndNearLineMessages() {
        Locator loc = new SimpleLocator(13, 0);
        SaxEventInterpretationContext ic = icWithLocator(loc);
        TestAction a = new TestAction();
        assertEquals("At line 13", a.atLine(ic));
        assertEquals("Near line 13", a.nearLine(ic));
    }

    /** --------------------------------------------------------------------
     *  Exception‑propagation tests for abstract methods
     *  ------------------------------------------------------------------*/

    @Test(expected = ActionException.class)
    public void testBeginPropagatesActionException() throws ActionException {
        TestAction a = new TestAction();
        a.throwOnBegin = true;
        a.begin(null, "elem", new AttributesImpl());
    }

    @Test(expected = ActionException.class)
    public void testEndPropagatesActionException() throws ActionException {
        TestAction a = new TestAction();
        a.throwOnEnd = true;
        a.end(null, "elem");
    }

    /** --------------------------------------------------------------------
     *  Additional null‑safety checks (the class does not guard against nulls,
     *  but the tests document the current behaviour).
     *  ------------------------------------------------------------------*/

    @Test
    public void testGetLineColStrWhenBothNumbersAreMinusOne() {
        // Both interpreter and locator are null → line/column = -1
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(null, null);
        TestAction a = new TestAction();
        assertEquals("line: -1, column: -1", a.getLineColStr(ic));
    }
}
