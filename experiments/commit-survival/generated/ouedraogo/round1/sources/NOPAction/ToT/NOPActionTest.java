package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link NOPAction}.
 *
 * <p>
 * The {@code NOPAction} deliberately performs no operation in its {@code begin}
 * and {@code end} methods.  The tests therefore concentrate on the following
 * expectations:
 *
 * <ul>
 *   <li>No exception is thrown when the methods are invoked with any (including {@code null}) arguments.</li>
 *   <li>The supplied {@link SaxEventInterpretationContext} is left unchanged
 *       (model stack, property map, etc.).</li>
 *   <li>Inherited methods such as {@code toString()} return a non‑null value.</li>
 * </ul>
 *
 * <p>Only the public constructors and methods that appear in the supplied
 * source code or dependency signatures are used – no additional mocking of
 * library abstractions is performed.
 */
public class NOPActionTest {

    /**
     * Helper that creates a minimal, functional {@link SaxEventInterpretationContext}
     * using Mockito‑created concrete collaborators.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // {@code Context} and {@code SaxEventInterpreter} are concrete classes;
        // Mockito can safely create instances of them.
        Context mockContext = Mockito.mock(Context.class);
        SaxEventInterpreter mockInterpreter = Mockito.mock(SaxEventInterpreter.class);
        return new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

    @Test
    public void testBeginDoesNothingWithNullAttributes() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Pre‑condition: the model stack is empty.
        assertTrue("Model stack must be empty before begin()", ec.isModelStackEmpty());

        // The method should accept a null Attributes argument without throwing.
        action.begin(ec, "anyElement", null);

        // Post‑condition: the model stack must still be empty.
        assertTrue("Model stack must remain empty after begin()", ec.isModelStackEmpty());
    }

    @Test
    public void testBeginDoesNothingWithNonNullAttributes() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Create a dummy Attributes instance using Mockito.
        Attributes mockAttributes = Mockito.mock(Attributes.class);
        Mockito.when(mockAttributes.getLength()).thenReturn(0);

        // Ensure no exception is thrown.
        action.begin(ec, "element", mockAttributes);

        // Verify that the context is still untouched.
        assertTrue("Model stack must stay empty after begin() with attributes", ec.isModelStackEmpty());
    }

    @Test
    public void testEndDoesNothing() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Ensure the stack is empty before calling end().
        assertTrue("Model stack must be empty before end()", ec.isModelStackEmpty());

        // Call end(); it must not throw and must not modify the context.
        action.end(ec, "anyElement");

        assertTrue("Model stack must remain empty after end()", ec.isModelStackEmpty());
    }

    @Test
    public void testBeginAndEndDoNotAlterContextState() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Capture the initial state of the property map (should be empty).
        int initialPropertyCount = ec.getCopyOfPropertyMap().size();
        // Capture the initial model‑stack snapshot.
        java.util.Stack<Model> initialStackSnapshot = ec.getCopyOfModelStack();

        // Invoke both lifecycle methods.
        action.begin(ec, "elem", null);
        action.end(ec, "elem");

        // Verify that the property map is unchanged.
        assertEquals("Property map size must be unchanged",
                initialPropertyCount, ec.getCopyOfPropertyMap().size());

        // Verify that the model stack is unchanged (same size and same elements).
        assertEquals("Model stack size must be unchanged",
                initialStackSnapshot.size(), ec.getCopyOfModelStack().size());
        assertEquals("Model stack contents must be unchanged",
                initialStackSnapshot, ec.getCopyOfModelStack());
    }

    @Test
    public void testToStringReturnsNonNull() {
        NOPAction action = new NOPAction();
        String s = action.toString();
        assertNotNull("toString() must not return null", s);
        // The default implementation from Action includes the class name; check a hint.
        assertTrue("toString() should contain class name", s.contains("NOPAction"));
    }
}
