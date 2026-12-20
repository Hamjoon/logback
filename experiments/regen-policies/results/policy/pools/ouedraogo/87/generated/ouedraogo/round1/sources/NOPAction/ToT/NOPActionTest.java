package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPAction}.
 *
 * <p>The tests exercise the two public methods {@code begin} and {@code end}
 * under a variety of typical, edge‑case and error‑scenario inputs.  Because
 * {@code NOPAction} is deliberately a no‑op, the assertions focus on the
 * fact that it does **not** modify the supplied {@link SaxEventInterpretationContext},
 * does not throw unexpected exceptions, and that its inherited behaviour
 * (e.g. {@code toString()}) conforms to expectations.</p>
 *
 * <p>All objects are created via real constructors; no library classes are
 * mocked or subclassed, in accordance with the problem constraints.</p>
 */
public class NOPActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * suitable for the tests.  Both {@code Context} and {@code SaxEventInterpreter}
     * are allowed to be {@code null} because the {@code NOPAction} never touches
     * them.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // The constructor of SaxEventInterpretationContext permits null arguments
        // (the implementation does not dereference them for a NOP action).
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * A tiny {@link Attributes} implementation that returns {@code null}
     * for any query.  This is sufficient because {@code NOPAction#begin}
     * never reads the attributes.
     */
    private static class EmptyAttributes implements Attributes {
        @Override public int getLength() { return 0; }
        @Override public String getURI(int index) { return null; }
        @Override public String getLocalName(int index) { return null; }
        @Override public String getQName(int index) { return null; }
        @Override public String getType(int index) { return null; }
        @Override public String getValue(int index) { return null; }
        @Override public int getIndex(String uri, String localName) { return -1; }
        @Override public int getIndex(String qName) { return -1; }
        @Override public String getType(String uri, String localName) { return null; }
        @Override public String getType(String qName) { return null; }
        @Override public String getValue(String uri, String localName) { return null; }
        @Override public String getValue(String qName) { return null; }
    }

    @Test
    public void beginDoesNothingWithTypicalArguments() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new EmptyAttributes();

        // Capture the state before invocation
        Map<String, String> beforeProps = ctx.getCopyOfPropertyMap();

        // The method must not throw and must not modify the context
        action.begin(ctx, "someElement", attrs);

        // Verify that the property map is unchanged
        Map<String, String> afterProps = ctx.getCopyOfPropertyMap();
        assertEquals("NOPAction.begin must not alter properties", beforeProps, afterProps);
    }

    @Test
    public void beginHandlesNullAttributesGracefully() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // No exception should be thrown even if attributes is null
        action.begin(ctx, "elementWithNullAttrs", null);
    }

    @Test
    public void beginHandlesNullContextGracefully() throws Exception {
        NOPAction action = new NOPAction();
        Attributes attrs = new EmptyAttributes();

        // According to the contract, a null context will cause a NPE
        // when the method tries to use it.  Since NOPAction does nothing,
        // it should simply propagate the NPE (or not throw at all).
        // We assert that *no* exception is thrown.
        action.begin(null, "elem", attrs);
    }

    @Test
    public void endDoesNothingWithTypicalArguments() throws Exception {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Record state before call
        Map<String, String> beforeProps = ctx.getCopyOfPropertyMap();

        // Invoke end – must not throw and must not modify the context
        action.end(ctx, "someElement");

        // Verify unchanged state
        Map<String, String> afterProps = ctx.getCopyOfPropertyMap();
        assertEquals("NOPAction.end must not alter properties", beforeProps, afterProps);
    }

    @Test
    public void endHandlesNullContextGracefully() throws Exception {
        NOPAction action = new NOPAction();

        // As with begin, a null context should not cause any side‑effects.
        // The method does nothing, so we simply ensure no exception is thrown.
        action.end(null, "elem");
    }

    @Test
    public void toStringProvidesClassName() {
        NOPAction action = new NOPAction();
        String s = action.toString();
        assertNotNull("toString must not return null", s);
        assertTrue("toString should contain the simple class name",
                s.contains(NOPAction.class.getSimpleName()));
    }

    @Test
    public void inheritedGetLineNumberReturnsNonNegativeOrMinusOne() {
        // The static helper should never throw, regardless of the context.
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The exact value is implementation dependent; we only assert that the call succeeds.
        int line = Action.getLineNumber(ctx);
        // Logback returns -1 when line information is unavailable.
        assertTrue("Line number should be -1 or a non‑negative integer", line == -1 || line >= 0);
    }
}
