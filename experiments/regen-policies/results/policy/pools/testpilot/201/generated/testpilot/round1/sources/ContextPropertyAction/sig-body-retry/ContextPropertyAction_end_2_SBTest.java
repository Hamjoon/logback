package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.ActionException;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.Stack;

import static org.mockito.Mockito.*;

public class ContextPropertyAction_end_2_SBTest {

    @Test
    public void testEnd() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // Mock the Joran interpretation context (SAX based)
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);

        // Use a real Context implementation – easier than mocking the interface
        Context ctx = new ContextBase();

        // The object stack that will contain the property value (the body text)
        Stack<Object> objectStack = new Stack<>();
        objectStack.push("myValue");               // the value that should be stored

        // Stub the calls used by ContextPropertyAction
        when(ec.getContext()).thenReturn(ctx);
        when(ec.getObjectStack()).thenReturn(objectStack);

        // Attributes for the <property> element – we set the name attribute
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "name", "name", "CDATA", "myKey");

        // The action under test
        ContextPropertyAction action = new ContextPropertyAction();

        // Simulate the begin phase so that the action records the property name
        action.begin(ec, "property", attrs);

        // ----- act -----------------------------------------------------------
        action.end(ec, "property");

        // ----- assert --------------------------------------------------------
        // Verify that the context received the expected property
        // (ContextBase stores properties in a map; we can query it directly)
        assert "myValue".equals(ctx.getProperty("myKey"));

        // The value should have been removed from the stack
        assert objectStack.isEmpty();
    }
}
