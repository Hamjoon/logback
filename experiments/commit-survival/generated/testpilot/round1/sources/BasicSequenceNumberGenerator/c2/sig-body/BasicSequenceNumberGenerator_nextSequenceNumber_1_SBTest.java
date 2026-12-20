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

        long first = generator.nextSequenceNumber();
        long second = generator.nextSequenceNumber();
        long third = generator.nextSequenceNumber();

        // Verify the sequence starts at 1 and increments by 1 each call
        assertEquals(1L, first);
        assertEquals(2L, second);
        assertEquals(3L, third);

        // Additional sanity check using Hamcrest matcher
        assertThat(second, Matchers.greaterThan(first));
        assertThat(third, Matchers.greaterThan(second));
    }
}
