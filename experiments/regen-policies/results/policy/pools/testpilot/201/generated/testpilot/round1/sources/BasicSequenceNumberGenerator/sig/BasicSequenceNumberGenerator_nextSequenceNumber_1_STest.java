// Use this package and copy the imports your test needs.
package ch.qos.logback.core.spi;

// ch.qos.logback.core.spi.BasicSequenceNumberGenerator
// public long nextSequenceNumber()
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BasicSequenceNumberGenerator_nextSequenceNumber_1_STest {

    @Test
    public void testNextSequenceNumber() {
        // Create a fresh generator instance
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        // First call should return a non‑negative number (typically 0)
        long first = generator.nextSequenceNumber();
        assertThat(first, Matchers.greaterThanOrEqualTo(0L));

        // Subsequent calls must increase by exactly one each time
        long second = generator.nextSequenceNumber();
        assertEquals(first + 1, second);

        // Verify a few more increments to be certain the sequence is monotonic
        long previous = second;
        for (int i = 0```java
// Use this package and copy the imports your test needs.
package ch.qos.logback.core.spi;

// ch.qos.logback.core.spi.BasicSequenceNumberGenerator
// public long nextSequenceNumber()
import ch.qos.logback.core.spi.BasicSequenceNumberGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class BasicSequenceNumberGenerator_nextSequenceNumber_1_STest {

    @Test
    public void testNextSequenceNumber() {
        // Create a fresh generator instance
        BasicSequenceNumberGenerator generator = new BasicSequenceNumberGenerator();

        // First call should return a non‑negative number (typically 0)
        long first = generator.nextSequenceNumber();
        assertThat(first, Matchers.greaterThanOrEqualTo(0L));

        // Subsequent calls must increase by exactly one each time
        long second = generator.nextSequenceNumber();
        assertEquals(first + 1, second);

        // Verify a few more increments to be certain the sequence is monotonic
        long previous = second;
        for (int i = 0; i < 5; i++) {
            long current = generator.nextSequenceNumber();
            assertEquals(previous + 1, current);
            previous = current;
        }
    }
}
