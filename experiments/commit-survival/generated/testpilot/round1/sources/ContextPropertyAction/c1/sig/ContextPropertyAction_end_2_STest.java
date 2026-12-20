package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.mockito.Mockito.*;

/**
 * Tests {@link ContextPropertyAction#end(SaxEventInterpretationContext, String)}.
 */
public class ContextPropertyAction_end_2_STest {

    @Test
    public void testEnd() throws Exception {
        // Arrange ------------------------------------------------------------
        // Mock the interpretation context and the underlying Logback Context.
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        Context logbackContext = mock(Context.class);
        when(ec.getContext()).thenReturn(logbackContext);

        // Create the action instance.
        ContextPropertyAction action = new ContextPropertyAction();

        // Use reflection to inject the private fields that would normally be set
        // by the begin() method (name and value attributes of the <property> element).
        Field nameField = ContextPropertyAction.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(action, "testKey");

        Field valueField = ContextPropertyAction.class.getDeclaredField("value");
        valueField.setAccessible(true);
        valueField.set(action, "testValue");

        // Act ----------------------------------------------------------------
        // Call the method under test. The second argument (the element name) is
        // irrelevant for the logic of end().
        action.end(ec, "property");

        // Assert -------------------------------------------------------------
        // Verify that the property was stored in the Logback context with the
        // exact name/value pair we supplied.
        verify(logbackContext, times(1)).putProperty("testKey", "testValue");
        // No other interactions should have happened.
        verifyNoMoreInteractions(logbackContext);
    }
}
