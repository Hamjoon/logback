package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContextTest {

    /**
     * A tiny concrete subclass that allows us to capture calls to {@code addError}
     * and to inject a failing {@code getProperty} implementation.
     */
    private static class TestableSaxEventInterpretationContext extends SaxEventInterpretationContext {
        String capturedErrorMessage;
        Throwable capturedErrorCause;

        public TestableSaxEventInterpretationContext(Context ctx, SaxEventInterpreter sei) {
            super(ctx, sei);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            this.capturedErrorMessage = msg;
            this.capturedErrorCause = ex;
        }

        @Override
        public String getProperty(String key) {
            if ("bad".equals(key)) {
                throw new IllegalArgumentException("forced failure for key: " + key);
            }
            // delegate to the real context (which may be null)
            return super.getProperty(key);
        }
    }

    // -------------------------------------------------------------------------
    // Constructor / basic getters
    // -------------------------------------------------------------------------

    @Test
    public void constructor_assignsFields() {
        Context dummyContext = null; // we deliberately use null – the class does not touch it in the ctor
        SaxEventInterpreter dummyInterpreter = null;
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(dummyContext, dummyInterpreter);

        assertNull(ctx.getContext()); // because we passed null
        assertNull(ctx.getSaxEventInterpreter());
        assertTrue(ctx.isModelStackEmpty());
    }

    // -------------------------------------------------------------------------
    // Model stack handling
    // -------------------------------------------------------------------------

    @Test
    public void peekModel_returnsNullWhenStackIsEmpty() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        assertNull(ctx.peekModel());
    }

    @Test
    public void pushPeekAndPopModel_workAsExpected() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        Model m1 = new Model();
        Model m2 = new Model();

        ctx.pushModel(m1);
        assertFalse(ctx.isModelStackEmpty());
        assertSame(m1, ctx.peekModel());

        ctx.pushModel(m2);
        assertSame(m2, ctx.peekModel());

        // pop should return the last pushed model
        assertSame(m2, ctx.popModel());
        assertSame(m1, ctx.peekModel());

        // final pop leaves the stack empty
        assertSame(m1, ctx.popModel());
        assertTrue(ctx.isModelStackEmpty());
        assertNull(ctx.peekModel());
    }

    @Test
    public void getCopyOfModelStack_returnsIndependentCopy() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        Model m1 = new Model();
        Model m2 = new Model();
        ctx.pushModel(m1);
        ctx.pushModel(m2);

        Stack<Model> copy = ctx.getCopyOfModelStack();
        assertNotSame(ctx.getCopyOfModelStack(), copy);
        assertEquals(2, copy.size());
        assertSame(m1, copy.get(0));
        assertSame(m2, copy.get(1));

        // modify original stack and ensure copy is unchanged
        ctx.popModel(); // removes m2
        assertEquals(2, copy.size()); // copy still has both
        assertEquals(1, ctx.getCopyOfModelStack().size());
    }

    // -------------------------------------------------------------------------
    // Property related methods
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void getProperty_delegatesToContext_andThrowsWhenContextIsNull() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        ctx.getProperty("anyKey"); // should NPE because context is null
    }

    @Test
    public void getCopyOfPropertyMap_alwaysReturnsNull() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        assertNull(ctx.getCopyOfPropertyMap());
    }

    // -------------------------------------------------------------------------
    // subst method – happy path
    // -------------------------------------------------------------------------

    @Test
    public void subst_returnsNullWhenInputIsNull() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        assertNull(ctx.subst(null));
    }

    @Test
    public void subst_returnsSameStringWhenNoVariablesPresent() {
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        String input = "plain-text";
        assertEquals(input, ctx.subst(input));
    }

    // -------------------------------------------------------------------------
    // subst method – error handling path
    // -------------------------------------------------------------------------

    @Test
    public void subst_catchesExceptionAndCallsAddError() {
        // The Testable subclass throws IllegalArgumentException for the key "bad"
        TestableSaxEventInterpretationContext ctx = new TestableSaxEventInterpretationContext(null, null);
        String valueWithBadVar = "${bad}";
        // OptionHelper.substVars will invoke ctx.getProperty("bad") -> IllegalArgumentException
        String result = ctx.subst(valueWithBadVar);

        // The method should return the original value when an exception occurs
        assertEquals(valueWithBadVar, result);

        // The error message recorded by our overridden addError must contain the problematic value
        assertNotNull(ctx.capturedErrorMessage);
        assertTrue(ctx.capturedErrorMessage.contains(valueWithBadVar));

        // The cause should be the IllegalArgumentException we forced
        assertNotNull(ctx.capturedErrorCause);
        assertTrue(ctx.capturedErrorCause instanceof IllegalArgumentException);
        assertEquals("forced failure for key: bad", ctx.capturedErrorCause.getMessage());
    }

    // -------------------------------------------------------------------------
    // getSaxEventInterpreter getter
    // -------------------------------------------------------------------------

    @Test
    public void getSaxEventInterpreter_returnsConstructorValue() {
        // We can safely pass null because the getter simply returns the field.
        SaxEventInterpretationContext ctx = new SaxEventInterpretationContext(null, null);
        assertNull(ctx.getSaxEventInterpreter());

        // When a real interpreter instance is supplied the getter must return it.
        // Create a minimal interpreter – all arguments can be null because we never invoke its behaviour.
        SaxEventInterpreter interpreter = new SaxEventInterpreter(null, null, null, null);
        SaxEventInterpretationContext ctx2 = new SaxEventInterpretationContext(null, interpreter);
        assertSame(interpreter, ctx2.getSaxEventInterpreter());
    }
}
