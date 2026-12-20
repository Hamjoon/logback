package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class BasicSequenceNumberGenerator_nextSequenceNumber_1_SBTest {

    @Test
    public void testNextSequenceNumber() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        long first = generator.nextSequenceNumber();
        long second = generator.nextSequenceNumber();
        long third = generator.nextSequenceNumber();
        long fourth = generator.nextSequenceNumber();

        // Verify the sequence starts at 1 and increments by 1 each call
        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals(3L, third);
        assertEquals(4L, fourth);

        // Additional sanity check: each subsequent value must be greater than the previous one
        assertTrue(second > first);
        assertTrue(third > second);
        assertTrue(fourth > third);
    }
}
