package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_getScopeStr_5_SBTest {

    @Test
    public void testGetScopeStr() {
        // Arrange: create a PropertyModel and set its scope string
        PropertyModel propertyModel = new PropertyModel();
        String expectedScope = "local";
        propertyModel.setScopeStr(expectedScope);

        // Act: retrieve the scope string via the getter
        String actualScope = propertyModel.getScopeStr();

        // Assert: the getter should return the value that was set
        assertEquals("The scope string returned by getScopeStr() should match the value set via setScopeStr()", 
                     expectedScope, actualScope);
    }
}
