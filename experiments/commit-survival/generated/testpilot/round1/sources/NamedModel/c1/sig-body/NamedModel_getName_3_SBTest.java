// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class NamedModel_getName_3_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create a concrete instance of NamedModel
        NamedModel model = new NamedModel();

        // Use reflection to set the private 'name' field (in case there is no public setter)
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedName = "myTestName";
        nameField.set(model, expectedName);

        // Act: retrieve the name via the getter
        String actualName = model.getName();

        // Assert: the getter should return the value we set
        assertEquals("The getName() method should return the name that was set", expectedName, actualName);
    }
}
