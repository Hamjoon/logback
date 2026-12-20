package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_isValid_Test {

    @Mock
    ContextAware // the origin passed to the validator
    origin;

    @Mock
    Context // context returned by origin.getContext()
    context;

    @Mock
    SaxEventInterpretationContext // parsing context
    seic;

    @Mock
    Attributes // XML attributes supplied to the validator
    attributes;

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the validator can obtain a non‑null Context from the origin.
        when(origin.getContext()).thenReturn(context);
    }

    /**
     * By default the {@code valid} flag is {@code true}, therefore {@code isValid()}
     * should return {@code true} immediately after construction.
     */
    @Test
    void isValid_returnsTrueByDefault() {
        // Arrange
        String tagName = "someTag";
        PreconditionValidator validator = new PreconditionValidator(origin, seic, tagName, attributes);
        // Act
        boolean result = validator.isValid();
        // Assert
        assertTrue(result, "isValid() should return true when the validator is freshly constructed");
    }

    /**
     * When the internal {@code valid} flag is manually set to {@code false},
     * {@code isValid()} must reflect that change.
     */
    @Test
    void isValid_returnsFalseWhenValidFlagIsSetToFalse() {
        // Arrange
        String tagName = "anotherTag";
        PreconditionValidator validator = new PreconditionValidator(origin, seic, tagName, attributes);
        // Directly manipulate the package‑private field (allowed because the test
        // resides in the same package).
        validator.valid = false;
        // Act
        boolean result = validator.isValid();
        // Assert
        assertFalse(result, "isValid() should return false after the internal flag is set to false");
    }

    /**
     * Demonstrates that calling a validation method does not unintentionally
     * change the result of {@code isValid()} when the validator remains in its
     * default state. The concrete validation methods are not exercised here
     * because their implementations are outside the scope of this unit test.
     */
    @Test
    void isValid_afterCallingValidateMethods_stillReflectsCurrentFlag() {
        // Arrange
        String tagName = "testTag";
        PreconditionValidator validator = new PreconditionValidator(origin, seic, tagName, attributes);
        // The validator starts as valid.
        assertTrue(validator.isValid(), "Precondition should be valid before any validation calls");
        // Act – invoke a few validation methods (they are no‑ops in this test
        // environment because their internal logic is not under test).
        validator.validateRefAttribute();
        validator.validateNameAttribute();
        validator.validateClassAttribute();
        // Assert – the flag should still be true because we never altered it.
        assertTrue(validator.isValid(), "isValid() should still return true after validation methods when no error was recorded");
    }
}
