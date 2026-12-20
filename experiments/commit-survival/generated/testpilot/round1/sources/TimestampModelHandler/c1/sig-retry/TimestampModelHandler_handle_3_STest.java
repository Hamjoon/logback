package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TimestampModelHandler_handle_3_STest {

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a TimestampModel with known values
        // ------------------------------------------------------------
        TimestampModel timestampModel = new TimestampModel();

        // The TimestampModel in the version used by the tests does not expose
        // public setters for pattern and timeZone, so we set the private fields
        // via reflection.
        Field nameField = TimestampModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(timestampModel, "myTimestamp");

        Field patternField = TimestampModel.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(timestampModel, "yyyy-MM-dd HH:mm:ss");

        Field tzField = TimestampModel.class.getDeclaredField("timeZone");
        tzField.setAccessible(true);
        tzField.set(timestampModel, "UTC");

        // ------------------------------------------------------------
        // Mock the ModelInterpretationContext and its Context
        // ------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mockInterpretationContext.getContext()).thenReturn(mockContext);

        // Capture the object that the handler pushes onto the stack
        ArgumentCaptor<Object> pushCaptor = ArgumentCaptor.forClass(Object.class);
        Mockito.doNothing().when(mockInterpretationContext).pushObject(pushCaptor.capture());

        // ------------------------------------------------------------
        // Act – invoke the handler
        // ------------------------------------------------------------
        TimestampModelHandler handler = new TimestampModelHandler(mockContext);
        handler.handle(mockInterpretationContext, timestampModel);

        // ------------------------------------------------------------
        // Assert – verify a TimestampAction was pushed with correct state
        // ------------------------------------------------------------
        Object pushed = pushCaptor.getValue();
        assertNotNull("Handler should push an object onto the stack", pushed);
        assertTrue("Pushed object should be a TimestampAction", pushed instanceof TimestampAction);

        TimestampAction action = (TimestampAction) pushed;

        // Verify the action received the same Context instance
        assertSame("Action should receive the same Context as the interpretation context",
                mockContext, action.getContext());

        // Use reflection to read the private fields (name, pattern, timeZone)
        Field actionNameField = TimestampAction.class.getDeclaredField("name");
        actionNameField.setAccessible(true);
        String actualName = (String) actionNameField.get(action);
        assertThat(actualName, is("myTimestamp"));

        Field actionPatternField = TimestampAction.class.getDeclaredField("pattern");
        actionPatternField.setAccessible(true);
        String actualPattern = (String) actionPatternField.get(action);
        assertThat(actualPattern, is("yyyy-MM-dd HH:mm:ss"));

        Field actionTzField = TimestampAction.class.getDeclaredField("timeZone");
        actionTzField.setAccessible(true);
        String actualTimeZone = (String) actionTzField.get(action);
        assertThat(actualTimeZone, is("UTC"));
    }
}
