package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TimestampModel#getKey()}.
 */
public class TimestampModel_getKey_3_SBTest {

    @Test
    public void testGetKey() {
        // Arrange: create a TimestampModel and give it a name
        TimestampModel model = new TimestampModel();
        String expectedName = "myTimestamp";
        model.setName(expectedName); // TimestampModel inherits setName from its superclass

        // Act: retrieve the key
        String actualKey = model.getKey();

        // Assert: the key should be identical to the name that was set
        assertEquals("The key should be equal to the name set on the model", expectedName, actualKey);

        // Additional sanity check: when name is null, getKey should also return null
        model.setName(null);
        assertNull("When name is null, getKey should return null", model.getKey());
    }
}
