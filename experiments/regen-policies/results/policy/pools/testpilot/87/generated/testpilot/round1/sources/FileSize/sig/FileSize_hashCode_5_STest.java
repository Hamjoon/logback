package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link FileSize#hashCode()}.
 */
public class FileSize_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Two instances with the same size must have identical hash codes
        FileSize fs1 = new FileSize(12_345L);
        FileSize fs2 = new FileSize(12_345L);
        assertEquals("Hash codes should be equal for equal sizes", fs1.hashCode(), fs2.hashCode());

        // An instance with a different size should (normally) have a different hash code
        FileSize fs3 = new FileSize(54_321L);
        assertNotEquals("Hash codes should differ for different sizes", fs1.hashCode(), fs3.hashCode());

        // Verify that the implementation follows the contract (size ^ (size >>> 32))
        long size = 12_345L;
        int expectedHash = (int) (size ^ (size >>> 32));
        assertEquals("Hash code should match the expected bit‑wise calculation", expectedHash, fs1.hashCode());
    }
}
