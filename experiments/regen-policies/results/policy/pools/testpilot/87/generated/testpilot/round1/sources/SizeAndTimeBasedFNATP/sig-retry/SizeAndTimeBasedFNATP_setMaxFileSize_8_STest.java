package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedFNATP_setMaxFileSize_8_STest {

    /**
     * Helper that uses reflection to read the private {@code maxFileSize} field of
     * {@link SizeAndTimeBasedFNATP}. The production class does not expose a public
     * getter, therefore the test must reach into the internals.
     */
    private static FileSize getMaxFileSizeViaReflection(SizeAndTimeBasedFNATP<?> policy) throws Exception {
        Field f = SizeAndTimeBasedFNATP.class.getDeclaredField("maxFileSize");
        f.setAccessible(true);
        return (FileSize) f.get(policy);
    }

    @Test
    public void testSetMaxFileSize() throws Exception {
        // Create the policy instance (generic type is irrelevant for this test)
        SizeAndTimeBasedFNATP<Object> policy = new SizeAndTimeBasedFNATP<>();

        // Verify the default maxFileSize is null (Logback does not initialise it until set)
        assertNull("Default maxFileSize should be null", getMaxFileSizeViaReflection(policy));

        // Set a concrete max file size and verify the internal field reflects the change
        FileSize tenMiB = new FileSize(10L * 1024 * 1024); // 10 MiB
        policy.setMaxFileSize(tenMiB);
        assertSame("The maxFileSize reference should be the one we set", tenMiB, getMaxFileSizeViaReflection(policy));
        assertEquals(10L * 1024 * 1024, getMaxFileSizeViaReflection(policy).getSize());

        // Change it again to a different value and ensure the update occurs
        FileSize oneGiB = new FileSize(1L * 1024 * 1024 * 1024); // 1 GiB
        policy.setMaxFileSize(oneGiB);
        assertSame("The maxFileSize reference should be updated to the new instance", oneGiB,
                getMaxFileSizeViaReflection(policy));
        assertEquals(1L * 1024 * 1024 * 1024, getMaxFileSizeViaReflection(policy).getSize());

        // Verify that passing null results in a NullPointerException (as per Logback's implementation)
        try {
            policy.setMaxFileSize(null);
            fail("Expected NullPointerException when setting null FileSize");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
