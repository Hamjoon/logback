package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

public class NOPActionTest {

    /**
     * Verify that calling {@code begin} with a {@code null} interpretation
     * context and {@code null} attributes does not throw any exception.
     */
    @Test
    public void testBeginWithNullArguments() {
        NOPAction action = new NOPAction();
        // The method is declared to throw ActionException, but the implementation
        // does not throw anything. Passing null is safe because the method body
        // ignores the parameters.
        action.begin(null, "anyElement", null);
        // No assertion needed – the test will fail if an exception is thrown.
    }

    /**
     * Verify that {@code begin} works with a real {@link Attributes} instance.
     * The method should still perform no operation and must not modify the
     * supplied {@code AttributesImpl}.
     */
    @Test
    public void testBeginWithAttributes() {
        NOPAction action = new NOPAction();

        // Create a non‑empty AttributesImpl to ensure the method does not touch it.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "id", "id", "CDATA", "123");

        // Call begin – it must complete silently.
        action.begin(null, "sample", attrs);

        // Verify that the attribute list is unchanged.
        assertEquals(1, attrs.getLength());
        assertEquals("id", attrs.getLocalName(0));
        assertEquals("123", attrs.getValue(0));
    }

    /**
     * Verify that calling {@code end} with a {@code null} interpretation context
     * does not throw any exception.
     */
    @Test
    public void testEndWithNullContext() {
        NOPAction action = new NOPAction();
        action.end(null, "anyElement");
        // No exception means the test passes.
    }

    /**
     * Exercise the action repeatedly with different element names to ensure
     * that internal state (if any) is not altered between invocations.
     */
    @Test
    public void testMultipleInvocations() {
        NOPAction action = new NOPAction();

        String[] elementNames = {"first", "second", "third", "fourth"};
        for (String name : elementNames) {
            // begin with empty attributes
            action.begin(null, name, new AttributesImpl());
            // end
            action.end(null, name);
        }

        // After many calls, the object's class name should still be NOPAction.
        assertEquals(NOPAction.class.getName(), action.getClass().getName());
    }

    /**
     * The {@code toString()} implementation is inherited from {@link Action}
     * (which in turn inherits from {@code Object} unless overridden).  The test
     * simply asserts that the method returns a non‑null string and that the
     * string contains the simple class name – a reasonable expectation for a
     * debugging representation.
     */
    @Test
    public void testToStringIsNonNullAndDescriptive() {
        NOPAction action = new NOPAction();
        String description = action.toString();
        assertNotNull("toString() must not return null", description);
        // The default Object.toString() contains the class name; we check for it.
        assertTrue("toString() should contain the class name",
                description.contains(NOPAction.class.getSimpleName()));
    }

    /**
     * Verify that the action does not interfere with a real
     * {@link SaxEventInterpretationContext} when one is supplied.
     *
     * <p>We cannot construct a full {@code Context} implementation because it
     * belongs to the Logback library and is not part of the allowed API for
     * this test.  However, the {@code SaxEventInterpretationContext} constructor
     * accepts a {@code null} {@code Context} – the implementation tolerates it.
     * The test therefore creates a minimal context (null) and a dummy
     * {@code SaxEventInterpreter} (also null) just to obtain an instance.
     * The action's methods are invoked with this instance and must complete
     * without side effects.</p>
     */
    @Test
    public void testBeginAndEndWithRealInterpretationContext() {
        // Construct a SaxEventInterpretationContext with null dependencies.
        // The constructor signature is (Context, SaxEventInterpreter).
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(null, null);

        NOPAction action = new NOPAction();

        // Call begin and end – they must not modify the context.
        action.begin(ec, "element", new AttributesImpl());
        action.end(ec, "element");

        // Verify that the model stack is still empty (the action does not push/pop).
        assertTrue("Model stack should remain empty after NOPAction execution",
                ec.isModelStackEmpty());
    }
}
