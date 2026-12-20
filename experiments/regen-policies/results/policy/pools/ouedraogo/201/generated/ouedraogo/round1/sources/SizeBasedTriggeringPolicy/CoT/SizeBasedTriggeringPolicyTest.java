package ch.qos.logback.core.rolling;
import ch.qos.logback.core.util.InvocationGate;


import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SizeBasedTriggeringPolicyTest {

    private SizeBasedTriggeringPolicy<Object> policy;
    private File tempFile;

    @Before
    public void setUp() throws Exception {
        policy = new SizeBasedTriggeringPolicy<>();
        tempFile = File.createTempFile("sbtp-test", ".log");
        // Ensure the file is empty at start
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.flush();
        }
    }

    @After
    public void tearDown() throws Exception {
        if (tempFile != null && tempFile.exists()) {
            tempFile.delete();
        }
    }

    /** -----------------------------------------------------------------------
     *  1. List of public methods (including constructor) extracted from the class
     *  -----------------------------------------------------------------------
     *
     *  public SizeBasedTriggeringPolicy()
     *  public void start()
     *  public boolean isTriggeringEvent(File activeFile, E event)
     *  public FileSize getMaxFileSize()
     *  public void setMaxFileSize(FileSize aMaxFileSize)
     *  public Duration getCheckIncrement()
     *  public void setCheckIncrement(Duration checkIncrement)
     */

    /** -----------------------------------------------------------------------
     *  2. Basic test cases for each public method
     *  -----------------------------------------------------------------------
     */

    @Test
    public void testConstructorCreatesPolicy() {
        assertNotNull(policy);
    }

    @Test
    public void testDefaultMaxFileSize() {
        assertEquals(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE,
                policy.getMaxFileSize().getSize());
    }

    @Test
    public void testSetAndGetMaxFileSize() {
        FileSize oneKb = FileSize.valueOf("1KB");
        policy.setMaxFileSize(oneKb);
        assertEquals(oneKb, policy.getMaxFileSize());
        assertEquals(1024L, policy.getMaxFileSize().getSize());
    }

    @Test
    public void testGetAndSetCheckIncrement() {
        Duration inc = Duration.buildByMilliseconds(500);
        policy.setCheckIncrement(inc);
        assertEquals(inc, policy.getCheckIncrement());
    }

    @Test
    public void testStartWithoutCheckIncrementUsesDefaultGate() {
        policy.start();
        // By default the policy uses SimpleInvocationGate with the default increment.
        // We verify that the internal field 'invocationGate' is an instance of SimpleInvocationGate.
        InvocationGate gate = getInvocationGateViaReflection(policy);
        assertThat(gate, instanceOf(SimpleInvocationGate.class));
    }

    @Test
    public void testIsTriggeringEventBelowThreshold() throws Exception {
        // Use a max size larger than the temporary file (which is empty)
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        policy.start();

        boolean triggered = policy.isTriggeringEvent(tempFile, new Object());
        assertFalse("Policy should not trigger when file size is below the threshold", triggered);
    }

    @Test
    public void testIsTriggeringEventAtThreshold() throws Exception {
        // Write exactly DEFAULT_MAX_FILE_SIZE bytes to the file
        writeBytesToFile(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE);
        policy.start(); // default max size is DEFAULT_MAX_FILE_SIZE

        boolean triggered = policy.isTriggeringEvent(tempFile, new Object());
        assertTrue("Policy should trigger when file size is exactly the threshold", triggered);
    }

    @Test
    public void testIsTriggeringEventAboveThreshold() throws Exception {
        // Write more than the default max size
        writeBytesToFile(tempFile, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);
        policy.start();

        boolean triggered = policy.isTriggeringEvent(tempFile, new Object());
        assertTrue("Policy should trigger when file size exceeds the threshold", triggered);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case and exception‑handling tests
     *  -----------------------------------------------------------------------
     *
     *  - verify that a non‑null checkIncrement creates a SimpleInvocationGate with the
     *    supplied increment.
     *  - verify that the InvocationGate blocks a second call that occurs too soon
     *    after the first one.
     */

    @Test
    public void testStartWithCustomCheckIncrementCreatesGateWithThatIncrement() throws Exception {
        Duration customInc = Duration.buildByMilliseconds(1000);
        policy.setCheckIncrement(customInc);
        policy.start();

        InvocationGate gate = getInvocationGateViaReflection(policy);
        assertThat(gate, instanceOf(SimpleInvocationGate.class));

        // SimpleInvocationGate stores the increment in a private field named "increment"
        Field incField = gate.getClass().getDeclaredField("increment");
        incField.setAccessible(true);
        Duration actualInc = (Duration) incField.get(gate);
        assertEquals(customInc, actualInc);
    }

    @Test
    public void testInvocationGateBlocksTooSoonCalls() throws Exception {
        // Set a very small max size so the file will always be over the limit
        policy.setMaxFileSize(FileSize.valueOf("1B"));
        // Use a check increment of 1 second
        policy.setCheckIncrement(Duration.buildBySeconds(1));
        policy.start();

        // Write 2 bytes to ensure size > max
        writeBytesToFile(tempFile, 2);

        // First call – gate should allow the check
        boolean first = policy.isTriggeringEvent(tempFile, new Object());
        assertTrue("First call should be allowed and trigger", first);

        // Immediate second call – gate should consider it "too soon" and return false
        boolean second = policy.isTriggeringEvent(tempFile, new Object());
        assertFalse("Second call should be blocked by InvocationGate and return false", second);
    }

    /** -----------------------------------------------------------------------
     *  Helper methods
     *  -----------------------------------------------------------------------
     */

    private void writeBytesToFile(File file, long byteCount) throws Exception {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            byte[] buffer = new byte[8192];
            long remaining = byteCount;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                fos.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
            fos.flush();
        }
    }

    private InvocationGate getInvocationGateViaReflection(SizeBasedTriggeringPolicy<?> policy) {
        try {
            Field gateField = SizeBasedTriggeringPolicy.class.getDeclaredField("invocationGate");
            gateField.setAccessible(true);
            return (InvocationGate) gateField.get(policy);
        } catch (Exception e) {
            fail("Unable to access invocationGate via reflection: " + e.getMessage());
            return null; // unreachable
        }
    }
}
