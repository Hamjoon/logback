package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class RollingFileAppender_getFile_Test {

    /**
     * The appender under test.
     */
    private RollingFileAppender<Object> appender;

    /**
     * Mocked RollingPolicy that will supply the active file name.
     */
    @Mock
    private RollingPolicy mockedRollingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender for each test and inject the mocked RollingPolicy.
        appender = new RollingFileAppender<>();
        // The setRollingPolicy method is public, so we can safely inject the mock.
        appender.setRollingPolicy(mockedRollingPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        reset(mockedRollingPolicy);
    }

    /**
     * Supplies the different exception instances used in {@link #getFilePropagatesException}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> exceptionProvider() {
        return Stream.of(arguments(new IllegalStateException("policy not started")), arguments(new RuntimeException("generic runtime error")));
    }

    /**
     * Verify that {@code getFile()} delegates to the rolling policy and returns the
     * active file name supplied by the policy.
     */
    @Test
    void getFileReturnsActiveFileName() {
        // GIVEN
        String expectedFileName = "logs/app-2023-01-01.log";
        when(mockedRollingPolicy.getActiveFileName()).thenReturn(expectedFileName);
        // WHEN
        String actualFileName = appender.getFile();
        // THEN
        assertEquals(expectedFileName, actualFileName, "getFile() should return the active file name from the RollingPolicy");
        verify(mockedRollingPolicy, times(1)).getActiveFileName();
    }

    /**
     * Verify that {@code getFile()} correctly propagates a {@code null} value
     * from the rolling policy.
     */
    @Test
    void getFileReturnsNullWhenActiveFileNameIsNull() {
        // GIVEN
        when(mockedRollingPolicy.getActiveFileName()).thenReturn(null);
        // WHEN
        String actualFileName = appender.getFile();
        // THEN
        assertNull(actualFileName, "getFile() should return null when the RollingPolicy reports a null active file name");
        verify(mockedRollingPolicy, times(1)).getActiveFileName();
    }

    /**
     * When no {@link RollingPolicy} has been set, {@code getFile()} dereferences
     * the {@code rollingPolicy} field and therefore throws a {@link NullPointerException}.
     */
    @Test
    void getFileThrowsNPEWhenRollingPolicyIsNull() {
        // GIVEN: explicitly remove the policy that was injected in @BeforeEach
        appender.setRollingPolicy(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> appender.getFile(), "Calling getFile() without a RollingPolicy should throw NullPointerException");
    }

    /**
     * Verify that any exception thrown by {@link RollingPolicy#getActiveFileName()}
     * is propagated unchanged by {@code getFile()}.
     *
     * @param toThrow the exception that the mock should throw
     */
    @ParameterizedTest(name = "[{index}] getFile() propagates {0}")
    @MethodSource("exceptionProvider")
    void getFilePropagatesException(Throwable toThrow) {
        // GIVEN
        when(mockedRollingPolicy.getActiveFileName()).thenThrow(toThrow);
        // WHEN / THEN
        assertThrows(toThrow.getClass(), () -> appender.getFile(), "getFile() should propagate the exception thrown by RollingPolicy");
        verify(mockedRollingPolicy, times(1)).getActiveFileName();
    }
}
