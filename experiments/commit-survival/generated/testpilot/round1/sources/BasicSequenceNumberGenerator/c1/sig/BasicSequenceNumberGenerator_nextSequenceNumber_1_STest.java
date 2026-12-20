package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BasicSequenceNumberGenerator_nextSequenceNumber_1_STest {

    @Test
    public void testNextSequenceNumber() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        // first call should return 1
        long first = generator.nextSequenceNumber();
        assertEquals(1L, first);

        // second call should return 2 and be greater than the first
        long second = generator.nextSequenceNumber();
        assertEquals(2L, second);
        assertThat(second, Matchers.greaterThan(first));

        // subsequent calls should continue incrementing by 1
        for (int i = 3; i <= 10; i++) {
            long value = generator.nextSequenceNumber();
            assertEquals((long) i, value);
        }
    }
}
