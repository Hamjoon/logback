package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

public class ContextPropertyAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange – create mocks for the SAX attributes and the interpretation context,
        // and use a real Context implementation to verify the property storage.
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue("name")).thenReturn("myKey");
        when(attributes.getValue("value")).thenReturn("myValue");

        ContextBase realContext = new ContextBase();
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        when(ec.getContext()).thenReturn(realContext);

        // Act – invoke the method under test
        ContextPropertyAction action = new ContextPropertyAction();
        action.begin(ec, "property", attributes);

        // Assert – the property must have been stored in the real Logback context
        assertEquals("myValue", realContext.getProperty("myKey"));
    }
}
