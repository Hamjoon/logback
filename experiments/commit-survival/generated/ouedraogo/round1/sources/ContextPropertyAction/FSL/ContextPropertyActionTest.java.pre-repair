package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextPropertyActionTest {

    /**
     * Verify that {@link ContextPropertyAction#begin(SaxEventInterpretationContext, String, Attributes)}
     * records the expected error message via {@code addError(String)}.
     */
    @Test
    public void testBeginAddsExpectedErrorMessage() throws Exception {
        // Arrange
        ContextPropertyAction realAction = new ContextPropertyAction();
        // Spy on the concrete instance so we can verify calls to the inherited addError method
        ContextPropertyAction actionSpy = Mockito.spy(realAction);

        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);
        String elementName = "contextProperty";

        // Act
        actionSpy.begin(mockEc, elementName, mockAttributes);

        // Assert
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        // Verify that addError(String) was invoked exactly once with the expected message
        verify(actionSpy, times(1)).addError(eq(expectedMessage));
        // No other interaction with the action should have happened
        verifyNoMoreInteractions(actionSpy);
    }

    /**
     * Verify that calling {@code begin} multiple times records an error each time.
     */
    @Test
    public void testBeginCalledMultipleTimesAddsMultipleErrors() throws Exception {
        // Arrange
        ContextPropertyAction action = Mockito.spy(new ContextPropertyAction());
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);
        String elementName = "contextProperty";

        // Act
        action.begin(mockEc, elementName, mockAttributes);
        action.begin(mockEc, elementName, mockAttributes);
        action.begin(mockEc, elementName, mockAttributes);

        // Assert
        String expectedMessage = "The [contextProperty] element has been removed. Please use [property] element instead";
        // The error message should have been added three times
        verify(action, times(3)).addError(eq(expectedMessage));
    }

    /**
     * Verify that {@link ContextPropertyAction#end(SaxEventInterpretationContext, String)} does nothing
     * and does not invoke any of the status‑recording methods inherited from {@code ContextAwareBase}.
     */
    @Test
    public void testEndDoesNothing() throws Exception {
        // Arrange
        ContextPropertyAction action = Mockito.spy(new ContextPropertyAction());
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        String elementName = "contextProperty";

        // Act
        action.end(mockEc, elementName);

        // Assert
        // No status‑recording method (addInfo, addWarn, addError) should have been called
        verify(action, never()).addInfo(anyString());
        verify(action, never()).addInfo(anyString(), any(Throwable.class));
        verify(action, never()).addWarn(anyString());
        verify(action, never()).addWarn(anyString(), any(Throwable.class));
        verify(action, never()).addError(anyString());
        verify(action, never()).addError(anyString(), any(Throwable.class));
        // Also verify that end itself did not delegate to any other method
        verifyNoMoreInteractions(action);
    }

    /**
     * Verify that {@code begin} propagates {@link ActionException} correctly.
     * The current implementation never throws, so this test simply asserts that no exception is thrown.
     */
    @Test
    public void testBeginDoesNotThrowActionException() {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        Attributes mockAttributes = mock(Attributes.class);
        String elementName = "contextProperty";

        // Act & Assert
        try {
            action.begin(mockEc, elementName, mockAttributes);
        } catch (ActionException e) {
            fail("begin should not throw ActionException, but it did: " + e.getMessage());
        }
    }

    /**
     * Verify that {@code end} also does not throw {@link ActionException}.
     */
    @Test
    public void testEndDoesNotThrowActionException() {
        // Arrange
        ContextPropertyAction action = new ContextPropertyAction();
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);
        String elementName = "contextProperty";

        // Act & Assert
        try {
            action.end(mockEc, elementName);
        } catch (ActionException e) {
            fail("end should not throw ActionException, but it did: " + e.getMessage());
        }
    }
}
