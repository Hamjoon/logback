package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.spi.ContextAwareBase;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.action.NOPAction;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.helpers.AttributesImpl;

import static org.junit.Assert.*;

/**
 * Comprehensive unit tests for {@link NOPAction}.
 *
 * The class under test does nothing in its {@code begin} and {@code end}
 * methods.  The tests therefore focus on:
 *
 * <ul>
 *   <li>Method signatures (no {@link ActionException} is thrown).</li>
 *   <li>Robustness when {@code null} values are supplied for any argument.</li>
 *   <li>Behaviour when a non‑null but otherwise unused {@link Attributes}
 *       instance is supplied.</li>
 *   <li>Repeated invocations do not alter observable state.</li>
 *   <li>Correct inheritance hierarchy.</li>
 * </ul>
 *
 * No mocking or subclassing of library abstract classes/interfaces is performed;
 * only real concrete types that are part of the public API are used.
 */
public class NOPActionTest {

    /**
     * Helper that creates a minimal {@link SaxEventInterpretationContext}
     * without requiring a real {@link ch.qos.logback.core.Context}
     * or {@link SaxEventInterpreter}.  Both arguments are allowed to be
     * {@code null} by the constructor contract.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        // Both parameters are permitted to be null – the NOPAction does not
        // touch the context, so this is safe for our tests.
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void beginShouldDoNothingWhenAllArgumentsAreNull() {
        NOPAction action = new NOPAction();
        // No exception should be thrown – the method signature declares
        // ActionException, but the implementation never throws it.
        try {
            action.begin(null, null, null);
        } catch (Exception e) {
            fail("begin(null, null, null) should not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void endShouldDoNothingWhenAllArgumentsAreNull() {
        NOPAction action = new NOPAction();
        try {
            action.end(null, null);
        } catch (Exception e) {
            fail("end(null, null) should not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void beginShouldAcceptNonNullContextAndAttributesWithoutSideEffects() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        // Build a non‑empty Attributes instance – its content must be ignored.
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "attr1", "attr1", "CDATA", "value1");
        attrs.addAttribute("", "attr2", "attr2", "CDATA", "value2");

        try {
            action.begin(ctx, "someElement", attrs);
        } catch (Exception e) {
            fail("begin with a real Attributes instance should not throw, but threw: " + e);
        }

        // Verify that the context state is unchanged.
        // Since we passed a context with null backing objects, there is nothing
        // observable to change; the test therefore simply ensures the call
        // completed without exception.
    }

    @Test
    public void endShouldAcceptNonNullContextAndNameWithoutSideEffects() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();

        try {
            action.end(ctx, "someElement");
        } catch (Exception e) {
            fail("end with a non‑null context should not throw, but threw: " + e);
        }
    }

    @Test
    public void multipleInvocationsDoNotAlterState() {
        NOPAction action = new NOPAction();
        SaxEventInterpretationContext ctx = createInterpretationContext();
        Attributes attrs = new AttributesImpl();

        // Call begin/end repeatedly.
        for (int i = 0; i < 10; i++) {
            try {
                action.begin(ctx, "elem" + i, attrs);
                action.end(ctx, "elem" + i);
            } catch (Exception e) {
                fail("Repeated invocation #" + i + " threw an exception: " + e);
            }
        }

        // No observable state exists to verify, but the absence of exceptions
        // after many calls demonstrates idempotence.
    }

    @Test
    public void actionIsInstanceOfExpectedSuperTypes() {
        NOPAction action = new NOPAction();

        // Verify inheritance hierarchy.
        assertTrue("NOPAction should be an instance of Action", action instanceof Action);
        assertTrue("NOPAction should be an instance of ContextAwareBase", action instanceof ContextAwareBase);
    }

    @Test
    public void toStringReturnsNonNullValue() {
        NOPAction action = new NOPAction();
        String description = action.toString();
        assertNotNull("toString() must never return null", description);
        // The concrete implementation in the parent class typically returns the
        // class name; we simply ensure it contains the simple class name.
        assertTrue("toString() should contain the class name",
                description.contains(NOPAction.class.getSimpleName()));
    }
}
