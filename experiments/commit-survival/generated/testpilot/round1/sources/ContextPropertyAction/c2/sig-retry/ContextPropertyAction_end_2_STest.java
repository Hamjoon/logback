package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ContextPropertyAction_end_2_STest {

    @Test
    public void testEnd() throws ActionException {
        // Use a real ContextBase so we can inspect the stored property later
        ContextBase logbackContext = new ContextBase();

        // Create a real SaxEventInterpretationContext backed by the ContextBase
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(logbackContext);

        // Simulate the value that would have been pushed onto the object stack by the parser
        ec.pushObject("myValue");

        // Mock the SAX attributes used in begin() to supply the property name
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("myKey");

        // Initialise the action (stores the property name internally)
        ContextPropertyAction action = new ContextPropertyAction();
        action.begin(ec, "property", attrs);

        // Execute the method under test
        action.end(ec, "property");

        // Verify that the property was stored in the Logback context with the correct key/value
        assertEquals("myValue", logbackContext.getProperty("myKey"));
    }
}
