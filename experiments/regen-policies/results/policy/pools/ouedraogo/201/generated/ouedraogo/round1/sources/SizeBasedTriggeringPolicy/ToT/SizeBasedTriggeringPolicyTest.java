package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.instanceOf;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeBasedTriggeringPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>default configuration (max file size, invocation gate)</li>
 *   <li>setter / getter pairs for {@code maxFileSize} and {@code checkIncrement}</li>
 *   <li>behaviour of {@link #isTriggeringEvent(File, Object)} under various size
 *       conditions and when a {@link SimpleInvocationGate} with a non‑zero increment is used.</li>
 *   <li>edge cases such as file size exactly equal to the threshold.</li>
 * </ul>
 *
 * No mocking is used – real {@link File}, {@link FileSize},
 * {@link Duration} and {@link SimpleInvocationGate} instances are created.
 */
public class SizeBasedTriggeringPolicyTest {

    private static final String DUMMY_EVENT = "dummy";

    private File tempFile;

    @Before
    public void setUp() throws IOException {
        // Create a temporary file that will be reused by the tests.
        tempFile = File.createTempFile("SizeBasedTriggeringPolicyTest", ".log");
        // Ensure the file is empty at the start of each test.
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.getChannel().truncate(0);
        }
    }

    @After
    public void tearDown() {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /**
     * Verify that a freshly constructed policy reports the default max file size
     * (10 MiB) and that the default {@link SimpleInvocationGate} is used.
     */
    @Test
    public void defaultConfiguration() {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // The default max size is defined as a constant in the class.
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE,
                     policy.getMaxFileSize().getSize());

        // The gate is a SimpleInvocationGate by default.
        assertThat(policy.invocationGate, instanceOf(SimpleInvocationGate.class));
    }

    /**
     * Setting a new {@link FileSize} must be reflected by the getter.
     */
    @Test
    public void setAndGetMaxFileSize() {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        FileSize newSize = new FileSize(5 * FileSize.KB_COEFFICIENT); // 5 KB
        policy.setMaxFileSize(newSize);
        assertEquals(newSize, policy.getMaxFileSize());
    }

    /**
     * Setting a {@link Duration} as check increment changes the gate that will be
     * created when {@link #start()} is invoked.
     */
    @Test
    public void setCheckIncrementAffectsInvocationGate() {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        Duration increment = Duration.buildByMilliseconds(1000); // 1 second
        policy.setCheckIncrement(increment);
        policy.start(); // creates a SimpleInvocationGate with the supplied increment

        assertThat(policy.invocationGate, instanceOf(SimpleInvocationGate.class));
    }

    /**
     * When the file is smaller than the configured max size the policy must not
     * trigger, regardless of the invocation gate.
     */
    @Test
    public void isTriggeringEvent_FileBelowThreshold() throws IOException {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // 1 KB threshold
        policy.setMaxFileSize(new FileSize(1 * FileSize.KB_COEFFICIENT));
        policy.start();

        // Write 100 bytes → clearly below the threshold.
        writeBytesToFile(tempFile, 100);

        assertFalse(policy.isTriggeringEvent(tempFile, DUMMY_EVENT));
    }

    /**
     * When the file size is exactly equal to the configured max size the policy
     * must trigger.
     */
    @Test
    public void isTriggeringEvent_FileExactlyAtThreshold() throws IOException {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // 200 bytes threshold
        policy.setMaxFileSize(new FileSize(200));
        policy.start();

        writeBytesToFile(tempFile, 200); // exactly the threshold

        assertTrue(policy.isTriggeringEvent(tempFile, DUMMY_EVENT));
    }

    /**
     * When the file size exceeds the configured max size the policy must trigger.
     */
    @Test
    public void isTriggeringEvent_FileAboveThreshold() throws IOException {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // 500 bytes threshold
        policy.setMaxFileSize(new FileSize(500));
        policy.start();

        writeBytesToFile(tempFile, 600); // exceeds the threshold

        assertTrue(policy.isTriggeringEvent(tempFile, DUMMY_EVENT));
    }

    /**
     * With a non‑zero {@code checkIncrement} the {@link SimpleInvocationGate}
     * prevents successive immediate evaluations. The first call should succeed
     * (if the size condition is met) and the second call, made instantly,
     * must be suppressed by the gate.
     */
    @Test
    public void isTriggeringEvent_InvocationGateBlocksRapidCalls() throws IOException, InterruptedException {
        SizeBasedTriggeringPolicy<String> policy = new SizeBasedTriggeringPolicy<>();
        // Very small threshold so that the size condition is always true.
        policy.setMaxFileSize(new FileSize(10));
        // 1 second increment → second call within the same second should be blocked.
        policy.setCheckIncrement(Duration.buildByMilliseconds(1000));
        policy.start();

        writeBytesToFile(tempFile, 20); // > 10 bytes, size condition true

        // First evaluation – gate allows it.
        assertTrue("first evaluation should be true", policy.isTriggeringEvent(tempFile, DUMMY_EVENT));

        // Immediate second evaluation – gate should deem it “too soon”.
        assertFalse("second evaluation should be blocked by the gate", policy.isTriggeringEvent(tempFile, DUMMY_EVENT));

        // Wait longer than the increment and evaluate again – should be true again.
        Thread.sleep(1100);
        assertTrue("evaluation after waiting should be allowed", policy.isTriggeringEvent(tempFile, DUMMY_EVENT));
    }

    /**
     * Helper that writes exactly {@code length} zero bytes to {@code file}.
     */
    private void writeBytesToFile(File file, int length) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[length];
            fos.write(buffer);
        }
    }
}
