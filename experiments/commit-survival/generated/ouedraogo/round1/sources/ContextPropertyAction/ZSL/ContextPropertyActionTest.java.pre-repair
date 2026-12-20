package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextPropertyActionTest {

    private static final String EXPECTED_ERROR_MESSAGE =
            "The [contextProperty] element has been removed. Please use [property] element instead";

    /**
     * Helper method to create a minimal {@link SaxEventInterpretationContext}.
     * The constructor accepts {@code null} for both {@code Context} and {@code SaxEventInterpreter}
     * because {@link ContextPropertyAction#begin} does not use the context at all.
     */
    private SaxEventInterpretationContext createInterpretationContext() {
        return new SaxEventInterpretationContext(null, null);
    }

    @Test
    public void beginShouldAddSpecificErrorMessage() throws ActionException {
        // Arrange
        ContextPropertyAction action = Mockito.spy(new ContextPropertyAction());
        SaxEventInterpretationContext ec = createInterpretationContext();
        Attributes attrs = mock(Attributes.class); // attributes are irrelevant for this action

        // Act
        action.begin(ec, "contextProperty", attrs);

        // Assert
        // Verify that the protected method addError from ContextAwareBase was invoked
        // with the exact expected message.
        verify(action, times(1)).addError(EXPECTED_ERROR_MESSAGE);
    }

    @Test
    public void beginShouldAddErrorMessageEvenWhenAttributesAreNull() throws ActionException {
        // Arrange
        ContextPropertyAction action = Mockito.spy(new ContextPropertyAction());
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Act
        action.begin(ec, "contextProperty", null);

        // Assert
        verify(action, times(1)).addError(EXPECTED_ERROR_MESSAGE);
    }

    @Test
    public void endShouldDoNothingAndNotThrow() throws ActionException {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = createInterpretationContext();

        // Act & Assert
        // The end method is a no‑op; it must not throw any exception.
        action.end(ec, "contextProperty");
    }

    @Test
    public void beginAndEndSequenceDoesNotThrow() throws ActionException {
        // This test ensures that a typical usage pattern (begin followed by end)
        // completes without any unexpected exceptions.
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext ec = createInterpretationContext();
        Attributes attrs = mock(Attributes.class);

        // Begin
        action.begin(ec, "contextProperty", attrs);
        // End
        action.end(ec, "contextProperty");
        // If we reach this point, no exception was thrown.
    }
}
