package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_STest {

    @Test
    public void testSetMaxFileSize() {
        // Create the policy instance (generic type is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Verify the default maxFileSize is Long.MAX_VALUE (the Logback default)
        assertEquals(Long.MAX_VALUE, policy.getMaxFileSize().getSize());

        // Set a concrete max file size and verify the getter reflects the change
        FileSize tenMiB = new FileSize(10L * 1024 * 1024); // 10 MiB
        policy.setMaxFileSize(tenMiB);
        assertSame("The maxFileSize reference should be the one we set", tenMiB, policy.getMaxFileSize());
        assertEquals(10L * 1024 * 1024, policy.getMaxFileSize().getSize());

        // Change it again to a different value and ensure the update occurs
        FileSize oneGiB = new FileSize(1L * 1024 * 1024 * 1024); // 1 GiB
        policy.setMaxFileSize(oneGiB);
        assertSame(oneGiB, policy.getMaxFileSize());
        assertEquals(1L * 1024 * 1024 * 1024, policy.getMaxFileSize().getSize());

        // Verify that passing null results in a NullPointerException (as per Logback's implementation)
        try {
            policy.setMaxFileSize(null);
            fail("Expected NullPointerException when setting null FileSize");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
