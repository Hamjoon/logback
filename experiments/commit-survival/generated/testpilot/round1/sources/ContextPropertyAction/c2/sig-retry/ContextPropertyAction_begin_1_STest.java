package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContextBase;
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

        // Mock the InterpretationContextBase that will receive the property
        InterpretationContextBase ic = mock(InterpretationContextBase.class);

        // Create the action under test
        ContextPropertyAction action = new ContextPropertyAction();

        // Act: invoke the begin method
        action.begin(ic, "property", attributes);

        // Assert: verify that the property was stored in the InterpretationContextBase
        verify(ic, times(1)).putProperty("myKey", "myValue");

        // Additionally verify the order of calls (optional, but shows interaction)
        InOrder inOrder = inOrder(ic);
        // The only interaction we care about is the putProperty call; the order
        // verification simply confirms that it happened after the begin invocation.
        inOrder.verify(ic).putProperty("myKey", "myValue");
    }
}
