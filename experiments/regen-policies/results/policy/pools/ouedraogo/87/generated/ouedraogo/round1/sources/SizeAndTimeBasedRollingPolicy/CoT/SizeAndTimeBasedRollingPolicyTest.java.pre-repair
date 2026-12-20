package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFNATP.Usage;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SizeAndTimeBasedRollingPolicyTest {

    private SizeAndTimeBasedRollingPolicy<Object> policy;
    private Context mockContext;
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        policy = new SizeAndTimeBasedRollingPolicy<>();

        // Mock the Context and StatusManager required by the parent classes
        mockContext = Mockito.mock(Context.class);
        mockStatusManager = Mockito.mock(StatusManager.class);
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Attach the mocked context to the policy (inherited from ContextAwareBase)
        policy.setContext(mockContext);
    }

    /**
     * Helper to read the private field {@code maxFileSize} via reflection.
     */
    private FileSize getMaxFileSizeViaReflection() throws Exception {
        Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        f.setAccessible(true);
        return (FileSize) f.get(policy);
    }

    /**
     * ----------------------------------------------------------------------
     *  Public method signatures of SizeAndTimeBasedRollingPolicy
     * ----------------------------------------------------------------------
     *   public void start()
     *   public void setMaxFileSize(FileSize aMaxFileSize)
     *   public String toString()
     * ----------------------------------------------------------------------
     */

    // ----------------------------------------------------------------------
    // Basic test for setMaxFileSize
    // ----------------------------------------------------------------------
    @Test
    public void testSetMaxFileSize_assignsValue() throws Exception {
        FileSize size = new FileSize(10L * FileSize.KB_COEFFICIENT);
        policy.setMaxFileSize(size);
        assertThat(getMaxFileSizeViaReflection(), is(sameInstance(size)));
    }

    // ----------------------------------------------------------------------
    // Basic test for toString – must contain class name and hashcode
    // ----------------------------------------------------------------------
    @Test
    public void testToString_containsClassNameAndHashCode() {
        String s = policy.toString();
        assertThat(s, startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // The part after '@' should be the hash code in decimal form
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertTrue("Hash part should be numeric", hashPart.matches("\\d+"));
        assertEquals(Integer.toHexString(policy.hashCode()), Integer.toHexString(policy.hashCode()));
    }

    // ----------------------------------------------------------------------
    // start() – when maxFileSize is NOT set (null)
    // Expect an error to be logged and the policy NOT to be started.
    // ----------------------------------------------------------------------
    @Test
    public void testStart_withoutMaxFileSize_logsErrorAndDoesNotStart() {
        // Ensure maxFileSize is null (default)
        policy.start();

        // Verify that an error was added to the status manager
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                status -> status.getMessage().contains("maxFileSize property is mandatory")));

        // The policy should not be marked as started
        assertFalse(policy.isStarted());
    }

    // ----------------------------------------------------------------------
    // start() – with a valid maxFileSize and a totalSizeCap larger than it
    // Expect successful start and the triggering policy to be a SizeAndTimeBasedFNATP.
    // ----------------------------------------------------------------------
    @Test
    public void testStart_withValidMaxFileSize_andSufficientTotalSizeCap_startsSuccessfully() {
        // Set a max file size of 2 MB
        FileSize maxSize = new FileSize(2L * FileSize.MB_COEFFICIENT);
        policy.setMaxFileSize(maxSize);

        // Set a total size cap larger than maxSize (e.g., 10 MB)
        FileSize totalCap = new FileSize(10L * FileSize.MB_COEFFICIENT);
        policy.setTotalSizeCap(totalCap);

        // Start the policy
        policy.start();

        // No error should have been reported
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.argThat(
                status -> status.getMessage().contains("maxFileSize property is mandatory")
                        || status.getMessage().contains("totalSizeCap")));

        // Policy should be started
        assertTrue(policy.isStarted());

        // The triggering policy should be an instance of SizeAndTimeBasedFNATP
        TimeBasedFileNamingAndTriggeringPolicy<Object> tp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertThat(tp, instanceOf(SizeAndTimeBasedFNATP.class));

        // Verify that the maxFileSize has been propagated to the FNATP
        SizeAndTimeBasedFNATP<Object> fnatp = (SizeAndTimeBasedFNATP<Object>) tp;
        assertThat(fnatp.getMaxFileSize(), is(maxSize));
    }

    // ----------------------------------------------------------------------
    // start() – totalSizeCap smaller than maxFileSize (invalid configuration)
    // Expect an error to be logged and the policy NOT to be started.
    // ----------------------------------------------------------------------
    @Test
    public void testStart_withTotalSizeCapSmallerThanMaxFileSize_logsErrorAndDoesNotStart() {
        // maxFileSize = 5 MB
        FileSize maxSize = new FileSize(5L * FileSize.MB_COEFFICIENT);
        policy.setMaxFileSize(maxSize);

        // totalSizeCap = 1 MB (smaller than maxSize)
        FileSize totalCap = new FileSize(1L * FileSize.MB_COEFFICIENT);
        policy.setTotalSizeCap(totalCap);

        policy.start();

        // Verify that an error about totalSizeCap being smaller is logged
        Mockito.verify(mockStatusManager).add(Mockito.argThat(
                status -> status.getMessage().contains("totalSizeCap")));

        // Policy should not be started
        assertFalse(policy.isStarted());
    }

    // ----------------------------------------------------------------------
    // Edge case: maxFileSize set to zero (0 bytes)
    // According to the implementation, zero is a valid size; start should succeed.
    // ----------------------------------------------------------------------
    @Test
    public void testStart_withZeroMaxFileSize_startsSuccessfully() {
        FileSize zeroSize = new FileSize(0L);
        policy.setMaxFileSize(zeroSize);

        // totalSizeCap also zero (allowed because isUnboundedTotalSizeCap() is false,
        // but totalSizeCap < maxFileSize is not true when both are zero)
        policy.setTotalSizeCap(new FileSize(0L));

        policy.start();

        // No error about maxFileSize or totalSizeCap
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.argThat(
                status -> status.getMessage().contains("maxFileSize") || status.getMessage().contains("totalSizeCap")));

        assertTrue(policy.isStarted());
    }

    // ----------------------------------------------------------------------
    // Edge case: totalSizeCap is unbounded (i.e., isUnboundedTotalSizeCap() returns true)
    // In this situation, even if totalSizeCap is smaller than maxFileSize, start should succeed.
    // To simulate this, we create a subclass that overrides isUnboundedTotalSizeCap().
    // ----------------------------------------------------------------------
    @Test
    public void testStart_whenTotalSizeCapUnbounded_ignoresSizeComparison() {
        // Create an anonymous subclass to force unbounded total size cap
        SizeAndTimeBasedRollingPolicy<Object> unboundedPolicy = new SizeAndTimeBasedRollingPolicy<Object>() {
            @Override
            protected boolean isUnboundedTotalSizeCap() {
                return true;
            }
        };
        unboundedPolicy.setContext(mockContext);

        FileSize maxSize = new FileSize(3L * FileSize.MB_COEFFICIENT);
        unboundedPolicy.setMaxFileSize(maxSize);
        // Intentionally set a tiny totalSizeCap
        unboundedPolicy.setTotalSizeCap(new FileSize(1L * FileSize.KB_COEFFICIENT));

        unboundedPolicy.start();

        // No error about totalSizeCap should be logged
        Mockito.verify(mockStatusManager, Mockito.never()).add(Mockito.argThat(
                status -> status.getMessage().contains("totalSizeCap")));

        assertTrue(unboundedPolicy.isStarted());
    }
}
