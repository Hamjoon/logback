package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * Tests {@link ContextPropertyAction#end(SaxEventInterpretationContext, String)}.
 */
public class ContextPropertyAction_end_2_STest {

    @Test
    public void testEnd() throws Exception {
        // ------------------------------------------------------------
        // Arrange – mock the interpretation context and the underlying
        // Logback Context.
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        Context logbackContext = mock(Context.class);
        when(ec.getContext()).thenReturn(logbackContext);

        // Create the action instance.
        ContextPropertyAction action = new ContextPropertyAction();

        // ------------------------------------------------------------
        // The fields that end() uses (name and value) are declared in the
        // superclass ActionBase, not directly in ContextPropertyAction.
        // Use reflection to set them.
        Class<?> superClass = ContextPropertyAction.class.getSuperclass();

        Field nameField = superClass.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(action, "testKey");

        Field valueField = superClass.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(action, "testValue");

        // ------------------------------------------------------------
        // Act – invoke the method under test.
        action.end(ec, "property");

        // ------------------------------------------------------------
        // Assert – verify that the property was stored in the Logback context.
        verify(logbackContext, times(1)).putProperty("testKey", "testValue");
        verifyNoMoreInteractions(logbackContext);
    }
}
