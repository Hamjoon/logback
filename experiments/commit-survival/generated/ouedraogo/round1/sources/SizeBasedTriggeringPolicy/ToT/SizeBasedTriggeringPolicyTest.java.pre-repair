package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.SimpleInvocationGate;
import org.junit.Test;
import org.junit.Rule;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeBasedTriggeringPolicy}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>default configuration (max file size, check increment)</li>
 *   <li>setter / getter contracts</li>
 *   <li>behaviour of {@code start()} when a {@code Duration} is supplied</li>
 *   <li>triggering logic based on file size</li>
 *   <li>the interaction with the internal {@link InvocationGate}</li>
 * </ul>
 * No mocks or subclassing of library classes are used – only the public API
 * and reflection (to inspect private fields) as permitted by the assignment.
 */
public class SizeBasedTriggeringPolicyTest<E> {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    /** Helper to read a private field via reflection. */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    /** Helper to write {@code size} bytes into {@code file}. */
    private static void fillFile(File file, long size) throws Exception {
        try (FileOutputStream out = new FileOutputStream(file)) {
            byte[] buffer = new byte[8192];
            long remaining = size;
            while (remaining > 0) {
                int toWrite = (int) Math.min(buffer.length, remaining);
                out.write(buffer, 0, toWrite);
                remaining -= toWrite;
            }
        }
    }

    @Test
    public void defaultMaxFileSize_isTenMegabytes() {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        assertThat(policy.getMaxFileSize().getSize(),
                is(equalTo(SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE)));
    }

    @Test
    public void setMaxFileSize_changesThreshold() {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        FileSize newSize = new FileSize(1024L); // 1 KB
        policy.setMaxFileSize(newSize);
        assertThat(policy.getMaxFileSize(), is(sameInstance(newSize)));
    }

    @Test
    public void getAndSetCheckIncrement_roundTrip() {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        Duration d = Duration.buildBySeconds(5);
        policy.setCheckIncrement(d);
        assertThat(policy.getCheckIncrement(), is(sameInstance(d)));
    }

    @Test
    public void start_initialisesInvocationGate_whenCheckIncrementIsSet() throws Exception {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        Duration incr = Duration.buildByMilliseconds(250);
        policy.setCheckIncrement(incr);
        policy.start();

        // The private field 'invocationGate' must be an instance of SimpleInvocationGate
        Object gate = getPrivateField(policy, "invocationGate");
        assertThat(gate, instanceOf(SimpleInvocationGate.class));
    }

    @Test
    public void isTriggeringEvent_returnsTrue_whenFileSizeExceedsMax_andGateAllows() throws Exception {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        // make the gate always allow (unbounded duration)
        policy.setCheckIncrement(Duration.buildUnbounded());
        policy.start();

        File temp = folder.newFile("big.log");
        // write a file that is twice the default max size
        fillFile(temp, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE * 2L);

        assertTrue(policy.isTriggeringEvent(temp, null));
    }

    @Test
    public void isTriggeringEvent_returnsFalse_whenFileSizeBelowMax() throws Exception {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        policy.setCheckIncrement(Duration.buildUnbounded());
        policy.start();

        File temp = folder.newFile("small.log");
        // write a file that is half the default max size
        fillFile(temp, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE / 2L);

        assertFalse(policy.isTriggeringEvent(temp, null));
    }

    @Test
    public void invocationGate_preventsTooFrequentChecks() throws Exception {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        // a 1‑second increment means a second call in the same millisecond is too soon
        policy.setCheckIncrement(Duration.buildByMilliseconds(1000));
        policy.start();

        File temp = folder.newFile("threshold.log");
        // ensure the file size exceeds the default threshold
        fillFile(temp, SizeBasedTriggeringPolicy.DEFAULT_MAX_FILE_SIZE + 1);

        // first invocation – gate has not been used yet, should be true
        boolean first = policy.isTriggeringEvent(temp, null);
        assertTrue("first check should trigger", first);

        // second invocation immediately after – gate should deem it "too soon"
        boolean second = policy.isTriggeringEvent(temp, null);
        assertFalse("second check should be suppressed by InvocationGate", second);
    }

    @Test
    public void setMaxFileSize_toSmallerValue_affectsTriggering() throws Exception {
        SizeBasedTriggeringPolicy<E> policy = new SizeBasedTriggeringPolicy<>();
        policy.setCheckIncrement(Duration.buildUnbounded());
        policy.start();

        // shrink the threshold to 1 KB
        policy.setMaxFileSize(new FileSize(1024L));

        File temp = folder.newFile("tiny.log");
        fillFile(temp, 2048L); // 2 KB > 1 KB

        assertTrue("file larger than new tiny threshold should trigger", policy.isTriggeringEvent(temp, null));
    }
}
