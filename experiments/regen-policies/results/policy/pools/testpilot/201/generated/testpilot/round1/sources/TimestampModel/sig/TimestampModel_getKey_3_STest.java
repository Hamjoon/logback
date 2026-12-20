package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.model.TimestampModel
// public String getKey()
public class TimestampModel_getKey_3_STest {

    @Test
    public void testGetKey() {
        // Arrange: create a new instance of TimestampModel
        TimestampModel timestampModel = new TimestampModel();

        // Act: retrieve the key
        String key = timestampModel.getKey();

        // Assert: the key should be the literal string "timestamp"
        // Using both JUnit assertEquals and Hamcrest for demonstration
        assertEquals("timestamp", key);
        assertThat(key, Matchers.is("timestamp"));
    }
}
