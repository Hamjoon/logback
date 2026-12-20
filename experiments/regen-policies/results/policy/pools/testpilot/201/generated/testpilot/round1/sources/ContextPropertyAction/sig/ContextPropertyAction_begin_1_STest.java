package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;

public class ContextPropertyAction_begin_1_STest {

    @Test
    public void testBegin() throws ActionException {
        // Arrange: mock the XML attributes
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue("name")).thenReturn("testKey");
        Mockito.when(attrs.getValue("value")).thenReturn("testValue");
        // No scope attribute is provided (default behaviour)

        // Arrange: mock the SaxEventInterpretationContext hierarchy
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = Mockito.mock(InterpretationContext.class);
        Context ctx = Mockito.mock(Context.class);

        Mockito.when(saxEc.getInterpretationContext()).thenReturn(ic);
        Mockito.when(ic.getContext()).thenReturn(ctx);

        // Act: invoke the action
        ContextPropertyAction action = new ContextPropertyAction();
        action.begin(saxEc, "property", attrs);

        // Assert: the property should be stored in the context
        Mockito.verify(ctx).putProperty("testKey", "testValue");
    }
}
