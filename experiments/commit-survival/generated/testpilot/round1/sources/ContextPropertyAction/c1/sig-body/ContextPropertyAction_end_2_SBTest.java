package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ContextPropertyAction_end_2_SBTest {

    @Test
    public void testEnd() throws Exception {
        // Arrange ------------------------------------------------------------
        // Create the action instance
        ContextPropertyAction action = new ContextPropertyAction();

        // Use reflection to set the private field that holds the property name.
        // In Logback's source this field is called "name".
        Field nameField = ContextPropertyAction.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(action, "myProp");

        // Mock the Logback context hierarchy
        Context mockContext = Mockito.mock(Context.class);
        InterpretationContext mockInterpContext = Mockito.mock(InterpretationContext.class);
        SaxEventInterpretationContext mockEc = Mockito.mock(SaxEventInterpretationContext.class);

        // Configure the mocks
        Mockito.when(mockInterpContext.getContext()).thenReturn(mockContext);
        Mockito.when(mockEc.getInterpretationContext()).thenReturn(mockInterpContext);
        // The value that would have been collected from the XML element body
        Mockito.when(mockEc.peekObject()).thenReturn("myValue");

        // Act ----------------------------------------------------------------
        action.end(mockEc, "property");

        // Assert -------------------------------------------------------------
        // Verify that the property was stored in the context with the correct name/value
        Mockito.verify(mockContext).putProperty("myProp", "myValue");
    }
}
