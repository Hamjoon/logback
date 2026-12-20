package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BasicSequenceNumberGenerator_nextSequenceNumber_1_SBTest {

    @Test
    public void testNextSequenceNumber() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        // First call should return a positive number (the atomic counter starts at 0)
        long first = generator.nextSequenceNumber();
        assertThat(first, Matchers.greaterThanOrEqualTo(1L));

        // Subsequent calls must increase by exactly one each time
        long second = generator.nextSequenceNumber();
        long third = generator.nextSequenceNumber();

        assertEquals(first + 1, second);
        assertEquals(second + 1, third);
    }
}
