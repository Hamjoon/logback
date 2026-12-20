// import ch.qos.logback.core.ContextAware;
// import ch.qos.logback.core.LoggerContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateZeroAttributes_Test {

    // the ContextAware passed to the constructor
    @Mock
//     ContextAware origin;

    // context returned by origin.getContext()
    @Mock
//     LoggerContext context;

    // interpretation context used for line number lookup
    @Mock
    SaxEventInterpretationContext seic;

    // Attributes supplied to the validator
    @Mock
    Attributes attributes;

//     class ThrowingValidator extends PreconditionValidator {

//         ThrowingValidator(ContextAware origin, SaxEventInterpretationContext seic, String tag, Attributes attrs) {
            super(origin, seic, tag, attrs);
        }

//         @Override
//         public void addError(String msg) {
//             throw new IllegalStateException("addError failed");
//         }
    }

    /**
     * A validator that deliberately throws from {@code addError} – used in one
     * of the tests.
     */
//     class ThrowingValidator extends PreconditionValidator {

        ThrowingValidator(ContextAware origin, SaxEventInterpretationContext seic, String tag, Attributes attrs) {
            super(origin, seic, tag, attrs);
        }

        @Override
        public void addError(String msg) {
            throw new IllegalStateException("addError failed");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // origin must return a non‑null context, otherwise ContextAwareBase will NPE
        when(origin.getContext()).thenReturn(context);
    }

    /* --------------------------------------------------------------------- */
//     private PreconditionValidator createValidator(String tag, SaxEventInterpretationContext seic, Attributes attrs) {
//         return new PreconditionValidator(origin, seic, tag, attrs);
//     }

//     @Test
//     void validateZeroAttributes_whenAttributesIsNull_shouldRemainValidAndNoError() {
//         // Arrange
//         PreconditionValidator validator = createValidator("anyTag", seic, null);
//         PreconditionValidator spy = spy(validator);
//         // Act
//         PreconditionValidator returned = spy.validateZeroAttributes();
//         // Assert
//         assertSame(validator, returned, "Method must return the same instance");
//         assertTrue(spy.isValid(), "Validator should stay valid when attributes are null");
//         verify(spy, never()).addError(anyString());
//     }

//     @Test
//     void validateZeroAttributes_whenNoAttributes_shouldRemainValidAndNoError() {
//         // Arrange – Attributes with length 0
//         when(attributes.getLength()).thenReturn(0);
//         PreconditionValidator validator = new PreconditionValidator(origin, seic, "myTag", attributes);
//         PreconditionValidator spyValidator = spy(validator);
//         // Act
//         spyValidator.validateZeroAttributes();
//         // Assert
//         assertTrue(spyValidator.isValid(), "Validator should stay valid when there are no attributes");
//         verify(spyValidator, never()).addError(anyString());
//     }

//     @Test
//     void validateZeroAttributes_whenAttributesPresent_shouldMarkInvalidAndAddError() {
//         // Arrange – Attributes with a non‑zero length
//         when(attributes.getLength()).thenReturn(2);
//         PreconditionValidator validator = new PreconditionValidator(origin, seic, "myTag", attributes);
//         PreconditionValidator spyValidator = spy(validator);
//         // Mock the static call Action.getLineNumber(seic) to return a deterministic line number
//         try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
//             mockedAction.when(() -> Action.getLineNumber(seic)).thenReturn(42);
//             // Act
//             spyValidator.validateZeroAttributes();
//             // Assert
//             assertFalse(spyValidator.isValid(), "Validator should become invalid when attributes are present");
//             verify(spyValidator, times(1)).addError(argThat(msg -> msg.contains("myTag") && msg.contains("42")));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_whenNoAttributesAndTagAndSeicNull_shouldRemainValid() {
//         // Arrange: attributes mock returns length 0
//         when(attributes.getLength()).thenReturn(0);
//         PreconditionValidator validator = createValidator(null, null, attributes);
//         PreconditionValidator spy = spy(validator);
//         // Act
//         PreconditionValidator returned = spy.validateZeroAttributes();
//         // Assert
//         assertSame(validator, returned);
//         assertTrue(spy.isValid(), "Validator stays valid when there are no attributes");
//         verify(spy, never()).addError(anyString());
//     }

//     @Test
//     void validateZeroAttributes_whenNoAttributesAndTagProvided_shouldRemainValid() {
//         // Arrange
//         when(attributes.getLength()).thenReturn(0);
//         PreconditionValidator validator = createValidator("emptyTag", seic, attributes);
//         PreconditionValidator spy = spy(validator);
//         // Act
//         PreconditionValidator returned = spy.validateZeroAttributes();
//         // Assert
//         assertSame(validator, returned);
//         assertTrue(spy.isValid());
//         verify(spy, never()).addError(anyString());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_whenAttributesPresent_shouldMarkInvalidAndLogError() {
//         // Arrange
//         when(attributes.getLength()).thenReturn(2);
//         PreconditionValidator validator = createValidator("myTag", seic, attributes);
//         PreconditionValidator spy = spy(validator);
//         // Mock static call Action.getLineNumber(seic) → 42
//         try (MockedStatic<Action> mocked = mockStatic(Action.class)) {
//             mocked.when(() -> Action.getLineNumber(seic)).thenReturn(42);
//             // Act
//             PreconditionValidator returned = spy.validateZeroAttributes();
//             // Assert
//             assertSame(validator, returned);
//             assertFalse(spy.isValid(), "Validator becomes invalid when attributes are present");
//             verify(spy, times(1)).addError(argThat(msg -> msg.contains("myTag") && msg.contains("42")));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_tagIsNullAndAttributesPresent_shouldLogNullTag() {
//         // Arrange
//         when(attributes.getLength()).thenReturn(1);
//         PreconditionValidator validator = createValidator(null, seic, attributes);
//         PreconditionValidator spy = spy(validator);
//         try (MockedStatic<Action> mocked = mockStatic(Action.class)) {
//             mocked.when(() -> Action.getLineNumber(seic)).thenReturn(55);
//             // Act
//             spy.validateZeroAttributes();
//             // Assert
//             assertFalse(spy.isValid());
//             verify(spy).addError(argThat(msg -> msg.contains("Element [null] should have no attributes") && msg.contains("55")));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_seicIsNullAndAttributesPresent_shouldUsePlaceholderLineNumber() {
//         // Arrange
//         when(attributes.getLength()).thenReturn(3);
//         PreconditionValidator validator = createValidator("someTag", null, attributes);
//         PreconditionValidator spy = spy(validator);
//         // Mock Action.getLineNumber(null) to return -1 (any placeholder is fine)
//         try (MockedStatic<Action> mocked = mockStatic(Action.class)) {
//             mocked.when(() -> Action.getLineNumber(null)).thenReturn(-1);
//             // Act
//             spy.validateZeroAttributes();
//             // Assert
//             assertFalse(spy.isValid());
//             verify(spy).addError(argThat(msg -> msg.contains("someTag") && msg.contains("-1")));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_alreadyInvalidValidator_shouldKeepInvalidAndLogAgain() {
//         // Arrange
//         when(attributes.getLength()).thenReturn(2);
//         PreconditionValidator validator = createValidator("alreadyBad", seic, attributes);
//         // Force the validator to be invalid before calling the method
//         // package‑private field
//         validator.valid = false;
//         PreconditionValidator spy = spy(validator);
//         try (MockedStatic<Action> mocked = mockStatic(Action.class)) {
//             mocked.when(() -> Action.getLineNumber(seic)).thenReturn(7);
//             // Act
//             spy.validateZeroAttributes();
//             // Assert
//             assertFalse(spy.isValid(), "Validator stays invalid");
//             verify(spy).addError(argThat(msg -> msg.contains("alreadyBad") && msg.contains("7")));
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_attributesGetLengthThrowsRuntimeException_propagates() {
//         // Arrange
//         when(attributes.getLength()).thenThrow(new RuntimeException("boom"));
//         PreconditionValidator validator = createValidator("anyTag", seic, attributes);
//         // Act & Assert
//         RuntimeException ex = assertThrows(RuntimeException.class, validator::validateZeroAttributes, "Exception from attributes.getLength() must propagate");
//         assertEquals("boom", ex.getMessage());
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_actionGetLineNumberThrowsNullPointerException_propagates() {
//         // Arrange
//         when(attributes.getLength()).thenReturn(2);
//         PreconditionValidator validator = createValidator("badTag", null, attributes);
//         PreconditionValidator spy = spy(validator);
//         try (MockedStatic<Action> mocked = mockStatic(Action.class)) {
//             mocked.when(() -> Action.getLineNumber(null)).thenThrow(new NullPointerException("seic is null"));
//             // Act & Assert
//             NullPointerException npe = assertThrows(NullPointerException.class, spy::validateZeroAttributes, "NullPointerException from Action.getLineNumber must propagate");
//             assertEquals("seic is null", npe.getMessage());
//         }
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     void validateZeroAttributes_addErrorThrowsIllegalStateException_propagates() {
//         // Arrange
//         when(attributes.getLength()).thenReturn(1);
//         // Subclass that overrides addError to throw.
//         class ThrowingValidator extends PreconditionValidator {
// 
//             ThrowingValidator(ContextAware origin, SaxEventInterpretationContext seic, String tag, Attributes attrs) {
//                 super(origin, seic, tag, attrs);
//             }
// 
//             @Override
//             public void addError(String msg) {
//                 throw new IllegalStateException("addError failed");
//             }
//         }
//         ThrowingValidator validator = new ThrowingValidator(origin, seic, "errorTag", attributes);
//         try (MockedStatic<Action> mocked = mockStatic(Action.class)) {
//             mocked.when(() -> Action.getLineNumber(seic)).thenReturn(77);
//             // Act & Assert
//             IllegalStateException ise = assertThrows(IllegalStateException.class, validator::validateZeroAttributes, "Exception from addError must propagate");
//             assertEquals("addError failed", ise.getMessage());
//         }
//     }
}