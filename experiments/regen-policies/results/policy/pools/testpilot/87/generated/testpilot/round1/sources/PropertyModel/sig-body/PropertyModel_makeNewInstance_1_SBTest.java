package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link PropertyModel#makeNewInstance()}.
 * The method is protected, but because this test resides in the same package
 * it can be accessed directly.
 */
public class PropertyModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original PropertyModel instance
        PropertyModel original = new PropertyModel();

        // Act: invoke the protected method (accessible because of package‑level access)
        PropertyModel newInstance = original.makeNewInstance();

        // Assert: the returned object is not null
        assertNotNull("makeNewInstance() should not return null", newInstance);

        // Assert: the returned object is a PropertyModel
        assertTrue("Returned object should be an instance of PropertyModel",
                newInstance instanceof PropertyModel);

        // Assert: the returned object is a different instance from the original
        assertNotSame("makeNewInstance() should return a new instance, not the original",
                original, newInstance);
    }
}
