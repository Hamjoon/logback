package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_getScopeStr_9_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Arrange: create a TimestampModel instance and inject a known value into the private field
        TimestampModel model = new TimestampModel();

        Field scopeStrField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        String expected = "myTestScope";
        scopeStrField.set(model, expected);

        // Act: retrieve the value via the public getter
        String actual = model.getScopeStr();

        // Assert: the getter should return the value we injected
        assertEquals("The getScopeStr() method should return the value stored in scopeStr",
                     expected, actual);
    }
}
