package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TimestampModel_makeNewInstance_1_SBTest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create an original TimestampModel instance
        TimestampModel original = new TimestampModel();

        // Act: invoke the protected makeNewInstance() method
        TimestampModel newInstance = original.makeNewInstance();

        // Assert: the new instance should be non‑null, of the correct type,
        // and a distinct object from the original.
        assertNotNull("makeNewInstance() returned null", newInstance);
        assertThat("Returned object is not a TimestampModel", newInstance, Matchers.instanceOf(TimestampModel.class));
        assertNotSame("makeNewInstance() should return a new instance, not the original", original, newInstance);
    }
}
