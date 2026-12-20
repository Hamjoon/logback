package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.FileSize;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getActiveFileName_Test {

    private TimeBasedRollingPolicy<Object> policy;

    private TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicyMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy on it so we can stub the protected method.
        policy = spy(new TimeBasedRollingPolicy<>());
        // Mock the naming/triggering policy that the rolling policy delegates to.
        namingPolicyMock = mock(TimeBasedFileNamingAndTriggeringPolicy.class);
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicyMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and mock to avoid cross‑test interference.
        clearInvocations(policy, namingPolicyMock);
    }

    @Test
    @DisplayName("When parents raw file property is set, it is returned")
    void getActiveFileName_returnsParentsRawFileProperty_whenNotNull() {
        // GIVEN
        String expected = "parentRawFile.log";
        // Stub the protected method in the spy.
        doReturn(expected).when(policy).getParentsRawFileProperty();
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(expected, actual, "The active file name should be the value returned by getParentsRawFileProperty()");
        // Verify that we never consulted the naming policy in this branch.
        verifyNoInteractions(namingPolicyMock);
    }

    @Test
    @DisplayName("When parents raw file property is null, delegate to naming policy")
    void getActiveFileName_delegatesToNamingPolicy_whenParentsRawFilePropertyIsNull() {
        // GIVEN: parents raw file property is null, naming policy returns a name.
        doReturn(null).when(policy).getParentsRawFileProperty();
        String expected = "active-2023-08-01.log";
        when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn(expected);
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(expected, actual, "The active file name should be obtained from the naming policy when parents raw file property is null");
        verify(namingPolicyMock, times(1)).getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }

    @Test
    @DisplayName("When both parents raw file property and naming policy return null, result is null")
    void getActiveFileName_returnsNull_whenBothSourcesAreNull() {
        // GIVEN: both sources return null.
        doReturn(null).when(policy).getParentsRawFileProperty();
        when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn(null);
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertNull(actual, "When both sources are null, getActiveFileName() should propagate null");
        verify(namingPolicyMock, times(1)).getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }
}