package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.Context;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.Stack;

import static org.mockito.Mockito.*;

public class ContextPropertyAction_end_2_SBTest {

    @Test
    public void testEnd() throws ActionException {
        // ----- arrange -------------------------------------------------------
        // Mocks for the Joran infrastructure
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        Context ctx = mock(Context.class);

        // The object stack that will contain the property value (the body text)
        Stack<Object> objectStack = new Stack<>();
        objectStack.push("myValue");               // the value that should be stored

        // Stubbing the chain of calls used by ContextPropertyAction
        when(ec.getInterpretationContext()).thenReturn(ic);
        when(ic.getContext()).thenReturn(ctx);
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
        verify(ctx).putProperty("myKey", "myValue");

        // The value should have been removed from the stack
        assert objectStack.isEmpty();
    }
}
