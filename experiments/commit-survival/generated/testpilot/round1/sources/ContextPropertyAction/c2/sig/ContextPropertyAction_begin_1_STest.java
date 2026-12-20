package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.InOrder;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ContextPropertyAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the Attributes to return a name and a value
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("name")).thenReturn("myKey");
        when(attributes.getValue("value")).thenReturn("myValue");

        // Mock the InterpretationContext that will receive the property
        InterpretationContext ic = mock(InterpretationContext.class);

        // Mock the SaxEventInterpretationContext to return the mocked InterpretationContext
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        when(saxEc.getInterpretationContext()).thenReturn(ic);

        // Create the action under test
        ContextPropertyAction action = new ContextPropertyAction();

        // Act: invoke the begin method
        action.begin(saxEc, "property", attributes);

        // Assert: verify that the property was stored in the InterpretationContext
        verify(ic, times(1)).putProperty("myKey", "myValue");

        // Additionally verify the order of calls (optional, but shows interaction)
        InOrder inOrder = inOrder(saxEc, ic);
        inOrder.verify(saxEc).getInterpretationContext();
        inOrder.verify(ic).putProperty("myKey", "myValue");
    }
}
