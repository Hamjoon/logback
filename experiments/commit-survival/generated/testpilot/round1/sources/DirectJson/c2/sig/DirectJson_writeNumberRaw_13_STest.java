package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link DirectJson#writeNumberRaw(long)}.
 *
 * The test verifies that the method appends the textual representation of the
 * supplied {@code long} value to the internal buffer of {@link DirectJson}.
 * Several edge‑case values are exercised in a single test method as required.
 */
public class DirectJson_writeNumberRaw_13_STest {

    @Test
    public void testWriteNumberRaw() {
        // Arrange: create a DirectJson instance.
        DirectJson json = new DirectJson();

        // Values that cover typical, zero, negative and extreme long values.
        long[] testValues = new long[] {
                0L,
                42L,
                -7L,
                Long.MAX_VALUE,
                Long.MIN_VALUE
        };

        // Build the expected JSON representation manually.
        StringBuilder expectedBuilder = new StringBuilder();
        for (long v : testValues) {
            // Act: write each number raw.
            json.writeNumberRaw(v);
            // Accumulate the expected textual form.
            expectedBuilder.append(v);
        }

        // Assert: the internal buffer of DirectJson must match the expected string.
        assertThat(json.toString(), equalTo(expectedBuilder.toString()));
    }
}
