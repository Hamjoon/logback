package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ContextPropertyAction_end_2_STest {

    @Test
    public void testEnd() throws ActionException {
        // Mock the interpretation context and the underlying Logback context
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        Context logbackContext = Mockito.mock(Context.class);
        Mockito.when(ec.getContext()).thenReturn(logbackContext);

        // The value that the action should read from the object stack (or peek)
        Mockito.when(ec.peekObject()).thenReturn("myValue");
        // end() may call popObject(); make it a no‑op
        Mockito.when(ec.popObject()).thenReturn(null);

        // Mock the SAX attributes used in begin() to supply the property name
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myKey");

        // Create the action and invoke begin() to initialise the internal state
        ContextPropertyAction action = new ContextPropertyAction();
        action.begin(ec, "property", attrs);

        // Now invoke end() – this is the method under test
        action.end(ec, "property");

        // Verify that the property was stored in the Logback context with the correct key/value
        Mockito.verify(logbackContext).putProperty("myKey", "myValue");
    }
}
