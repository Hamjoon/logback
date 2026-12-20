package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteArrayUtil_writeInt_1_SBTest {

    @Test
    public void testWriteInt() {
        // Prepare a buffer larger than needed and fill it with a known pattern
        byte[] buffer = new byte[10];
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0x7F; // 0x7F = 127, an easily recognizable value
        }

        // Test a set of representative integers
        int[] testValues = {
                0,                     // zero
                1,                     // simple positive
                -1,                    // negative (all bits set)
                Integer.MAX_VALUE,    // 0x7fffffff
                Integer.MIN_VALUE,    // 0x80000000
                0x01020304,            // mixed bytes
                0xA5A5A5A5             // pattern with high bit set
        };

        int offset = 2; // non‑zero offset to ensure correct indexing

        for (int value : testValues) {
            // Reset buffer to the known pattern before each iteration
            for (int i = 0; i < buffer.length; i++) {
                buffer[i] = (byte) 0x7F;
            }

            // Invoke the method under test
            ByteArrayUtil.writeInt(buffer, offset, value);

            // Expected big‑endian representation
            byte[] expected = new byte[4];
            for (int j = 0```java
package ch.qos.logback.core.encoder;

import ch.qos.logback.core.encoder.ByteArrayUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ByteArrayUtil_writeInt_1_SBTest {

    @Test
    public void testWriteInt() {
        // Prepare a buffer larger than needed and fill it with a known pattern
        byte[] buffer = new byte[10];
        for (int i = 0; i < buffer.length; i++) {
            buffer[i] = (byte) 0x7F; // 0x7F = 127, an easily recognizable value
        }

        // Test a set of representative integers
        int[] testValues = {
                0,                     // zero
                1,                     // simple positive
                -1,                    // negative (all bits set)
                Integer.MAX_VALUE,    // 0x7fffffff
                Integer.MIN_VALUE,    // 0x80000000
                0x01020304,            // mixed bytes
                0xA5A5A5A5             // pattern with high bit set
        };

        int offset = 2; // non‑zero offset to ensure correct indexing

        for (int value : testValues) {
            // Reset buffer to the known pattern before each iteration
            for (int i = 0; i < buffer.length; i++) {
                buffer[i] = (byte) 0x7F;
            }

            // Invoke the method under test
            ByteArrayUtil.writeInt(buffer, offset, value);

            // Expected big‑endian representation
            byte[] expected = new byte[4];
            for (int j = 0; j < 4; j++) {
                int shift = 24 - j * 8;
                expected[j] = (byte) (value >>> shift);
            }

            // Verify that the four bytes at the offset match the expected bytes
            for (int j = 0; j < 4; j++) {
                assertEquals(
                        String.format("Byte at position %d differs for value %d (0x%08X)", offset + j, value, value),
                        expected[j],
                        buffer[offset + j]
                );
            }

            // Verify that bytes outside the written region remain unchanged
            for (int i = 0; i < buffer.length; i++) {
                if (i < offset || i >= offset + 4) {
                    assertEquals(
                            String.format("Byte outside written region modified at index %d for value %d", i, value),
                            (byte) 0x7F,
                            buffer[i]
                    );
                }
            }
        }
    }
}
