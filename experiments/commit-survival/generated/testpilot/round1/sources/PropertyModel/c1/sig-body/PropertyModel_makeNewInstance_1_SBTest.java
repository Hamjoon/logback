package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class PropertyModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original PropertyModel instance
        PropertyModel original = new PropertyModel();

        // Act: invoke the protected makeNewInstance() method (accessible because the test
        // class is in the same package)
        PropertyModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of PropertyModel is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertTrue("Returned object should be a PropertyModel", newInstance instanceof PropertyModel);
        assertNotSame("Returned instance should be a different object", original, newInstance);
    }
}
