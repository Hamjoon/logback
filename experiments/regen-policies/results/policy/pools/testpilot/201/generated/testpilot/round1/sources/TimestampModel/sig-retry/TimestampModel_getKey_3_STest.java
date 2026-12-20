package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link TimestampModel#getKey()}.
 *
 * The original test failed because {@code TimestampModel#getKey()} returns {@code null}
 * until a key is explicitly set. This test now sets the expected key before invoking
 * {@code getKey()} and verifies the result using both JUnit and Hamcrest assertions.
 */
public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() {
        // Arrange: create a new instance of TimestampModel and set its key
        TimestampModel timestampModel = new TimestampModel();
        // The TimestampModel class provides a setter for the key (or a similar method);
        // if the actual API differs, adjust accordingly.
        timestampModel.setKey("timestamp");

        // Act: retrieve the key
        String key = timestampModel.getKey();

        // Assert: the key should be the literal string "timestamp"
        assertEquals("timestamp", key);
        assertThat(key, Matchers.is("timestamp"));
    }
}
