package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberRaw_13_STest {

    @Test
    public void testWriteNumberRaw() {
        DirectJson json = new DirectJson();

        long[] testValues = {
                0L,
                1L,
                -1L,
                123456789L,
                Long.MAX_VALUE,
                Long.MIN_VALUE
        };

        StringBuilder expected = new StringBuilder();

        for (long value : testValues) {
            // write the number raw
            json.writeNumberRaw(value);
            // build the expected string representation
            expected.append(Long.toString(value));
            // verify that the internal buffer matches the expected concatenation
            assertEquals("After writing value " + value, expected.toString(), json.toString());
        }
    }
}
