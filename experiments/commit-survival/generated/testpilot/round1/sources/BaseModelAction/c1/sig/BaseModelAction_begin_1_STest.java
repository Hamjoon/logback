package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class BaseModelAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Mock the interpretation context
        SaxEventInterpretationContext context = Mockito.mock(SaxEventInterpretationContext.class);

        // Mock the SAX attributes with two entries
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getLength()).thenReturn(2);
        Mockito.when(attrs.getLocalName(0)).thenReturn("attr1");
        Mockito.when(attrs.getValue(0)).thenReturn("value1");
        Mockito.when(attrs.getLocalName(1)).thenReturn("attr2");
        Mockito.when(attrs.getValue(1)).thenReturn("value2");

        // Use a concrete instance of BaseModelAction (the class is not abstract)
        BaseModelAction action = new BaseModelAction();

        // Invoke the method under test
        action.begin(context, "testElement", attrs);

        // Capture the object that was pushed onto the context's stack
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        Mockito.verify(context).pushObject(captor.capture());

        Object pushed = captor.getValue();
        assertTrue("Pushed object should be a Model", pushed instanceof Model);
        Model model = (Model) pushed;

        // Verify that the model was populated correctly
        assertEquals("testElement", model.getName());
        assertEquals("value1", model.getAttribute("attr1"));
        assertEquals("value2", model.getAttribute("attr2"));
    }
}
