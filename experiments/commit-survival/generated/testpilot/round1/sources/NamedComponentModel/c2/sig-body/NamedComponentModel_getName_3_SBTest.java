package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Method;

/**
 * Test class for {@link NamedComponentModel#getName()}.
 */
public class NamedComponentModel_getName_3_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create an instance of NamedComponentModel and set its name.
        NamedComponentModel model = new NamedComponentModel();

        // The model may expose a public setter; if not, use reflection to set the private field.
        try {
            // Try the conventional setter first.
            Method setNameMethod = NamedComponentModel.class.getMethod("setName", String.class);
            setNameMethod.invoke(model, "myComponent");
        } catch (NoSuchMethodException e) {
            // Fallback: directly set the private 'name' field via reflection.
            java.lang.reflect.Field nameField = NamedComponentModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, "myComponent");
        }

        // Act: retrieve the name via the getter.
        String retrievedName = model.getName();

        // Assert: the retrieved name matches the one we set.
        assertEquals("myComponent", retrievedName);
        // Additionally, demonstrate Hamcrest usage as an alternative assertion style.
        assertThat(retrievedName, Matchers.is("myComponent"));
    }
}
