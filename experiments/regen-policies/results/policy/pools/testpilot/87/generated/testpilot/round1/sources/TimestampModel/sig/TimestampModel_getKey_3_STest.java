package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() {
        // Arrange: create a fresh instance of TimestampModel
        TimestampModel timestampModel = new TimestampModel();

        // Act: retrieve the key
        String key = timestampModel.getKey();

        // Assert: the key should be non‑null and equal to the expected constant
        assertNotNull("TimestampModel#getKey() should not return null", key);
        assertEquals("TimestampModel#getKey() should return the constant key", "timestamp", key);
        // Additional Hamcrest style assertion for completeness
        assertThat("Hamcrest matcher verifies the same constant", key, Matchers.is("timestamp"));
    }
}
