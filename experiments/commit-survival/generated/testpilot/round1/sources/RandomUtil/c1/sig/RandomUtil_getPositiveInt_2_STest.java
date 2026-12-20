// Use this package and copy the imports your test needs.
package ch.qos.logback.core.testUtil;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.RandomUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class RandomUtil_getPositiveInt_2_STest {

    @Test
    public void testGetPositiveInt() {
        // Obtain an initial value and verify it is non‑negative.
        int first = RandomUtil.getPositiveInt();
        assertTrue("First value should be non‑negative", first >= 0);

        // Run the method many times to ensure it consistently returns non‑negative values
        // and that at least one subsequent call yields a different result (basic randomness check).
        boolean differentFound = false;
        for (int i = 0; i < 100; i++) {
            int value = RandomUtil.getPositiveInt();
            assertTrue("Returned value should be non‑negative", value >= 0);
            if (value != first) {
                differentFound = true;
            }
        }

        assertTrue("Multiple calls should produce varying results", differentFound);
    }
}
