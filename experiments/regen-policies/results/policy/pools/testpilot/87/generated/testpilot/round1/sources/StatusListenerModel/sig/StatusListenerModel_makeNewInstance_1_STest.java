package ch.qos.logback.core.model;

import ch.qos.logback.core.model.StatusListenerModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Test for {@link StatusListenerModel#makeNewInstance()}.
 */
public class StatusListenerModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a model instance
        StatusListenerModel original = new StatusListenerModel();

        // Act: invoke the protected method (accessible because the test is in the same package)
        StatusListenerModel newInstance = original.makeNewInstance();

        // Assert: a non‑null, distinct instance of the same concrete class is returned
        assertNotNull("makeNewInstance() should not return null", newInstance);
        assertNotSame("makeNewInstance() should return a new object, not the original", original, newInstance);
        assertEquals("Returned instance should be of the same class as the original",
                StatusListenerModel.class, newInstance.getClass());

        // Additional Hamcrest style assertion (optional but demonstrates usage)
        assertThat(newInstance, Matchers.instanceOf(StatusListenerModel.class));
    }
}
