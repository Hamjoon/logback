package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getActiveFileName_Test {

    // The policy under test – a spy so we can stub the protected method.
    private TimeBasedRollingPolicy<Object> policy;

    // Mock of the dependent naming & triggering policy.
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and then spy it.
        policy = spy(new TimeBasedRollingPolicy<>());
        // Inject the mocked naming policy (default for most tests).
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions so each test starts clean.
        clearInvocations(namingPolicy);
        clearInvocations(policy);
    }

    @Test
    void shouldReturnParentsRawFilePropertyWhenItIsNotNull() {
        // GIVEN
        String expected = "parentRawFile.log";
        // Stub the protected method to return a non‑null value.
        doReturn(expected).when(policy).getParentsRawFileProperty();
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(expected, actual, "The active file name should be the parents raw file property");
        // The naming policy must not be consulted in this branch.
        verifyNoInteractions(namingPolicy);
    }

    @Test
    void shouldReturnCurrentPeriodsFileNameWhenParentsRawFilePropertyIsNull() {
        // GIVEN
        doReturn(null).when(policy).getParentsRawFileProperty();
        String expected = "active-period.log";
        when(namingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn(expected);
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(expected, actual, "The active file name should be obtained from the naming policy");
        // Verify that the naming policy was indeed queried.
        verify(namingPolicy, times(1)).getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }

    @Test
    void shouldReturnEmptyStringWhenParentsRawFilePropertyIsEmpty() {
        // GIVEN
        String expected = "";
        doReturn(expected).when(policy).getParentsRawFileProperty();
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertEquals(expected, actual, "An empty string returned by getParentsRawFileProperty() must be propagated unchanged");
        verifyNoInteractions(namingPolicy);
    }

    @Test
    void shouldReturnNullWhenNamingPolicyReturnsNull() {
        // GIVEN
        doReturn(null).when(policy).getParentsRawFileProperty();
        when(namingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn(null);
        // WHEN
        String actual = policy.getActiveFileName();
        // THEN
        assertNull(actual, "If the naming policy returns null, getActiveFileName() must propagate the null");
        verify(namingPolicy, times(1)).getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }

    @Test
    void shouldThrowNullPointerExceptionWhenParentsRawFilePropertyIsNullAndNamingPolicyIsNull() throws Exception {
        // GIVEN
        doReturn(null).when(policy).getParentsRawFileProperty();
        // Force the internal field to be null via reflection (the field has package‑private visibility).
        Field field = TimeBasedRollingPolicy.class.getDeclaredField("timeBasedFileNamingAndTriggeringPolicy");
        field.setAccessible(true);
        field.set(policy, null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, policy::getActiveFileName, "When both the parent property and the naming policy are null, a NullPointerException should be thrown");
    }

    @Test
    void shouldPropagateExceptionFromGetParentsRawFileProperty() {
        // GIVEN
        doThrow(new IllegalStateException("simulated mis‑configuration")).when(policy).getParentsRawFileProperty();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, policy::getActiveFileName, "Exceptions from getParentsRawFileProperty() must propagate");
        assertEquals("simulated mis‑configuration", thrown.getMessage());
    }

    @Test
    void shouldPropagateExceptionFromNamingPolicyMethod() {
        // GIVEN
        doReturn(null).when(policy).getParentsRawFileProperty();
        when(namingPolicy.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenThrow(new IllegalArgumentException("policy not started"));
        // WHEN / THEN
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, policy::getActiveFileName, "Exceptions from the naming policy must propagate");
        assertEquals("policy not started", thrown.getMessage());
    }
}
