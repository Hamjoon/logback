// Use this package and copy the imports your test needs.
package ch.qos.logback.core.spi;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.spi.BasicSequenceNumberGenerator
// public long nextSequenceNumber()
public class BasicSequenceNumberGenerator_nextSequenceNumber_1_STest {

    @Test
    public void testNextSequenceNumber() {
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        // First call should return 1 (the generator starts from 0 and increments before returning)
        long first = generator.nextSequenceNumber();
        assertEquals(1L, first);

        // Second call should be exactly one greater than the first
        long second = generator.nextSequenceNumber();
        assertEquals(first + 1, second);

        // Verify a sequence of further calls are strictly increasing by 1 each time
        long previous = second;
        for (int i = 0; i < 1000; i++) {
            long current = generator.nextSequenceNumber();
            // Using Hamcrest matcher for readability
            assertThat(current, Matchers.greaterThan(previous));
            assertEquals(previous + 1, current);
            previous = current;
        }
    }
}
