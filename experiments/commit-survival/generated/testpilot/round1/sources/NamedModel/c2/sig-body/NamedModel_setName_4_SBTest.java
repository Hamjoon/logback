package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class NamedModel_setName_4_SBTest {

    @Test
    public void testSetName() {
        // Arrange
        NamedModel model = new NamedModel();
        String expectedName = "testName";

        // Act
        model.setName(expectedName);

        // Assert – use reflection to read the private 'name' field
        try {
            java.lang.reflect.Field nameField = NamedModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            Object actualName = nameField.get(model);
            assertThat(actualName, Matchers.equalTo(expectedName));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'name' field via reflection: " + e.getMessage());
        }
    }
}
