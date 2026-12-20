package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addError_2_Test {

    private TestDynamicConverter converter;

    @Mock
    private ContextAwareBase // mock for the delegated ContextAwareBase
    mockCab;

    private AutoCloseable mocks;

    /**
     * Concrete subclass needed because {@link DynamicConverter} is abstract.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // not relevant for these tests
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (required for @Mock fields without MockitoExtension on JUnit 5)
        mocks = MockitoAnnotations.openMocks(this);
        // Create a fresh concrete converter instance for each test.
        converter = new TestDynamicConverter();
        // Replace the real ContextAwareBase with the mock.
        // The field is package‑private, therefore accessible from this test class.
        converter.cab = mockCab;
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Release Mockito resources.
        mocks.close();
        // Help GC and avoid accidental reuse.
        converter = null;
    }

    /**
     * Supplies the arguments for {@link #addError_delegatesToContextAwareBase}.
     *
     * The fourth element is a human‑readable description used only for the
     * test name.
     */
    private static Stream<Arguments> addErrorArguments() {
        return Stream.of(// 1. Standard non‑null message and throwable
        Arguments.of("Standard error message", new IllegalArgumentException("illegal argument"), false, "Verify normal delegation with a non‑null message and a non‑null throwable."), // 2. Non‑null message, null throwable
        Arguments.of("Error with null throwable", null, false, "Check that a null throwable is accepted and correctly recorded."), // 3. Null message, non‑null throwable
        Arguments.of(null, new RuntimeException("runtime"), false, "Validate handling of a null message while the throwable is non‑null."), // 4. Both parameters null
        Arguments.of(null, null, false, "Ensure that both parameters being null does not cause a failure."), // 5. After the converter has been stopped
        Arguments.of("Message after stop", new Exception("after stop"), true, "Confirm that lifecycle state does not affect delegation after stop()."));
    }

    @Test
    void addError_delegatesToContextAwareBase() {
        // GIVEN
        String expectedMessage = "test error message";
        RuntimeException expectedException = new RuntimeException("cause");
        // WHEN
        converter.addError(expectedMessage, expectedException);
        // THEN
        verify(mockCab, times(1)).addError(expectedMessage, expectedException);
        verifyNoMoreInteractions(mockCab);
    }

    @Test
    void addError_withNullMessageAndException_delegatesCorrectly() {
        // GIVEN
        String nullMessage = null;
        Throwable nullThrowable = null;
        // WHEN
        converter.addError(nullMessage, nullThrowable);
        // THEN
        verify(mockCab, times(1)).addError(nullMessage, nullThrowable);
        verifyNoMoreInteractions(mockCab);
    }
}