// Use this package and copy the imports your test needs.
package ch.qos.logback.core.rolling;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SizeAndTimeBasedFNATP#setCheckIncrement(Duration)}.
 * The test verifies that the private {@code checkIncrement} field is updated
 * to the value supplied via the public setter.
 */
public class SizeAndTimeBasedFNATP_setCheckIncrement_6_STest {

    @Test
    public void testSetCheckIncrement() throws Exception {
        // Arrange: create a SizeAndTimeBasedFNATP instance and a Duration to set.
        SizeAndTimeBasedFNATP<Object> fnatp = new SizeAndTimeBasedFNATP<>();
        // Use the correct factory method to create a Duration instance.
        Duration expected = Duration.valueOf("5 seconds");

        // Act: invoke the method under test.
        fnatp.setCheckIncrement(expected);

        // Assert: use reflection to read the private field and verify it was updated.
        Field checkIncrementField = SizeAndTimeBasedFNATP.class.getDeclaredField("checkIncrement");
        checkIncrementField.setAccessible(true);
        Object actual = checkIncrementField.get(fnatp);

        assertEquals("The checkIncrement field should be set to the supplied Duration",
                     expected, actual);
    }
}
