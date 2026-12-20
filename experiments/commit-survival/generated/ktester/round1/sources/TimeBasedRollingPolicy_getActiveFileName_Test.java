package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_getActiveFileName_Test {

    // Mock of the dependent naming policy
    @Mock
    TimeBasedFileNamingAndTriggeringPolicy<Object> namingPolicyMock;

    // Instance of the class under test
    TimeBasedRollingPolicy<Object> policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy instance for each test and inject the mock naming policy
        policy = new TimeBasedRollingPolicy<>();
        policy.setTimeBasedFileNamingAndTriggeringPolicy(namingPolicyMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        clearInvocations(namingPolicyMock);
    }

    @Test
    void getActiveFileName_returnsParentsRawFileProperty_whenNotNull() {
        // Arrange: create a spy so we can stub the protected getParentsRawFileProperty()
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        String expected = "parentRawFile.log";
        // Stub the protected method to return a non‑null value
        doReturn(expected).when(spyPolicy).getParentsRawFileProperty();
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertEquals(expected, actual, "When parentsRawFileProperty is set, it should be returned directly.");
        // Verify that the naming policy is never consulted in this path
        verifyNoInteractions(namingPolicyMock);
    }

    @Test
    void getActiveFileName_returnsCurrentPeriodsFileName_whenParentsRawFilePropertyIsNull() {
        // Arrange: spy the policy to make getParentsRawFileProperty() return null
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(null).when(spyPolicy).getParentsRawFileProperty();
        String expected = "currentPeriodFile.log";
        when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn(expected);
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertEquals(expected, actual, "When parentsRawFileProperty is null, the policy should delegate to the naming policy.");
        // Verify that the naming policy method was invoked exactly once
        verify(namingPolicyMock, times(1)).getCurrentPeriodsFileNameWithoutCompressionSuffix();
    }

    @Test
    void getActiveFileName_returnsEmptyString_whenParentsRawFilePropertyIsEmpty() {
        // Arrange
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn("").when(spyPolicy).getParentsRawFileProperty();
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertEquals("", actual, "Empty string from parentsRawFileProperty should be returned unchanged.");
        verifyNoInteractions(namingPolicyMock);
    }

    @Test
    void getActiveFileName_returnsWhitespace_whenParentsRawFilePropertyIsWhitespace() {
        // Arrange
        String whitespace = "   ";
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(whitespace).when(spyPolicy).getParentsRawFileProperty();
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertEquals(whitespace, actual, "Whitespace string from parentsRawFileProperty should be returned unchanged.");
        verifyNoInteractions(namingPolicyMock);
    }

    @Test
    void getActiveFileName_propagatesNull_whenBothSourcesReturnNull() {
        // Arrange
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(null).when(spyPolicy).getParentsRawFileProperty();
        when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn(null);
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertNull(actual, "When both sources return null, getActiveFileName() should return null.");
    }

    @Test
    void getActiveFileName_returnsEmptyString_whenNamingPolicyReturnsEmpty() {
        // Arrange
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(null).when(spyPolicy).getParentsRawFileProperty();
        when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn("");
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertEquals("", actual, "Empty string from naming policy should be propagated.");
    }

    @Test
    void getActiveFileName_returnsWhitespace_whenNamingPolicyReturnsWhitespace() {
        // Arrange
        String whitespace = "   ";
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(null).when(spyPolicy).getParentsRawFileProperty();
        when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenReturn(whitespace);
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertEquals(whitespace, actual, "Whitespace from naming policy should be propagated.");
    }

    @Test
    void getActiveFileName_throwsNullPointerException_whenNamingPolicyIsNull() {
        // Arrange: remove the naming policy
        policy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(null).when(spyPolicy).getParentsRawFileProperty();
        // Act & Assert
        assertThrows(NullPointerException.class, spyPolicy::getActiveFileName, "When naming policy is null and parentsRawFileProperty is null, a NullPointerException is expected.");
    }

    @Test
    void getActiveFileName_propagatesIllegalStateException_fromParentsRawFileProperty() {
        // Arrange
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doThrow(new IllegalStateException("boom")).when(spyPolicy).getParentsRawFileProperty();
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, spyPolicy::getActiveFileName, "Exception from getParentsRawFileProperty should propagate.");
        assertEquals("boom", ex.getMessage());
        // Ensure naming policy was never touched
        verifyNoInteractions(namingPolicyMock);
    }

    @Test
    void getActiveFileName_propagatesIllegalStateException_fromNamingPolicy() {
        // Arrange
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(null).when(spyPolicy).getParentsRawFileProperty();
        when(namingPolicyMock.getCurrentPeriodsFileNameWithoutCompressionSuffix()).thenThrow(new IllegalStateException("policy failure"));
        // Act & Assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, spyPolicy::getActiveFileName, "Exception from naming policy should propagate.");
        assertEquals("policy failure", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] parentsRawFileProperty={0}, expected={1}")
    @CsvSource({ // non‑null normal string
    "'parentFile.txt', parentFile.txt", // empty string
    "'', ''", // whitespace string (note: CSV keeps spaces)
    "'   ',   " })
    void getActiveFileName_variousParentsRawFilePropertyValues(String parentsRawFileProperty, String expected) {
        // Arrange
        TimeBasedRollingPolicy<Object> spyPolicy = spy(policy);
        doReturn(parentsRawFileProperty).when(spyPolicy).getParentsRawFileProperty();
        // Act
        String actual = spyPolicy.getActiveFileName();
        // Assert
        assertEquals(expected, actual, "Returned value should match the stubbed parentsRawFileProperty.");
        // Naming policy must not be consulted when the value is non‑null (including empty/whitespace)
        verifyNoInteractions(namingPolicyMock);
    }
}