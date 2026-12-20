package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Model_makeNewInstance_2_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a Model instance (same package, so protected is accessible)
        Model original = new Model();

        // Act: invoke the protected makeNewInstance() method
        Model newInstance = original.makeNewInstance();

        // Assert: a new, non‑null Model instance is returned and it is not the same object
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a different instance", original, newInstance);
        assertThat("Returned object should be of type Model", newInstance, Matchers.instanceOf(Model.class));
    }
}
