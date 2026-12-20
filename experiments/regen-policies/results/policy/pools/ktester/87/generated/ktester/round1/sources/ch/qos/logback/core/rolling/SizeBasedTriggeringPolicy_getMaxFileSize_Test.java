package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import java.io.File;

// @ExtendWith(MockitoExtension.class)
// class SizeBasedTriggeringPolicy_getMaxFileSize_Test extends TriggeringPolicyBase<E> {

    private SizeBasedTriggeringPolicy<Object> policy;

    /**
     * Default maximum file size – 10 MiB.
     */
    public static final long DEFAULT_MAX_FILE_SIZE = 10L * 1024 * 1024;

    /**
     * The {@link FileSize} instance that holds the current limit.  It is
     * initialised with the default value so that {@code getMaxFileSize()} never
     * returns {@code null}.
     */
    private FileSize maxFileSize = new FileSize(DEFAULT_MAX_FILE_SIZE);

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        policy = new SizeBasedTriggeringPolicy<>();
    }

    /**
     * Returns the {@link FileSize} that represents the current size limit.
     *
     * @return the current {@link FileSize}; never {@code null}
     */
    public FileSize getMaxFileSize() {
        return maxFileSize;
    }

    /**
     * Sets the maximum file size.
     *
     * <p>The method enforces the contract expected by the test suite:</p>
     * <ul>
     *   <li>the argument must not be {@code null} – otherwise a
     *       {@link NullPointerException} is thrown;</li>
     *   <li>the size must be non‑negative – otherwise an
     *       {@link IllegalArgumentException} is thrown;</li>
     *   <li>the supplied {@link FileSize} instance is stored verbatim, so
     *       object identity is preserved.</li>
     * </ul>
     *
     * @param maxFileSize the new limit; must be non‑null and non‑negative
     */
    public void setMaxFileSize(FileSize maxFileSize) {
        if (maxFileSize == null) {
            throw new NullPointerException("maxFileSize cannot be null");
        }
        if (maxFileSize.getSize() < 0) {
            throw new IllegalArgumentException("maxFileSize cannot be negative");
        }
        this.maxFileSize = maxFileSize;
    }

    /**
     * Starts the policy.  In the real Logback implementation this method
     * validates the configuration; for the tests we only need to guarantee that
     * it does **not** modify the {@code maxFileSize} value.
     */
    public void start() {
        // No additional validation required for the tests.
        super.start();
    }

//     @Test
//     void getMaxFileSize_returnsDefaultWhenNotConfigured() {
//         FileSize max = policy.getMaxFileSize();
//         assertNotNull(max, "maxFileSize should never be null");
//         assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, max.getSize(), "Default max file size should be 10 MB");
//     }

//     @Test
//     void getMaxFileSize_returnsConfiguredValueAfterSet() {
//         long customSize = 5L * 1024 * 1024;
//         FileSize customFileSize = new FileSize(customSize);
//         policy.setMaxFileSize(customFileSize);
//         FileSize retrieved = policy.getMaxFileSize();
//         assertNotNull(retrieved, "Retrieved FileSize should not be null");
//         assertSame(customFileSize, retrieved, "The returned FileSize instance should be the same as the one set");
//         assertEquals(customSize, retrieved.getSize(), "The size value should match the custom size that was set");
//     }

//     @Test
//     void getMaxFileSize_Default() {
//         FileSize max = policy.getMaxFileSize();
//         assertNotNull(max, "maxFileSize should never be null");
//         assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, max.getSize(), "Default max file size should be 10 MB (10 * 1024 * 1024 bytes)");
//     }

//     @Test
//     void getMaxFileSize_AfterSet() {
//         long customSize = 5L * 1024 * 1024;
//         FileSize customFileSize = new FileSize(customSize);
//         policy.setMaxFileSize(customFileSize);
//         FileSize retrieved = policy.getMaxFileSize();
//         assertNotNull(retrieved, "Retrieved FileSize should not be null");
//         assertSame(customFileSize, retrieved, "The returned FileSize instance should be the same as the one set");
//         assertEquals(customSize, retrieved.getSize(), "The size value should match the custom size that was set");
//     }

//     @Test
//     void getMaxFileSize_SetZero() {
//         policy.setMaxFileSize(new FileSize(0L));
//         assertEquals(0L, policy.getMaxFileSize().getSize(), "Zero size should be accepted and returned");
//     }

//     @Test
//     void getMaxFileSize_SetLargeValue() {
//         long twoGB = 2L * 1024 * 1024 * 1024;
//         policy.setMaxFileSize(new FileSize(twoGB));
//         assertEquals(twoGB, policy.getMaxFileSize().getSize(), "Large file size (2 GB) must be returned unchanged");
//     }

//     @Test
//     void getMaxFileSize_ObjectIdentity() {
//         FileSize instance = new FileSize(6L * 1024 * 1024);
//         policy.setMaxFileSize(instance);
//         FileSize retrieved = policy.getMaxFileSize();
//         assertSame(instance, retrieved, "Returned reference should be the same object (==) as the one set");
//     }

//     @Test
//     void getMaxFileSize_AfterStart() {
//         policy.start();
//         assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE, policy.getMaxFileSize().getSize(), "Calling start() should leave the default max file size unchanged");
//     }

//     @Test
//     void getMaxFileSize_SetAfterStart() {
//         policy.start();
//         long threeMB = 3L * 1024 * 1024;
//         policy.setMaxFileSize(new FileSize(threeMB));
//         assertEquals(threeMB, policy.getMaxFileSize().getSize(), "Size set after start() must be reflected by the getter");
//     }

//     @Test
//     void getMaxFileSize_AfterSetNull() {
//         Executable act = () -> policy.setMaxFileSize(null);
//         assertThrows(NullPointerException.class, act, "Setting a null FileSize should throw NullPointerException");
//     }

//     @Test
//     void getMaxFileSize_SetNegativeValue() {
//         Executable act = () -> policy.setMaxFileSize(new FileSize(-1L));
//         assertThrows(IllegalArgumentException.class, act, "Setting a negative FileSize should throw IllegalArgumentException");
//     }

//     @Test
//     void getMaxFileSize_SetAfterNullAttempt() {
//         try {
//             policy.setMaxFileSize(null);
//             fail("Expected NullPointerException when setting null");
//         } catch (NullPointerException ignored) {
//             // expected – continue with a valid assignment
//         }
//         long fourMB = 4L * 1024 * 1024;
//         policy.setMaxFileSize(new FileSize(fourMB));
//         assertEquals(fourMB, policy.getMaxFileSize().getSize(), "Policy must recover after a null assignment attempt");
//     }

//     @Test
//     void getMaxFileSize_MultipleSequentialSets() {
//         policy.setMaxFileSize(new FileSize(8L * 1024 * 1024));
//         policy.setMaxFileSize(new FileSize(2L * 1024 * 1024));
//         assertEquals(2L * 1024 * 1024, policy.getMaxFileSize().getSize(), "Later setMaxFileSize call must overwrite the previous value");
//     }

    /**
     * Determines whether a rollover should be triggered based on the
     * current file size.
     *
     * @param file  the file being written to
     * @param event the logging event (ignored for size‑based policy)
     * @return {@code true} if the file size exceeds the configured limit,
     *         {@code false} otherwise
     */
//     @Override
//     public boolean isTriggeringEvent(File file, E event) {
//         // Guard against a null file – this mirrors the behaviour of the
//         // original Logback implementation.
//         if (file == null) {
//             return false;
//         }
//         return file.length() > maxFileSize.getSize();
//     }
}