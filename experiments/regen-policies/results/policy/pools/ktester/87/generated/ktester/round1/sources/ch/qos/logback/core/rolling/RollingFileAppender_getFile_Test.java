package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getFile_Test {

    /**
     * Instance under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Mocked rolling policy that will be injected into the appender.
     */
    @Mock
//     private RollingPolicy<Object> mockRollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test to avoid state leakage.
        appender = new RollingFileAppender<>();
        // The mock is injected by MockitoExtension; we do not start the appender
        // because {@code getFile()} does not depend on the lifecycle.
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up any internal state.
        // Stopping is safe even if the appender was never started.
        appender.stop();
    }

    /**
     * Supplies the different return values required by the parameterized test.
     */
    private static Stream<Arguments> provideRollingPolicyFileNames() {
        return Stream.of(// normal non‑empty name
        Arguments.of("logs/app-2023-01-01.log"), // empty string edge case
        Arguments.of(""), // null edge case
        Arguments.of((String) null));
    }

    @Test
    void testGetFileDelegatesToRollingPolicy() {
        // GIVEN
        String expectedFileName = "active.log";
        when(mockRollingPolicy.getActiveFileName()).thenReturn(expectedFileName);
        appender.setRollingPolicy(mockRollingPolicy);
        // WHEN
        String actualFileName = appender.getFile();
        // THEN
        assertEquals(expectedFileName, actualFileName, "RollingFileAppender#getFile() should return the value provided by RollingPolicy#getActiveFileName()");
        // Verify that the appender indeed called the method exactly once.
        verify(mockRollingPolicy, times(1)).getActiveFileName();
    }

    @Test
    void testGetFileThrowsWhenRollingPolicyIsNull() {
        // GIVEN
        // No rolling policy is set – the internal field remains null.
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFile(), "Calling getFile() without a RollingPolicy should throw NullPointerException");
    }

    /**
     * Verify that {@code getFile()} returns exactly what the injected
     * {@link RollingPolicy} provides – this includes a typical file name,
     * an empty string and {@code null}.
     */
    @ParameterizedTest(name = "{index} => expected=''{0}''")
    @MethodSource("provideRollingPolicyFileNames")
    void testGetFileReturnsValuesProvidedByRollingPolicy(String expected) {
        // GIVEN
        when(mockRollingPolicy.getActiveFileName()).thenReturn(expected);
        appender.setRollingPolicy(mockRollingPolicy);
        // WHEN
        String actual = appender.getFile();
        // THEN
        if (expected == null) {
            assertNull(actual, "Expected null to be propagated unchanged");
        } else {
            assertEquals(expected, actual, "RollingFileAppender#getFile() should return the exact value from RollingPolicy#getActiveFileName()");
        }
        verify(mockRollingPolicy, times(1)).getActiveFileName();
    }

    @Test
    void testGetFilePropagatesNullPointerExceptionFromPolicy() {
        // GIVEN
        when(mockRollingPolicy.getActiveFileName()).thenThrow(new NullPointerException("policy NPE"));
        appender.setRollingPolicy(mockRollingPolicy);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFile(), "NullPointerException thrown by RollingPolicy should be propagated");
    }

    @Test
    void testGetFilePropagatesIllegalStateExceptionFromPolicy() {
        // GIVEN
        when(mockRollingPolicy.getActiveFileName()).thenThrow(new IllegalStateException("illegal state"));
        appender.setRollingPolicy(mockRollingPolicy);
        // WHEN / THEN
        assertThrows(IllegalStateException.class, () -> appender.getFile(), "IllegalStateException thrown by RollingPolicy should be propagated");
    }

    @Test
    void testGetFilePropagatesRuntimeExceptionFromPolicy() {
        // GIVEN
        when(mockRollingPolicy.getActiveFileName()).thenThrow(new RuntimeException("generic runtime"));
        appender.setRollingPolicy(mockRollingPolicy);
        // WHEN / THEN
        assertThrows(RuntimeException.class, () -> appender.getFile(), "RuntimeException thrown by RollingPolicy should be propagated");
    }
}