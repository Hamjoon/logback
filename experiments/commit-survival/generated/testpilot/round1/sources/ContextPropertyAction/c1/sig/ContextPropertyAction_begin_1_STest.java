package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.fail;
import static org.mockito.Mockito.*;

public class ContextPropertyAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange – create mocks for the SAX attributes, the interpretation context and the Logback context
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("name")).thenReturn("myKey");
        when(attributes.getValue("value")).thenReturn("myValue");

        Context logbackContext = mock(Context.class);
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getContext()).thenReturn(logbackContext);

        // Act – invoke the method under test
        ContextPropertyAction action = new ContextPropertyAction();
        action.begin(ec, "property", attributes);

        // Assert – the property must have been stored in the Logback context
        verify(logbackContext, times(1)).putProperty("myKey", "myValue");

        // No exception should have been thrown; if we reach here the test passes
    }
}
