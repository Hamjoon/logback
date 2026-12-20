package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_setName_4_SBTest {

    @Test
    public void testSetName() {
        // Arrange: create a fresh instance of the model
        NamedComponentModel model = new NamedComponentModel();

        // Act: set a name
        String expectedName = "myComponent";
        model.setName(expectedName);

        // Assert: the name should be stored correctly
        // Prefer using the public getter if it exists; otherwise fall back to reflection.
        try {
            // Try to use a public getName() method
            String actualName = (String) model.getClass()
                    .getMethod("getName")
                    .invoke(model);
            assertEquals("The name returned by getName() should match the value set via setName()", 
                         expectedName, actualName);
        } catch (NoSuchMethodException e) {
            // No public getter – inspect the private field directly
            try {
                java.lang.reflect.Field nameField = model.getClass().getDeclaredField("name");
                nameField.setAccessible(true);
                String actualName = (String) nameField.get(model);
                assertEquals("The private field 'name' should contain the value set via setName()", 
                             expectedName, actualName);
            } catch (Exception reflectionEx) {
                fail("Unable to verify the name field: " + reflectionEx);
            }
        } catch (Exception ex) {
            fail("Unexpected exception while invoking getName(): " + ex);
        }
    }
}
