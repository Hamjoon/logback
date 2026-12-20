package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test class for {@link ComponentModel#makeNewInstance()}.
 */
public class ComponentModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original ComponentModel instance
        ComponentModel original = new ComponentModel();

        // Act: invoke the protected makeNewInstance() method
        ComponentModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different instance", original, newInstance);
        assertTrue("Returned object should be an instance of ComponentModel", newInstance instanceof ComponentModel);
    }
}
