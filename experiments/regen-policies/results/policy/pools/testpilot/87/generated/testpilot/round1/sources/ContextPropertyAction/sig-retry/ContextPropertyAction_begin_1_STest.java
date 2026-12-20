package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ContextPropertyAction_begin_1_STest {

    @Test
    public void testBegin() throws Exception {
        // Arrange: create a real Context and the interpretation context
        ContextBase context = new ContextBase();
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(context, interpreter);

        // Mock the SAX Attributes to supply name and value
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myKey");
        Mockito.when(attrs.getValue("value")).thenReturn("myValue");

        // The action under test
        ContextPropertyAction action = new ContextPropertyAction();

        // Act: invoke begin()
        action.begin(ec, "property", attrs);

        // Assert: the property should be stored in the context
        assertEquals("myValue", context.getProperty("myKey"));
    }
}
