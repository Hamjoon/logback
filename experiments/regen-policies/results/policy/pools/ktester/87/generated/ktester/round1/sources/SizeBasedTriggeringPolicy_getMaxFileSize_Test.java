package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SizeBasedTriggeringPolicy_getMaxFileSize_Test {

    private SizeBasedTriggeringPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        policy = new SizeBasedTriggeringPolicy<>();
    }

    @Test
    void getMaxFileSize_returnsDefaultWhenNotConfigured() {
        // given – a freshly created SizeBasedTriggeringPolicy (handled in @BeforeEach)
        // when
        FileSize max = policy.getMaxFileSize();
        // then
        assertNotNull(max, "maxFileSize should never be null");
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, max.getSize(), "Default max file size should be 10 MB");
    }

    @Test
    void getMaxFileSize_returnsConfiguredValueAfterSet() {
        // given
        // 5 MB
        long customSize = 5L * 1024 * 1024;
        FileSize customFileSize = new FileSize(customSize);
        policy.setMaxFileSize(customFileSize);
        // when
        FileSize retrieved = policy.getMaxFileSize();
        // then
        assertNotNull(retrieved, "Retrieved FileSize should not be null");
        assertSame(customFileSize, retrieved, "The returned FileSize instance should be the same as the one set");
        assertEquals(customSize, retrieved.getSize(), "The size value should match the custom size that was set");
    }

    @Test
    void getMaxFileSize_Default() {
        // When a new policy is created without any configuration,
        // the default max file size must be 10 MB.
        FileSize max = policy.getMaxFileSize();
        assertNotNull(max, "maxFileSize should never be null");
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, max.getSize(), "Default max file size should be 10 MB (10 * 1024 * 1024 bytes)");
    }

    @Test
    void getMaxFileSize_AfterSet() {
        // After calling setMaxFileSize(5 MB) the getter must return the same instance.
        // 5 MB
        long customSize = 5L * 1024 * 1024;
        FileSize customFileSize = new FileSize(customSize);
        policy.setMaxFileSize(customFileSize);
        FileSize retrieved = policy.getMaxFileSize();
        assertNotNull(retrieved, "Retrieved FileSize should not be null");
        assertSame(customFileSize, retrieved, "The returned FileSize instance should be the same as the one set");
        assertEquals(customSize, retrieved.getSize(), "The size value should match the custom size that was set");
    }

    @Test
    void getMaxFileSize_SetZero() {
        // Zero is a valid limit – the getter must return 0 bytes.
        policy.setMaxFileSize(new FileSize(0L));
        assertEquals(0L, policy.getMaxFileSize().getSize(), "Zero size should be accepted and returned");
    }

    @Test
    void getMaxFileSize_SetLargeValue() {
        // 2 GB should be handled correctly.
        long twoGB = 2L * 1024 * 1024 * 1024;
        policy.setMaxFileSize(new FileSize(twoGB));
        assertEquals(twoGB, policy.getMaxFileSize().getSize(), "Large file size (2 GB) must be returned unchanged");
    }

    @Test
    void getMaxFileSize_ObjectIdentity() {
        // The getter must return the exact same object that was supplied.
        // 6 MB
        FileSize instance = new FileSize(6L * 1024 * 1024);
        policy.setMaxFileSize(instance);
        FileSize retrieved = policy.getMaxFileSize();
        assertSame(instance, retrieved, "Returned reference should be the same object (==) as the one set");
    }

    @Test
    void getMaxFileSize_AfterStart() {
        // start() must not modify the default maxFileSize.
        policy.start();
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, policy.getMaxFileSize().getSize(), "Calling start() should leave the default max file size unchanged");
    }

    @Test
    void getMaxFileSize_SetAfterStart() {
        // After start() we must still be able to change the size.
        policy.start();
        long threeMB = 3L * 1024 * 1024;
        policy.setMaxFileSize(new FileSize(threeMB));
        assertEquals(threeMB, policy.getMaxFileSize().getSize(), "Size set after start() must be reflected by the getter");
    }

    @Test
    void getMaxFileSize_AfterSetNull() {
        // setMaxFileSize(null) is expected to throw NPE (or IllegalArgumentException).
        Executable act = () -> policy.setMaxFileSize(null);
        assertThrows(NullPointerException.class, act, "Setting a null FileSize should throw NullPointerException");
    }

    @Test
    void getMaxFileSize_SetNegativeValue() {
        // Negative sizes are illegal – an IllegalArgumentException should be thrown.
        Executable act = () -> policy.setMaxFileSize(new FileSize(-1L));
        assertThrows(IllegalArgumentException.class, act, "Setting a negative FileSize should throw IllegalArgumentException");
    }

    @Test
    void getMaxFileSize_SetAfterNullAttempt() {
        // After a failed null assignment the policy should still accept a valid size.
        try {
            policy.setMaxFileSize(null);
            fail("Expected NullPointerException when setting null");
        } catch (NullPointerException ignored) {
            // expected – continue with a valid assignment
        }
        long fourMB = 4L * 1024 * 1024;
        policy.setMaxFileSize(new FileSize(fourMB));
        assertEquals(fourMB, policy.getMaxFileSize().getSize(), "Policy must recover after a null assignment attempt");
    }

    @Test
    void getMaxFileSize_MultipleSequentialSets() {
        // First set 8 MB, then overwrite with 2 MB – final value must be 2 MB.
        policy.setMaxFileSize(new FileSize(8L * 1024 * 1024));
        policy.setMaxFileSize(new FileSize(2L * 1024 * 1024));
        assertEquals(2L * 1024 * 1024, policy.getMaxFileSize().getSize(), "Later setMaxFileSize call must overwrite the previous value");
    }
}
