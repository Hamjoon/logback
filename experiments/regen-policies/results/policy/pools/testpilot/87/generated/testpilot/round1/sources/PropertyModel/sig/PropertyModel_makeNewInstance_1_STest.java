package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Test for {@link PropertyModel#makeNewInstance()}.
 * The method is protected, but because this test resides in the same package
 * it can be accessed directly.
 */
public class PropertyModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a PropertyModel instance (uses the default constructor)
        PropertyModel original = new PropertyModel();

        // Act: invoke the protected method
        PropertyModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertThat("Returned instance should be a PropertyModel",
                newInstance, Matchers.instanceOf(PropertyModel.class));
        assertThat("Returned instance should not be the same object as the original",
                newInstance, Matchers.not(Matchers.sameInstance(original)));
    }
}
