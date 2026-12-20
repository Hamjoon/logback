package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Stack;

import static org.mockito.Mockito.*;

public class ContextPropertyAction_end_2_STest {

    @Test
    public void testEnd() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // mock the SAX attributes to supply a property name
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue("name")).thenReturn("myProp");

        // mock the Logback context that will receive the property
        Context mockContext = mock(Context.class);

        // create a real stack that the interpretation context will expose
        Stack<Object> stack = new Stack<>();
        stack.push("myValue");

        // mock the interpretation context to return the stack and the context
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        // the correct method name in SaxEventInterpretationContext / InterpretationContext is getObjectStack()
        when(ec.getObjectStack()).thenReturn(stack);
        when(ec.getContext()).thenReturn(mockContext);

        // instantiate the action under test
        ContextPropertyAction action = new ContextPropertyAction();

        // ----- act -----------------------------------------------------------
        // simulate the <property> start tag (sets the internal name field)
        action.begin(ec, "property", attrs);
        // simulate the </property> end tag (should store the property)
        action.end(ec, "property");

        // ----- assert --------------------------------------------------------
        // verify that the context received the expected property
        verify(mockContext, times(1)).putProperty("myProp", "myValue");
    }
}
