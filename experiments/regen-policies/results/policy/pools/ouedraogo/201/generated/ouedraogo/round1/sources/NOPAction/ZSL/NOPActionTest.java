package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link NOPAction}.
 *
 * <p>The {@code NOPAction} class implements two methods – {@code begin} and {@code end} –
 * that intentionally contain no logic.  The purpose of this test class is therefore
 * to verify that these methods:
 *
 * <ul>
 *   <li>accept {@code null} and non‑null arguments without throwing.</li>
 *   <li>do not alter the supplied {@link SaxEventInterpretationContext} in any way.</li>
 *   <li>can be invoked repeatedly without side‑effects.</li>
 *   <li>behave correctly with respect to inheritance (e.g., {@code toString()}).</li>
 * </ul>
 *
 * <p>Only the public constructors and methods that appear in the supplied source
 * snippets are used – no mocking of library classes is performed.</p>
 */
public class NOPActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}.
     *
     * <p>The constructor requires a {@link Context} and a {@link SaxEventInterpreter}.
     * Both are optional for the behaviour we are testing, therefore {@code null}
     * values are acceptable.</p>
     *
     * @return a fresh {@code SaxEventInterpretationContext}
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both arguments are allowed to be null – the NOPAction never dereferences them.
        return new SaxEventInterpretationContext(null, null);
    }

    /**
     * Verify that {@code begin} does not throw when all arguments are {@code null}.
     */
    @Test
    public void beginDoesNotThrowWithNullArguments() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = null;
        String elementName = null;
        org.xml.sax.Attributes attrs = null;

        // The method is declared to throw ActionException, but NOPAction's implementation
        // never does.  The test simply ensures no exception propagates.
        action.begin(ctx, elementName, attrs);
    }

    /**
     * Verify that {@code end} does not throw when all arguments are {@code null}.
     */
    @Test
    public void endDoesNotThrowWithNullArguments() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = null;
        String elementName = null;

        action.end(ctx, elementName);
    }

    /**
     * Verify that calling {@code begin} with a fully‑initialised context does not
     * modify the context's property map.
     */
    @Test
    public void beginDoesNotAlterInterpretationContext() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Populate the context with a known property.
        ctx.addSubstitutionProperty("key", "initialValue");
        assertEquals("initialValue", ctx.getProperty("key"));

        // Capture a snapshot of the property map before invocation.
        java.util.Map<String, String> before = ctx.getCopyOfPropertyMap();

        // Invoke begin with a dummy attribute implementation (null is acceptable as well).
        action.begin(ctx, "dummyElement", null);

        // After invocation the property map must be identical.
        java.util.Map<String, String> after = ctx.getCopyOfPropertyMap();
        assertEquals("Property map should remain unchanged after begin()", before, after);
        assertEquals("Property value must stay the same after begin()", "initialValue", ctx.getProperty("key"));
    }

    /**
     * Verify that calling {@code end} does not alter the interpretation context.
     */
    @Test
    public void endDoesNotAlterInterpretationContext() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Add a property and verify it exists.
        ctx.addSubstitutionProperty("anotherKey", "value123");
        assertEquals("value123", ctx.getProperty("anotherKey"));

        java.util.Map<String, String> before = ctx.getCopyOfPropertyMap();

        // Call end.
        action.end(ctx, "someElement");

        java.util.Map<String, String> after = ctx.getCopyOfPropertyMap();
        assertEquals("Property map should remain unchanged after end()", before, after);
        assertEquals("Property value must stay the same after end()", "value123", ctx.getProperty("anotherKey"));
    }

    /**
     * Repeated invocations of {@code begin} and {@code end} must remain side‑effect‑free.
     */
    @Test
    public void repeatedInvocationsAreIdempotent() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Seed the context with multiple properties.
        ctx.addSubstitutionProperty("a", "1");
        ctx.addSubstitutionProperty("b", "2");
        ctx.addSubstitutionProperty("c", "3");

        java.util.Map<String, String> baseline = ctx.getCopyOfPropertyMap();

        // Perform a series of begin/end calls.
        for (int i = 0; i < 5; i++) {
            action.begin(ctx, "elem" + i, null);
            action.end(ctx, "elem" + i);
        }

        // Verify that nothing changed.
        java.util.Map<String, String> after = ctx.getCopyOfPropertyMap();
        assertEquals("Repeated calls should not mutate the context", baseline, after);
    }

    /**
     * The {@code toString()} method is inherited from {@link Action}.  The default
     * implementation returns the class name; this test merely ensures that the
     * method executes without throwing and returns a non‑null string containing the
     * class simple name.
     */
    @Test
    public void toStringProvidesClassName() {
        NOPAction action = new NOPAction();
        String description = action.toString();
        assertNotNull("toString() must not return null", description);
        assertTrue("toString() should contain the simple class name",
                description.contains(NOPAction.class.getSimpleName()));
    }

    /**
     * Verify that the action is an instance of {@link Action} and therefore
     * inherits the helper methods such as {@code getColumnNumber}.
     * The helper methods are protected; we test accessibility via a subclass
     * defined inside the test.
     */
    @Test
    public void actionInheritanceStructureIsCorrect() {
        class TestAction extends NOPAction {
            int exposeGetColumnNumber(SaxEventInterpretationContext ctx) {
                // The protected method is accessible from the subclass.
                return getColumnNumber(ctx);
            }
        }

        TestAction testAction = new TestAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // The default implementation of getColumnNumber in Action returns -1
        // when location information is unavailable.  We assert that the call
        // succeeds and returns an int (the exact value is not part of the contract).
        int col = testAction.exposeGetColumnNumber(ctx);
        // No specific contract, just ensure the method runs without exception.
        assertTrue("Column number should be a non‑negative integer or -1", col == -1 || col >= 0);
    }
}
