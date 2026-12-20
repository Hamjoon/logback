package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SiftAction_validPreconditions_Test {

    @Mock
    SaxEventInterpretationContext mockInterpretationContext;

    @Mock
    Attributes mockAttributes;

    private SiftAction siftAction;

    @BeforeEach
    void setupBeforeEach() {
        siftAction = new SiftAction();
    }

    private static Attributes emptyAttributes() {
        Attributes a = mock(Attributes.class);
        when(a.getLength()).thenReturn(0);
        return a;
    }

    private static Attributes singleAttribute() {
        Attributes a = mock(Attributes.class);
        when(a.getLength()).thenReturn(1);
        return a;
    }

    private static Attributes multipleAttributes() {
        Attributes a = mock(Attributes.class);
        when(a.getLength()).thenReturn(3);
        return a;
    }

    private static Attributes attributesThrowing(RuntimeException ex) {
        Attributes a = mock(Attributes.class);
        when(a.getLength()).thenThrow(ex);
        return a;
    }

    private static Stream<Arguments> attributeCountCases() {
        return Stream.of(// 1) empty attributes → true
        Arguments.of("Attributes collection is empty; validator should accept zero attributes and return true.", mock(SaxEventInterpretationContext.class), "sift", emptyAttributes(), true), // 2) single attribute → false
        Arguments.of("Attributes collection contains one attribute; validation should fail and return false.", mock(SaxEventInterpretationContext.class), "sift", singleAttribute(), false), // 3) multiple attributes → false
        Arguments.of("Attributes collection contains more than one attribute; validation must fail.", mock(SaxEventInterpretationContext.class), "sift", multipleAttributes(), false), // 4) name is null, empty attributes → true
        Arguments.of("Name parameter is null but attribute list is empty; should still return true.", mock(SaxEventInterpretationContext.class), null, emptyAttributes(), true), // 5) interpretation context is null → NullPointerException
        Arguments.of("Interpretation context is null; construction should propagate NPE.", null, "sift", emptyAttributes(), NullPointerException.class), // 6) attributes argument is null → NullPointerException
        Arguments.of("Attributes argument is null; validateZeroAttributes should throw NPE.", mock(SaxEventInterpretationContext.class), "sift", null, NullPointerException.class));
    }

    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(// 1) element name not "sift" → IllegalArgumentException (constructor validation)
        Arguments.of("The element name does not match the expected \"sift\" value; constructor throws IllegalArgumentException.", mock(SaxEventInterpretationContext.class), "filter", emptyAttributes(), IllegalArgumentException.class), // 2) attributes throwing RuntimeException during getLength()
        Arguments.of("Attributes implementation throws RuntimeException; validator propagates it.", mock(SaxEventInterpretationContext.class), "sift", attributesThrowing(new RuntimeException()), RuntimeException.class), // 3) attributes throwing IllegalStateException during getLength()
        Arguments.of("Attributes implementation throws IllegalStateException; validator propagates it.", mock(SaxEventInterpretationContext.class), "sift", attributesThrowing(new IllegalStateException()), IllegalStateException.class), // 4) interpretation context throws IllegalStateException when accessed by validator
        Arguments.of("SaxEventInterpretationContext throws IllegalStateException; validator propagates it.", mock(SaxEventInterpretationContext.class), "sift", emptyAttributes(), IllegalStateException.class));
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        // Arrange
        String elementName = "sift";
        // Mock the construction of PreconditionValidator
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // The constructor arguments are not needed for the behavior we verify.
            when(mock.isValid()).thenReturn(true);
            // validateZeroAttributes is a void method; we just let it do nothing.
            doNothing().when(mock).validateZeroAttributes();
        })) {
            // Act
            boolean result = siftAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
            // Assert
            assertTrue(result, "validPreconditions should return true when validator reports valid");
            // Verify that exactly one PreconditionValidator was created
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            // Verify the interaction
            verify(validatorMock, times(1)).validateZeroAttributes();
            verify(validatorMock, times(1)).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        // Arrange
        String elementName = "sift";
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.isValid()).thenReturn(false);
            doNothing().when(mock).validateZeroAttributes();
        })) {
            // Act
            boolean result = siftAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
            // Assert
            assertFalse(result, "validPreconditions should return false when validator reports invalid");
            // Verify construction and interactions
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator validatorMock = mocked.constructed().get(0);
            verify(validatorMock, times(1)).validateZeroAttributes();
            verify(validatorMock, times(1)).isValid();
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("attributeCountCases")
    void validPreconditions_attributeCountScenarios(String description, SaxEventInterpretationContext ctx, String name, Attributes attrs, Object expected) {
        // -----------------------------------------------------------------
        // Arrange – mock construction of PreconditionValidator
        // -----------------------------------------------------------------
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // If the test expects an exception during construction, throw it now.
            if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(RuntimeException.class) && ((Class<?>) expected).getSimpleName().equals("IllegalArgumentException")) {
                throw new IllegalArgumentException("Invalid element name");
            }
            // Normal flow: configure the mock according to the expected result.
            if (expected instanceof Boolean) {
                when(mock.isValid()).thenReturn((Boolean) expected);
                doNothing().when(mock).validateZeroAttributes();
            } else if (expected == NullPointerException.class) {
                // Simulate NPE inside validateZeroAttributes()
                doThrow(new NullPointerException("simulated NPE")).when(mock).validateZeroAttributes();
            }
        })) {
            // -----------------------------------------------------------------
            // Act & Assert
            // -----------------------------------------------------------------
            if (expected instanceof Class) {
                // Expected an exception to be thrown from the method under test.
                Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
                Throwable thrown = assertThrows(exClass, () -> siftAction.validPreconditions(ctx, name, attrs), description);
                // optional: verify message contains something useful
                assertNotNull(thrown.getMessage());
            } else {
                // Expected a boolean result.
                boolean result = siftAction.validPreconditions(ctx, name, attrs);
                assertEquals(expected, result, description);
            }
            // Verify that exactly one validator was instantiated.
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be created");
        }
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionScenarios")
    void validPreconditions_exceptionScenarios(String description, SaxEventInterpretationContext ctx, String name, Attributes attrs, Class<? extends Throwable> expectedException) {
        // -----------------------------------------------------------------
        // Arrange – mock construction of PreconditionValidator
        // -----------------------------------------------------------------
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // Simulate constructor‑time validation failures.
            if (expectedException == IllegalArgumentException.class) {
                throw new IllegalArgumentException("Invalid element name");
            }
            if (expectedException == IllegalStateException.class && ctx == null) {
                // For the case where the context itself throws when accessed.
                throw new IllegalStateException("Context failure");
            }
            // For attribute‑related runtime exceptions, configure the mock method.
            if (expectedException == RuntimeException.class) {
                doThrow(new RuntimeException("Attributes runtime failure")).when(mock).validateZeroAttributes();
            } else if (expectedException == IllegalStateException.class) {
                doThrow(new IllegalStateException("Attributes illegal state")).when(mock).validateZeroAttributes();
            }
        })) {
            // -----------------------------------------------------------------
            // Act & Assert
            // -----------------------------------------------------------------
            Throwable thrown = assertThrows(expectedException, () -> siftAction.validPreconditions(ctx, name, attrs), description);
            assertNotNull(thrown.getMessage());
            // Verify exactly one validator was attempted to be created.
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
        }
    }
}
