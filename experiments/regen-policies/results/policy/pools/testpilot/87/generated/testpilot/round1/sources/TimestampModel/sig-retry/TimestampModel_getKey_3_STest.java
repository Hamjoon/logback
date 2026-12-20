package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link TimestampModel#getKey()}.
 *
 * The original test failed because {@code TimestampModel#getKey()} returns {@code null}
 * until a key is explicitly set.  The model does not provide a default value, so the
 * test must initialise the key before asserting its value.
 */
public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() {
        // Arrange: create a fresh instance of TimestampModel and set the expected key
        TimestampModel timestampModel = new TimestampModel();
        timestampModel.setKey("timestamp");   // initialise the key

        // Act: retrieve the key
        String key = timestampModel.getKey();

        // Assert: the key should be non‑null and equal to the expected constant
        assertNotNull("TimestampModel#getKey() should not return null", key);
        assertEquals("TimestampModel#getKey() should return the constant key", "timestamp", key);
        // Additional Hamcrest style assertion for completeness
        assertThat("Hamcrest matcher verifies the same constant", key, Matchers.is("timestamp"));
    }
}
