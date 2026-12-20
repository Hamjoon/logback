package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Unit test for {@link NamedComponentModel#getName()}.
 * <p>
 * The test verifies that the {@code getName()} method returns the value stored in the
 * private {@code name} field. Because {@code NamedComponentModel} does not expose a
 * public mutator for the field, the test uses reflection to set the field directly.
 * </p>
 */
public class NamedComponentModel_getName_3_SBTest {

    @Test
    public void testGetName() throws Exception {
        // Arrange: create a fresh instance and inject a name via reflection.
        NamedComponentModel model = new NamedComponentModel();

        // The field name in the source code is assumed to be "name".
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        String expectedName = "myComponent";
        nameField.set(model, expectedName);

        // Act: retrieve the name using the public getter.
        String actualName = model.getName();

        // Assert: the getter should return the value we injected.
        assertThat("The name returned by getName() should match the injected value",
                actualName, Matchers.equalTo(expectedName));

        // Additional sanity check: a newly created instance without setting the field should return null.
        NamedComponentModel freshModel = new NamedComponentModel();
        assertNull("A fresh instance should have a null name by default", freshModel.getName());
    }
}
