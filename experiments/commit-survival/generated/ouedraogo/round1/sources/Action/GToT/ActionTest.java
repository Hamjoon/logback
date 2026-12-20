package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.helpers.LocatorImpl;

import static org.junit.Assert.*;

public class ActionTest {

    /*** --------------------------------------------------------------------
     *  Helper concrete Action used for testing the abstract class.
     *  ----------------------------------------------------------------- ***/
    private static class DummyAction extends Action {
        boolean beginCalled = false;
        boolean endCalled = false;
        SaxEventInterpretationContext beginContext;
        SaxEventInterpretationContext endContext;
        String beginName;
        String endName;
        String beginAttributes;

        @Override
        public void begin(SaxEventInterpretationContext intercon, String name, org.xml.sax.Attributes attributes)
                throws ActionException {
            beginCalled = true;
            beginContext = intercon;
            beginName = name;
            // store a simple representation of attributes for verification
            beginAttributes = attributes != null ? attributes.getValue("test") : null;
        }

        @Override
        public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
            endCalled = true;
            endContext = intercon;
            endName = name;
        }
    }

    /*** --------------------------------------------------------------------
     *  Helper SaxEventInterpreter that allows us to inject a Locator.
     *  ----------------------------------------------------------------- ***/
    private static class TestSaxEventInterpreter extends SaxEventInterpreter {
        private final LocatorImpl locator;

        public TestSaxEventInterpreter(LocatorImpl locator) {
            // All constructor arguments are allowed to be null for the purpose of this test.
            super(null, null, null, null);
            this.locator = locator;
        }

        @Override
        public LocatorImpl getLocator() {
            return locator;
        }
    }

    /*** --------------------------------------------------------------------
     *  1.  Verify that toString() returns the fully‑qualified class name.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testToString() {
        DummyAction action = new DummyAction();
        assertEquals(DummyAction.class.getName(), action.toString());
    }

    /*** --------------------------------------------------------------------
     *  2.  The default body() implementation is a no‑op and must not throw.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testBodyDoesNothing() throws ActionException {
        DummyAction action = new DummyAction();
        // body should simply return without exception
        action.body(null, "any text");
    }

    /*** --------------------------------------------------------------------
     *  3.  getColumnNumber – normal case (interpreter + locator present).
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testGetColumnNumberWithLocator() {
        LocatorImpl locator = new LocatorImpl();
        locator.setColumnNumber(42);
        TestSaxEventInterpreter interpreter = new TestSaxEventInterpreter(locator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);

        DummyAction action = new DummyAction();
        assertEquals(42, action.getColumnNumber(ctx));
    }

    /*** --------------------------------------------------------------------
     *  4.  getColumnNumber – interpreter is null → –1.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testGetColumnNumberNoInterpreter() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        DummyAction action = new DummyAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    /*** --------------------------------------------------------------------
     *  5.  getColumnNumber – interpreter present but locator null → –1.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testGetColumnNumberNoLocator() {
        // interpreter that returns null from getLocator()
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null) {
            @Override
            public LocatorImpl getLocator() {
                return null;
            }
        };
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);
        DummyAction action = new DummyAction();
        assertEquals(-1, action.getColumnNumber(ctx));
    }

    /*** --------------------------------------------------------------------
     *  6.  getLineNumber – normal case (interpreter + locator present).
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testGetLineNumberWithLocator() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(123);
        TestSaxEventInterpreter interpreter = new TestSaxEventInterpreter(locator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretContext(null, interpreter);

        assertEquals(123, Action.getLineNumber(ctx));
    }

    /*** --------------------------------------------------------------------
     *  7.  getLineNumber – interpreter null → –1.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testGetLineNumberNoInterpreter() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    /*** --------------------------------------------------------------------
     *  8.  getLineNumber – interpreter present but locator null → –1.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testGetLineNumberNoLocator() {
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null) {
            @Override
            public LocatorImpl getLocator() {
                return null;
            }
        };
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);
        assertEquals(-1, Action.getLineNumber(ctx));
    }

    /*** --------------------------------------------------------------------
     *  9.  getLineColStr combines line and column numbers correctly.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testGetLineColStr() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(10);
        locator.setColumnNumber(20);
        TestSaxEventInterpreter interpreter = new TestSaxEventInterpreter(locator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);

        DummyAction action = new DummyAction();
        String expected = "line: 10, column: 20";
        assertEquals(expected, action.getLineColStr(ctx));
    }

    /*** --------------------------------------------------------------------
     * 10.  atLine – formatted string with line number.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testAtLine() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(55);
        TestSaxEventInterpreter interpreter = new TestSaxEventInterpreter(locator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);

        DummyAction action = new DummyAction();
        assertEquals("At line 55", action.atLine(ctx));
    }

    /*** --------------------------------------------------------------------
     * 11.  nearLine – formatted string with line number.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testNearLine() {
        LocatorImpl locator = new LocatorImpl();
        locator.setLineNumber(77);
        TestSaxEventInterpreter interpreter = new TestSaxEventInterpreter(locator);
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, interpreter);

        DummyAction action = new DummyAction();
        assertEquals("Near line 77", action.nearLine(ctx));
    }

    /*** --------------------------------------------------------------------
     * 12.  Verify that the abstract begin/end methods are invoked correctly.
     *      The dummy implementation records the parameters.
     *  ----------------------------------------------------------------- ***/
    @Test
    public void testBeginAndEndInvocation() throws ActionException {
        DummyAction action = new DummyAction();

        // Minimal Attributes implementation – we only need getValue("test")
        org.xml.sax.Attributes attrs = new org.xml.sax.helpers.AttributesImpl();
        ((org.xml.sax.helpers.AttributesImpl) attrs).addAttribute("", "test", "test", "CDATA", "value123");

        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null,
                new TestSaxEventInterpreter(new LocatorImpl()));

        // invoke begin
        action.begin(ctx, "elementName", attrs);
        assertTrue(action.beginCalled);
        assertEquals(ctx, action.beginContext);
        assertEquals("elementName", action.beginName);
        assertEquals("value123", action.beginAttributes);

        // invoke end
        action.end(ctx, "elementName");
        assertTrue(action.endCalled);
        assertEquals(ctx, action.endContext);
        assertEquals("elementName", action.endName);
    }

    /*** --------------------------------------------------------------------
     * 13.  Edge case – begin throws an ActionException and propagates.
     *  ----------------------------------------------------------------- ***/
    @Test(expected = ActionException.class)
    public void testBeginThrowsException() throws ActionException {
        Action throwingAction = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext intercon, String name,
                              org.xml.sax.Attributes attributes) throws ActionException {
                throw new ActionException("forced");
            }

            @Override
            public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
                // no‑op
            }
        };
        throwingAction.begin(new SaxEventInterpretationContext(null, null), "any", null);
    }

    /*** --------------------------------------------------------------------
     * 14.  Edge case – end throws an ActionException and propagates.
     *  ----------------------------------------------------------------- ***/
    @Test(expected = ActionException.class)
    public void testEndThrowsException() throws ActionException {
        Action throwingAction = new Action() {
            @Override
            public void begin(SaxEventInterpretationContext intercon, String name,
                              org.xml.sax.Attributes attributes) throws ActionException {
                // no‑op
            }

            @Override
            public void end(SaxEventInterpretationContext intercon, String name) throws ActionException {
                throw new ActionException("forced");
            }
        };
        throwingAction.end(new SaxEventInterpretationContext(null, null), "any");
    }
}
