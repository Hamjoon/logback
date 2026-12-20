package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link SaxEventInterpreter#callBeginAction(Action, String, Attributes)}.
 *
 * The test verifies that the supplied {@link Action} receives a call to its
 * {@code begin} method with the exact {@link Context}, tag name and {@link Attributes}
 * that were passed to {@code callBeginAction}.
 *
 * The test uses a real {@link SaxEventInterpreter} instance (constructed with a
 * simple {@link ContextBase}) and a Mockito mock for the {@link Action} and
 * {@link Attributes}.
 */
public class SaxEventInterpreter_callBeginAction_13_STest {

    @Test
    public void testCallBeginAction() {
        // Arrange ------------------------------------------------------------
        // a minimal Logback context
        Context context = new ContextBase();

        // the interpreter under test
        SaxEventInterpreter interpreter = new SaxEventInterpreter(context);

        // mock Action and Attributes
        Action mockAction = mock(Action.class);
        Attributes mockAttributes = mock(Attributes.class);
        String tagName = "sampleTag";

        // Act ----------------------------------------------------------------
        interpreter.callBeginAction(mockAction, tagName, mockAttributes);

        // Assert -------------------------------------------------------------
        // verify that the Action's begin method was invoked exactly once with
        // the same context, tag name and attributes we supplied.
        verify(mockAction, times(1)).begin(eq(context), eq(tagName), eq(mockAttributes));

        // No other interactions should have happened on the mock Action.
        verifyNoMoreInteractions(mockAction);
    }
}
