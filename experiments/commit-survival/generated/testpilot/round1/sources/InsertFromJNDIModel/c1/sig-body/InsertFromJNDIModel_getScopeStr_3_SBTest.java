package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_getScopeStr_3_SBTest {

    @Test
    public void testGetScopeStr() throws Exception {
        // Arrange: create model and inject a known value into the private field 'scopeStr'
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        Field scopeStrField = InsertFromJNDIModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        String expected = "myTestScope";
        scopeStrField.set(model, expected);

        // Act: retrieve the value via the public getter
        String actual = model.getScopeStr();

        // Assert: the getter should return the exact value that was set
        assertEquals("The getter should return the value stored in scopeStr", expected, actual);
    }
}
