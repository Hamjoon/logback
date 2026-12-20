package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_getLocationSuffix_Test {

    // ----- Mocks ------------------------------------------------------------
    @Mock
    ContextAware // the origin passed to the constructor
    origin;

    @Mock
    SaxEventInterpretationContext // interpretation context used by Action.getLineNumber
    seic;

    @Mock
    Attributes // not used by getLocationSuffix, but required by ctor
    attributes;

    @Mock
    Context // returned by origin.getContext()
    context;

    // ----- Object under test ------------------------------------------------
    PreconditionValidator validator;

    @BeforeEach
    void setupBeforeEach() {
        // Configure the origin to return a (mocked) Context – required by the
        // ContextAwareBase constructor.
        when(origin.getContext()).thenReturn(context);
        // Create the validator with a known tag name.
        validator = new PreconditionValidator(origin, seic, "myTag", attributes);
    }

    // -----------------------------------------------------------------------
    @Test
    void getLocationSuffix_returnsExpectedMessage() {
        // Arrange: mock the static method Action.getLineNumber to return a deterministic line number.
        try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(seic)).thenReturn(42);
            // Act
            String actual = validator.getLocationSuffix();
            // Assert
            String expected = "See element [myTag] near line 42";
            assertEquals(expected, actual, "The location suffix should contain the tag name and the mocked line number.");
        }
    }

    /**
     * Exception case – when the internal {@code SaxEventInterpretationContext}
     * (field {@code seic}) is {@code null}, the call to
     * {@code Action.getLineNumber(null)} should propagate a {@link NullPointerException}.
     *
     * <p>
     * The field is package‑private, but we use reflection to simulate the
     * situation where the validator was constructed with a {@code null}
     * context, keeping the test robust against future visibility changes.
     * </p>
     */
    @Test
    void test_getLocationSuffix_exceptions() throws Exception {
        // Use reflection to set the internal 'seic' field to null.
        Field seicField = PreconditionValidator.class.getDeclaredField("seic");
        seicField.setAccessible(true);
        seicField.set(validator, null);
        // Mock the static Action method to throw NPE when called with a null argument.
        try (MockedStatic<Action> mockedAction = mockStatic(Action.class)) {
            mockedAction.when(() -> Action.getLineNumber(null)).thenThrow(new NullPointerException("seic is null"));
            // Act & Assert: the validator should propagate the NullPointerException.
            assertThrows(NullPointerException.class, validator::getLocationSuffix, "Calling getLocationSuffix with a null SaxEventInterpretationContext should throw NullPointerException.");
        }
    }
}
