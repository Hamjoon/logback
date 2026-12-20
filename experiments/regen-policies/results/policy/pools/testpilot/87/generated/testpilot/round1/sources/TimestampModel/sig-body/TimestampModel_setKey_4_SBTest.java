package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class TimestampModel_setKey_4_SBTest {

    @Test
    public void testSetKey() {
        // Arrange: create a fresh TimestampModel instance
        TimestampModel model = new TimestampModel();

        // Act: set a key value
        String expectedKey = "myTimestampKey";
        model.setKey(expectedKey);

        // Assert: the internal name should now be equal to the key we set
        // TimestampModel inherits setName/getName from its superclass.
        // Verify using both JUnit assertEquals and Hamcrest for demonstration.
        assertEquals("The name should match the key set via setKey()", expectedKey, model.getName());
        assertThat("Hamcrest matcher should also confirm the name", model.getName(),
                Matchers.is(expectedKey));

        // Additional sanity check: setting a null key should result in a null name
        model.setKey(null);
        assertNull("Setting a null key should result in a null name", model.getName());
    }
}
