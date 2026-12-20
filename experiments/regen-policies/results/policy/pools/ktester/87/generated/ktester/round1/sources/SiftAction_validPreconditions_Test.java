package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftAction_validPreconditions_Test {

    @Mock
    SaxEventInterpretationContext mockContext;

    @Mock
    Attributes mockAttributes;

    private SiftAction siftAction;

    /**
     * Simple holder for a single test case of the null‑argument suite.
     */
    private static class NullArgumentCase {

        final SaxEventInterpretationContext intercon;

        final String name;

        final Attributes attributes;

        final String description;

        NullArgumentCase(SaxEventInterpretationContext intercon, String name, Attributes attributes, String description) {
            this.intercon = intercon;
            this.name = name;
            this.attributes = attributes;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // SiftAction has a public no‑arg constructor (inherited from BaseModelAction)
        siftAction = new SiftAction();
    }

    /**
     * Supplies the combinations of arguments where exactly one parameter is {@code null}.
     * The expected exception for each case is {@link NullPointerException}.
     */
    private static Stream<NullArgumentCase> nullArgumentProvider() {
        return Stream.of(new NullArgumentCase(null, "sift", mockAttributes(), "intercon is null"), new NullArgumentCase(mockContext(), null, mockAttributes(), "name is null"), new NullArgumentCase(mockContext(), "sift", null, "attributes is null"));
    }

    // Helper methods to create mocks for the provider (they are created lazily per test run).
    private static SaxEventInterpretationContext mockContext() {
        return mock(SaxEventInterpretationContext.class);
    }

    private static Attributes mockAttributes() {
        Attributes attrs = mock(Attributes.class);
        // The validator checks for zero attributes via getLength().
        when(attrs.getLength()).thenReturn(0);
        return attrs;
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // Arrange
        boolean expectedValidity = true;
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            // The constructor arguments are: (SiftAction, SaxEventInterpretationContext, String, Attributes)
            // No need to assert them here, but they are available via ctx.arguments()
            when(mock.isValid()).thenReturn(expectedValidity);
            // validateZeroAttributes() is void; we simply let it do nothing.
            doNothing().when(mock).validateZeroAttributes();
        })) {
            // Act
            boolean actual = siftAction.validPreconditions(mockContext, "sift", mockAttributes);
            // Assert
            assertEquals(expectedValidity, actual, "validPreconditions should return the validator's isValid() result");
            // Verify that exactly one PreconditionValidator was created and that validateZeroAttributes() was invoked.
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            verify(mockedValidator.constructed().get(0)).validateZeroAttributes();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // Arrange
        boolean expectedValidity = false;
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(expectedValidity);
            doNothing().when(mock).validateZeroAttributes();
        })) {
            // Act
            boolean actual = siftAction.validPreconditions(mockContext, "sift", mockAttributes);
            // Assert
            assertEquals(expectedValidity, actual, "validPreconditions should propagate a false result from the validator");
            // Verify construction and method call as in the positive case.
            assertEquals(1, mockedValidator.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            verify(mockedValidator.constructed().get(0)).validateZeroAttributes();
        }
    }

    /**
     * Parameterized test that verifies a {@link NullPointerException} is thrown
     * when any required argument is {@code null}.
     */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("nullArgumentProvider")
    void validPreconditions_throwsNPEWhenArgumentIsNull(NullArgumentCase testCase) {
        // Arrange
        // (No mocking of PreconditionValidator – we want the real constructor to run
        //  and throw NPE for the null argument.)
        // Act & Assert
        assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(testCase.intercon, testCase.name, testCase.attributes), "validPreconditions should throw NullPointerException when " + testCase.description);
    }
}
