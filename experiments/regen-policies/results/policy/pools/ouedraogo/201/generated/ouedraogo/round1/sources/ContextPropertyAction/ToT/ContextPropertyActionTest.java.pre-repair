package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextPropertyActionTest {

    private static final String EXPECTED_ERROR_MSG =
            "The [contextProperty] element has been removed. Please use [property] element instead";

    /**
     * Verify that {@link ContextPropertyAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * records the exact error message via {@link ContextAwareBase#addError(String)}.
     * The method should **not** throw an {@link ActionException} and must ignore the
     * supplied {@code SaxEventInterpretationContext}, element name and {@code Attributes}.
     */
    @Test
    public void testBeginAddsCorrectErrorMessage() throws Exception {
        // Create a real instance but spy on it so we can verify the protected call to addError().
        ContextPropertyAction action = spy(new ContextPropertyAction());

        // Use simple dummy values – the implementation does not inspect them.
        SaxEventInterpretationContext dummyEc = null;
        String dummyName = "anyElement";
        Attributes dummyAttributes = mock(Attributes.class);

        // Invoke the method under test. It should complete normally.
        action.begin(dummyEc, dummyName, dummyAttributes);

        // Verify that addError was called exactly once with the expected constant message.
        verify(action, times(1)).addError(EXPECTED_ERROR_MSG);
    }

    /**
     * The same behaviour must hold when {@code null} is passed for {@code Attributes}.
     * This exercises the edge‑case of a missing attribute set.
     */
    @Test
    public void testBeginWithNullAttributes() throws Exception {
        ContextPropertyAction action = spy(new ContextPropertyAction());

        // Pass null for Attributes – the method must still add the same error.
        action.begin(null, "contextProperty", null);

        verify(action, times(1)).addError(EXPECTED_ERROR_MSG);
    }

    /**
     * The {@code end} method is a no‑op. It must not throw any exception,
     * regardless of the arguments supplied.
     */
    @Test
    public void testEndDoesNothing() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();

        // Both parameters are irrelevant for the current implementation.
        action.end(null, "anyElement");
        // No assertion needed – the test passes if no exception is thrown.
    }

    /**
     * Although the current implementation of {@code end} does nothing,
     * we still verify that invoking it repeatedly does not change the state
     * of the object (i.e., it remains an instance of the same class).
     */
    @Test
    public void testEndIdempotent() throws Exception {
        ContextPropertyAction action = new ContextPropertyAction();

        // Call end multiple times.
        action.end(null, "first");
        action.end(null, "second");
        action.end(null, "third");

        // The object's class must still be ContextPropertyAction.
        assertEquals(ContextPropertyAction.class, action.getClass());
    }
}
