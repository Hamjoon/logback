package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_STest {

    @Test
    public void testWriteNumberValue() {
        // Arrange: create a DirectJson instance
        DirectJson json = new DirectJson();

        // Act: write several numeric fields directly (the object delimiters are handled internally)
        json.writeNumberValue("positive", 123L);
        json.writeNumberValue("negative", -456L);
        json.writeNumberValue("zero", 0L);

        // Assert: the generated JSON string must contain the numeric values exactly as written
        String expected = "{\"positive\":123,\"negative\":-456,\"zero\":0}";
        assertEquals("DirectJson should correctly serialize long values", expected, json.toString());
    }
}
