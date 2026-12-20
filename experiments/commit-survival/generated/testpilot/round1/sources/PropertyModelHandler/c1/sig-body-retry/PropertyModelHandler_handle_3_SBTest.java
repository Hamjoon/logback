package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import ch.qos.logback.core.model.processor.PropertyModelHandler;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class PropertyModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // Prepare a real Context that will receive the property
        ContextBase context = new ContextBase();

        // Mock the ModelInterpretationContext used by the handler
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        // subst should return the input unchanged
        Mockito.when(mic.subst(Mockito.anyString()))
               .thenAnswer(invocation -> invocation.getArgument(0));
        // getContext should return our real context
        Mockito.when(mic.getContext()).thenReturn(context);
        // addError should do nothing (default behaviour of a mock)
        Mockito.doNothing().when(mic).addError(Mockito.anyString());
        Mockito.doNothing().when(mic).addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // Build a PropertyModel that represents a simple <property name="myKey" value="  myValue  " scope="context"/>
        PropertyModel propertyModel = new PropertyModel();
        propertyModel.setName("myKey");
        propertyModel.setValue("  myValue  "); // leading/trailing spaces must be trimmed
        propertyModel.setScopeStr("context");   // use the "context" scope

        // Execute the handler – the constructor now receives the required Context
        PropertyModelHandler handler = new PropertyModelHandler(context);
        handler.handle(mic, propertyModel);

        // Verify that the property was set (value trimmed and no substitution)
        assertEquals("myValue", context.getProperty("myKey"));

        // Verify that no error was reported
        Mockito.verify(mic, Mockito.never()).addError(Mockito.anyString());
        Mockito.verify(mic, Mockito.never()).addError(Mockito.anyString(), Mockito.any(Throwable.class));
    }
}
