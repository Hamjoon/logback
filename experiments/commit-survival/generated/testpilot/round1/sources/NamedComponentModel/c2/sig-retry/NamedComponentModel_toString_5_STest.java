package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Test for {@link NamedComponentModel#toString()}.
 */
public class NamedComponentModel_toString_5_STest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create a model and inject test values via reflection
        NamedComponentModel model = new NamedComponentModel();

        // set the 'name' field
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(model, "testName");

        // set the 'className' field (the correct field name in NamedComponentModel)
        Field classNameField = NamedComponentModel.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(model, "testComponent");

        // Act: obtain the string representation
        String result = model.toString();

        // Assert: the result should contain both injected values
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the name and component values",
                result,
                Matchers.allOf(
                        Matchers.containsString("testName"),
                        Matchers.containsString("testComponent")
                ));
    }
}
