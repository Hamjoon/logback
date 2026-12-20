package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_19_SBTest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a fresh DirectJson instance
        DirectJson json = new DirectJson();

        // Act: write a numeric entry
        json.writeNumberValue("age", 42.5);

        // The DirectJson class does not override Object#toString().
        // It provides an explicit accessor for the generated JSON fragment.
        // Use that accessor instead of relying on toString().
        String jsonFragment = json.getJsonString();   // <-- correct way to obtain the JSON

        // Assert: the internal JSON representation matches the expected fragment
        assertEquals("\"age\":42.5", jsonFragment);
    }
}
