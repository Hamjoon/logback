package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 */
public class TimestampModel_setTimeReference_8_SBTest {

    @Test
    public void testSetTimeReference() throws Exception {
        // Arrange
        TimestampModel model = new TimestampModel();
        String expected = "epoch";

        // Act
        model.setTimeReference(expected);

        // Assert – use reflection to read the private field 'timeReference'
        Field field = TimestampModel.class.getDeclaredField("timeReference");
        field.setAccessible(true);
        Object actual = field.get(model);

        assertEquals("The timeReference field should be set to the supplied value",
                     expected, actual);
    }
}
