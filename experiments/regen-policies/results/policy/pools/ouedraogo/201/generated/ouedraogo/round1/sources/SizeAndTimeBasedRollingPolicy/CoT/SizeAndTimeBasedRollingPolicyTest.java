package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SizeAndTimeBasedRollingPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction</li>
 *   <li>Normal start‑up when configuration is correct</li>
 *   <li>Failure when {@code maxFileSize} is not set</li>
 *   <li>Failure when {@code totalSizeCap} is smaller than {@code maxFileSize}</li>
 *   <li>Behaviour of {@code setMaxFileSize}</li>
 *   <li>String representation produced by {@code toString()}</li>
 * </ul>
 *
 * Only classes, constructors and methods that appear in the supplied source
 * code (or its declared public API) are used – no additional Logback internals
 * are mocked or subclassed.  A minimal {@link Context} mock is supplied so that
 * {@code addError(...)} does not throw a {@code NullPointerException}.
 */
public class SizeAndTimeBasedRollingPolicyTest {

    private SizeAndTimeBasedRollingPolicy<Object> policy;
    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        // Create a fresh policy instance before each test
        policy = new SizeAndTimeBasedRollingPolicy<>();

        // Mock a Context and its StatusManager – this is the only use of Mockito
        // and does not involve subclassing or mocking any Logback abstract classes.
        mockContext = Mockito.mock(Context.class);
        mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Give the policy a context so that addError / addInfo work without NPE.
        policy.setContext(mockContext);

        // A file name pattern is required by the parent class before start().
        policy.setFileNamePattern("test-%d{yyyy-MM-dd}.%i.log");
    }

    /**
     * Public methods of {@link SizeAndTimeBasedRollingPolicy} (including inherited
     * ones that are overridden) are:
     *
     * <pre>
     * void start()
     * void setMaxFileSize(FileSize aMaxFileSize)
     * String toString()
     * </pre>
     *
     * The remaining public methods belong to the superclass {@link TimeBasedRollingPolicy}
     * and are not the primary focus of these tests.
     */

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testSetMaxFileSize_assignsValue() {
        FileSize size = FileSize.valueOf("10MB");
        policy.setMaxFileSize(size);
        // Use reflection to verify the private field (since there is no getter)
        try {
            java.lang.reflect.Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
            f.setAccessible(true);
            FileSize actual = (FileSize) f.get(policy);
            assertEquals("maxFileSize should be set correctly", size, actual);
        } catch (Exception e) {
            fail("Reflection failed: " + e.getMessage());
        }
    }

    @Test
    public void testToString_format() {
        String s = policy.toString();
        assertTrue("toString should start with class identifier",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // the hash code part must be the policy's own hashCode()
        String hashPart = s.substring(s.lastIndexOf('@') + 1);
        assertEquals("Hash code part must match object's hashCode",
                Integer.toHexString(System.identityHashCode(policy)),
                hashPart);
    }

    // -----------------------------------------------------------------------
    // Edge‑case / error handling tests for start()
    // -----------------------------------------------------------------------

    @Test
    public void testStartFailsWhenMaxFileSizeIsNull() {
        // maxFileSize is deliberately left null
        policy.start();

        // The policy must not be marked as started
        assertFalse("Policy should not be started when maxFileSize is null", policy.isStarted());

        // Verify that an error was logged via the mocked StatusManager
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce())
                .add(Mockito.argThat(status -> status.getMessage().contains("maxFileSize property is mandatory")));
    }

    @Test
    public void testStartFailsWhenTotalSizeCapSmallerThanMaxFileSize() {
        // Configure a valid maxFileSize
        policy.setMaxFileSize(FileSize.valueOf("10MB"));

        // totalSizeCap is smaller than maxFileSize – this should trigger an error
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));

        policy.start();

        assertFalse("Policy should not be started when totalSizeCap < maxFileSize", policy.isStarted());

        // Verify that the appropriate error message was sent to the StatusManager
        Mockito.verify(mockStatusManager, Mockito.atLeastOnce())
                .add(Mockito.argThat(status ->
                        status.getMessage().contains("totalSizeCap") &&
                        status.getMessage().contains("maxFileSize")));
    }

    @Test
    public void testStartSucceedsWithValidConfiguration() {
        // Proper configuration: maxFileSize set and totalSizeCap >= maxFileSize
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));

        policy.start();

        assertTrue("Policy should be started with a valid configuration", policy.isStarted());

        // The triggering policy installed by start() must be a SizeAndTimeBasedFileNamingAndTriggeringPolicy
        assertNotNull("timeBasedFileNamingAndTriggeringPolicy must be set", policy.getTimeBasedFileNamingAndTriggeringPolicy());
        assertTrue("Installed policy should be an instance of SizeAndTimeBasedFileNamingAndTriggeringPolicy",
                policy.getTimeBasedFileNamingAndTriggeringPolicy()
                        instanceof SizeAndTimeBasedFileNamingAndTriggeringPolicy);
    }

    // -----------------------------------------------------------------------
    // Additional sanity checks for start() when totalSizeCap is unbounded
    // -----------------------------------------------------------------------

    @Test
    public void testStartSucceedsWhenTotalSizeCapIsUnbounded() {
        // maxFileSize is defined
        policy.setMaxFileSize(FileSize.valueOf("10MB"));

        // By default the parent policy treats totalSizeCap as unbounded.
        // No explicit totalSizeCap is set, therefore the start should succeed.
        policy.start();

        assertTrue("Policy should start when totalSizeCap is unbounded", policy.isStarted());
    }
}
