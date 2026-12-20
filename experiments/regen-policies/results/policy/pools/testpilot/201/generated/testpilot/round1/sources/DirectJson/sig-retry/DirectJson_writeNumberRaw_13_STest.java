package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberRaw_13_STest {

    @Test
    public void testWriteNumberRaw() {
        long[] testValues = {
                0L,
                1L,
                -1L,
                123456789L,
                Long.MAX_VALUE,
                Long.MIN_VALUE
        };

        for (long value : testValues) {
            // Create a fresh DirectJson instance for each value to avoid buffer overflow issues
            DirectJson json = new DirectJson();

            // Write the number raw
            json.writeNumberRaw(value);

            // Verify that the internal buffer contains exactly the string representation of the value
            assertEquals("Incorrect output for value " + value,
                    Long.toString(value),
                    json.toString());
        }
    }
}
