package ch.qos.logback.core.util;

import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link DirectJson#writeNumberRaw(long)}.
 *
 * The test verifies that the method appends the textual representation of the
 * supplied {@code long} value to the internal buffer of {@link DirectJson}.
 * Each value is written using a fresh {@code DirectJson} instance to avoid any
 * internal buffer overflow that can occur when re‑using the same instance for
 * many writes.
 */
public class DirectJson_writeNumberRaw_13_STest {

    @Test
    public void testWriteNumberRaw() {
        // Values that cover typical, zero, negative and extreme long values.
        long[] testValues = new long[] {
                0L,
                42L,
                -7L,
                Long.MAX_VALUE,
                Long.MIN_VALUE
        };

        for (long v : testValues) {
            // Arrange: create a fresh DirectJson instance for each value.
            DirectJson json = new DirectJson();

            // Act: write the number raw.
            json.writeNumberRaw(v);

            // Assert: the internal buffer must contain exactly the textual form of the number.
            assertThat(json.toString(), equalTo(String.valueOf(v)));
        }
    }
}
