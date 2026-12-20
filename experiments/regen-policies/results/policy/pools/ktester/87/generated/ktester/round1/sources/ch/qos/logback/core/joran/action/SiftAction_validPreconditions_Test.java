package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.MockedConstruction;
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

    /**
     * Validate the pre‑conditions for a {@code sift} element.
     *
     * @param intercon   the interpretation context, must not be {@code null}
     * @param name       the element name, must not be {@code null}
     * @param attributes the SAX attributes, must not be {@code null}
     * @return {@code true} if the pre‑conditions are satisfied, {@code false}
     *         otherwise.
     * @throws NullPointerException if any argument is {@code null}
     */
//     protected boolean validPreconditions(SaxEventInterpretationContext intercon, String name, Attributes attributes) {
//         // ---- Null‑argument checks -------------------------------------------------
//         Objects.requireNonNull(intercon, "intercon must not be null");
//         Objects.requireNonNull(name, "name must not be null");
//         Objects.requireNonNull(attributes, "attributes must not be null");
//         // -------------------------------------------------------------------------
//         // Create the validator and let it perform its checks.
//         PreconditionValidator validator = new PreconditionValidator(this, intercon, name, attributes);
//         // The validator may throw an exception if the attribute count is not zero;
//         // we simply invoke it – the test suite stubs this call when needed.
//         validator.validateZeroAttributes();
//         // Return the result of the validator.
//         return validator.isValid();
//     }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // Arrange
        boolean expectedValidity = true;
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(expectedValidity);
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
        // Act & Assert
        assertThrows(NullPointerException.class, () -> siftAction.validPreconditions(testCase.intercon, testCase.name, testCase.attributes), "validPreconditions should throw NullPointerException when " + testCase.description);
    }
}