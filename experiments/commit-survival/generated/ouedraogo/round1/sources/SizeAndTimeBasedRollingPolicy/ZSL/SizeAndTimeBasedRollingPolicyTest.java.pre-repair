package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.spi.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedRollingPolicy}.
 *
 * The tests focus on the {@code start()} method because it is the only
 * behaviour that contains conditional logic in the class under test.
 *
 * <ul>
 *   <li>When {@code maxFileSize} is not set an error must be reported and the
 *       policy must stay stopped.</li>
 *   <li>When {@code maxFileSize} is set and {@code totalSizeCap} is equal or
 *       larger, the policy must start and a {@link SizeAndTimeBasedFNATP}
 *       instance must be installed as the triggering policy.</li>
 *   <li>When {@code totalSizeCap} is smaller than {@code maxFileSize} an error
 *       must be reported and the policy must stay stopped.</li>
 *   <li>The {@code toString()} implementation must follow the documented format.</li>
 * </ul>
 *
 * A minimal {@link Context} mock together with a {@link StatusManager} mock is
 * used to capture the error messages that {@code addError(..)} produces.
 *
 * No other Logback classes are mocked – the real {@link SizeAndTimeBasedRollingPolicy},
 * {@link TimeBasedRollingPolicy} and related infrastructure are instantiated.
 */
public class SizeAndTimeBasedRollingPolicyTest {

    private Context mockContext;
    private StatusManager mockStatusManager;
    private SizeAndTimeBasedRollingPolicy<Object> policy;

    @Before
    public void setUp() {
        // Mock the Context and its StatusManager so we can capture status messages.
        mockContext = mock(Context.class);
        mockStatusManager = mock(StatusManager.class);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);

        // Create a fresh policy instance for every test.
        policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setContext(mockContext);
        // A dummy file name pattern – required by the parent start() implementation.
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
    }

    /**
     * Verify that calling {@code start()} without configuring {@code maxFileSize}
     * causes an error to be reported and the policy remains stopped.
     */
    @Test
    public void startWithoutMaxFileSize_reportsErrorAndDoesNotStart() {
        // totalSizeCap is set to a large value so that the later size‑cap check does
        // not interfere with the test.
        policy.setTotalSizeCap(FileSize.valueOf("10MB"));

        policy.start();

        // Policy must not be marked as started.
        assertFalse("Policy should not be started when maxFileSize is missing", policy.isStarted());

        // Capture the status that was added via addError(...)
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertNotNull("A Status object should have been added", captured);
        assertThat(captured.getMessage(), containsString("maxFileSize property is mandatory"));
    }

    /**
     * When a valid {@code maxFileSize} is supplied and the {@code totalSizeCap}
     * is large enough, the policy should start successfully and install a
     * {@link SizeAndTimeBasedFNATP} as the triggering policy.
     */
    @Test
    public void startWithValidMaxFileSize_andSufficientTotalSizeCap_startsPolicy() {
        // Configure a reasonable max file size.
        FileSize maxSize = FileSize.valueOf("2KB");
        policy.setMaxFileSize(maxSize);

        // totalSizeCap must be >= maxFileSize.
        policy.setTotalSizeCap(FileSize.valueOf("10KB"));

        policy.start();

        // The policy should be started.
        assertTrue("Policy should be started when configuration is valid", policy.isStarted());

        // The triggering policy must be a SizeAndTimeBasedFNATP instance.
        TimeBasedFileNamingAndTriggeringPolicy<Object> tp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("TimeBasedFileNamingAndTriggeringPolicy must not be null after start", tp);
        assertThat(tp, instanceOf(SizeAndTimeBasedFNATP.class));

        // No error should have been reported.
        verify(mockStatusManager, never()).add(any(Status.class));
    }

    /**
     * If {@code totalSizeCap} is smaller than {@code maxFileSize} the start-up
     * must fail with an appropriate error message.
     */
    @Test
    public void startWithTotalSizeCapSmallerThanMaxFileSize_reportsErrorAndDoesNotStart() {
        // maxFileSize larger than totalSizeCap.
        policy.setMaxFileSize(FileSize.valueOf("5KB"));
        policy.setTotalSizeCap(FileSize.valueOf("2KB"));

        policy.start();

        // Policy must remain stopped.
        assertFalse("Policy should not start when totalSizeCap < maxFileSize", policy.isStarted());

        // Verify that the specific error about size cap mismatch was reported.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());

        Status captured = statusCaptor.getValue();
        assertNotNull("A Status object should have been added", captured);
        assertThat(captured.getMessage(),
                allOf(containsString("totalSizeCap"),
                      containsString("maxFileSize"),
                      containsString("non-sensical")));
    }

    /**
     * The {@code toString()} implementation must return a string that contains
     * the class name and the object's hash code.
     */
    @Test
    public void toString_returnsClassNameAndHashCode() {
        String str = policy.toString();
        assertThat(str, startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // The part after '@' should be the hash code in decimal form.
        String hashPart = str.substring(str.indexOf('@') + 1);
        try {
            int hash = Integer.parseInt(hashPart);
            // The hash code of the object must match the parsed value.
            assertEquals("Hash code part of toString must match object's hashCode()", policy.hashCode(), hash);
        } catch (NumberFormatException e) {
            fail("Hash code portion of toString is not a valid integer: " + hashPart);
        }
    }
}
