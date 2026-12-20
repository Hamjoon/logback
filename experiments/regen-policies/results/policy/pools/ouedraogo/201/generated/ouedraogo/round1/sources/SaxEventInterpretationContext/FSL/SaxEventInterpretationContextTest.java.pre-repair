package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import java.util.List;
import java.util.Stack;

import static org.junit.Assert.*;

public class SaxEventInterpretationContextTest {

    /**
     * Helper method to create a minimal, fully‑functional Context instance.
     * ContextBase is the standard concrete implementation shipped with Logback.
     */
    private Context createContext() {
        ContextBase ctx = new ContextBase();
        ctx.setName("test-context");
        return ctx;
    }

    @Test
    public void testSaxEventInterpreterGetter() {
        Context ctx = createContext();
        SaxEventInterpreter interpreter = new SaxEventInterpreter(ctx, null, null, null);
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, interpreter);

        assertSame("The interpreter returned by getSaxEventInterpreter() must be the one supplied to the constructor",
                interpreter, ic.getSaxEventInterpreter());
    }

    @Test
    public void testModelStackBasicOperations() {
        Context ctx = createContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        // Initially the stack must be empty
        assertTrue("Stack should be empty initially", ic.isModelStackEmpty());
        assertNull("peekModel() must return null when stack is empty", ic.peekModel());

        // Push a model and verify visibility
        Model modelA = new Model();
        modelA.setTag("A");
        ic.pushModel(modelA);

        assertFalse("Stack should not be empty after push", ic.isModelStackEmpty());
        assertSame("peekModel() must return the model that was just pushed", modelA, ic.peekModel());

        // Push a second model
        Model modelB = new Model();
        modelB.setTag("B");
        ic.pushModel(modelB);
        assertSame("peekModel() must now return the second model (LIFO)", modelB, ic.peekModel());

        // Pop should return models in reverse order
        Model popped = ic.popModel();
        assertSame("First pop must return the last pushed model", modelB, popped);
        assertSame("After popping B, peekModel() must return A again", modelA, ic.peekModel());

        popped = ic.popModel();
        assertSame("Second pop must return the first pushed model", modelA, popped);
        assertTrue("Stack must be empty after popping all elements", ic.isModelStackEmpty());
        assertNull("peekModel() must return null after all pops", ic.peekModel());
    }

    @Test
    public void testGetCopyOfModelStackIsIndependent() {
        Context ctx = createContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        Model m1 = new Model();
        m1.setTag("first");
        Model m2 = new Model();
        m2.setTag("second");

        ic.pushModel(m1);
        ic.pushModel(m2);

        Stack<Model> copy = ic.getCopyOfModelStack();

        // The copy must contain the same elements in the same order
        assertEquals("Copy must have same size as original stack", 2, copy.size());
        assertSame("First element in copy must be the bottom of original stack (m1)", m1, copy.get(0));
        assertSame("Second element in copy must be the top of original stack (m2)", m2, copy.get(1));

        // Modifying the original stack must not affect the copy
        ic.popModel(); // removes m2
        assertEquals("Copy size must remain unchanged after original stack modification", 2, copy.size());
        assertSame("Copy still holds the original top element", m2, copy.get(1));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testAddSubstitutionPropertyThrows() {
        Context ctx = createContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        ic.addSubstitutionProperty("key", "value");
    }

    @Test
    public void testGetPropertyDelegatesToContext() {
        Context ctx = createContext();
        ctx.putProperty("myKey", "myValue");

        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertEquals("getProperty() must delegate to the underlying Context",
                "myValue", ic.getProperty("myKey"));
    }

    @Test
    public void testGetCopyOfPropertyMapReturnsNull() {
        Context ctx = createContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertNull("getCopyOfPropertyMap() is defined to return null in this class", ic.getCopyOfPropertyMap());
    }

    @Test
    public void testSubstReplacesVariables() {
        Context ctx = createContext();
        ctx.putProperty("host", "localhost");
        ctx.putProperty("port", "8080");

        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        String original = "http://${host}:${port}/service";
        String expected = "http://localhost:8080/service";

        String result = ic.subst(original);
        assertEquals("subst() must replace ${host} and ${port} with values from the Context", expected, result);
    }

    @Test
    public void testSubstReturnsNullForNullInput() {
        Context ctx = createContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);
        assertNull("subst(null) must return null", ic.subst(null));
    }

    @Test
    public void testSubstHandlesOptionHelperExceptionGracefully() {
        // To trigger an exception we use a malformed variable expression that causes
        // OptionHelper.substVars to throw an IllegalArgumentException.
        // The exact exception type is not important – the class under test catches both
        // ScanException and IllegalArgumentException.
        Context ctx = createContext();
        SaxEventInterpretationContext ic = new SaxEventInterpretationContext(ctx, null);

        String malformed = "${unclosed";
        String result = ic.subst(malformed);

        // When an exception occurs, the original value must be returned unchanged.
        assertEquals("On substitution error, the original string must be returned", malformed, result);
    }
}
