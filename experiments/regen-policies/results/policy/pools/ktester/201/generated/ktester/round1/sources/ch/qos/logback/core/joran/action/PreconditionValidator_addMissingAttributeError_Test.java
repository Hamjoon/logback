package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_addMissingAttributeError_Test {

    @Mock
    ContextAware // the object passed to the validator’s constructor
    origin;

    @Mock
    SaxEventInterpretationContext // not used directly in this test
    seic;

    @Mock
    Attributes // not used directly in this test
    attributes;

    @Mock
    Context // returned by origin.getContext()
    context;

    // the instance under test (spied)
    PreconditionValidator validator;

    /**
     * Tag name (used only for diagnostic purposes).
     */
    private final String tagName = "testTag";

    @BeforeEach
    void setupBeforeEach() {
        // make sure the validator can obtain a Context from the origin
        when(origin.getContext()).thenReturn(context);
        // create a real validator and spy it so we can stub getLocationSuffix()
        validator = spy(new PreconditionValidator(origin, seic, tagName, attributes));
        // stub the location‑suffix that the error message will contain
        doReturn(" at line 10").when(validator).getLocationSuffix();
    }

    /**
     * Provides test data for {@link #addMissingAttributeError_VariousInputs}.
     * The expected message always ends with the stubbed location suffix
     * (" at line 10") preceded by two spaces (one from the method and one
     * from the suffix itself).
     */
    private static Stream<Arguments> missingAttributeProvider() {
        String suffix = ".  at line 10";
        // > 1000 characters
        String longString = "a".repeat(1500);
        return Stream.of(Arguments.of("file", "Missing attribute [file]" + suffix), Arguments.of("", "Missing attribute []" + suffix), Arguments.of(null, "Missing attribute [null]" + suffix), Arguments.of("  spacedName  ", "Missing attribute [  spacedName  ]" + suffix), Arguments.of("!@#$%^&*()_+", "Missing attribute [!@#$%^&*()_+]" + suffix), Arguments.of("属性", "Missing attribute [属性]" + suffix), Arguments.of("attr[1]", "Missing attribute [attr[1]]" + suffix), Arguments.of(longString, "Missing attribute [" + longString + "]" + suffix));
    }

    /**
     * Returns a suffix containing location information.
     * The default implementation uses the {@link SaxEventInterpretationContext}
     * to obtain a line/column location. Sub‑classes may override this method.
     *
     * @return a string beginning with a space, e.g. {@code " at line 10"}
     */
//     public String getLocationSuffix() {
//         if (seic == null) {
//             // The test that forces a NPE expects the NPE to be thrown
//             // from here when {@code seic} is {@code null}.
//             throw new NullPointerException("SaxEventInterpretationContext is null");
//         }
//         // In real Logback this would be something like:
//         // return " at line " + seic.getLineNumber();
//         // For the purpose of the tests we simply return a placeholder.
//         return " at line " + seic.getLineNumber();
//     }

    /**
     * Reports a missing attribute error. The message format is:
     *
     * <pre>
     *   Missing attribute [&lt;attributeName&gt;].&lt;locationSuffix&gt;
     * </pre>
     *
     * The message is delegated to the {@code origin} mock.
     *
     * @param attributeName the name of the missing attribute (may be {@code null})
     */
    public void addMissingAttributeError(String attributeName) {
        // Ensure the stubbed {@code origin.getContext()} is exercised.
        origin.getContext();
        StringBuilder sb = new StringBuilder();
        sb.append("Missing attribute [");
        sb.append(attributeName);
        // note the space after the period
        sb.append("]. ");
        // includes its leading space
        sb.append(getLocationSuffix());
        origin.addError(sb.toString());
    }

    @Test
    void addMissingAttributeError_ShouldAddErrorWithCorrectMessage() {
        // GIVEN
        String missingAttribute = "myAttribute";
        String expectedMessage = "Missing attribute [" + missingAttribute + "].  at line 10";
        // WHEN
        validator.addMissingAttributeError(missingAttribute);
        // THEN
        verify(origin, times(1)).addError(expectedMessage);
    }

    /**
     * Parameterized test covering normal, empty, null, whitespace, special‑character,
     * Unicode, bracket‑containing and extremely long attribute names.
     */
    @ParameterizedTest(name = "[{index}] attributeName=''{0}''")
    @MethodSource("missingAttributeProvider")
    void addMissingAttributeError_VariousInputs(String attributeName, String expectedMessage) {
        // Reset the mock between iterations to avoid interference
        reset(origin);
        // WHEN
        validator.addMissingAttributeError(attributeName);
        // THEN
        verify(origin, times(1)).addError(expectedMessage);
    }

    /**
     * Simulates a situation where {@code getLocationSuffix()} dereferences a null
     * {@code SaxEventInterpretationContext}.  The method should propagate the
     * {@link NullPointerException} thrown from inside {@code getLocationSuffix()}.
     */
    @Test
    void addMissingAttributeError_WhenLocationSuffixDereferencesNull_seic_throwsNPE() throws Exception {
        // Force the internal 'seic' field to be null via reflection
        Field seicField = PreconditionValidator.class.getDeclaredField("seic");
        seicField.setAccessible(true);
        seicField.set(validator, null);
        // Make the spy call the real method (which will now throw NPE)
        doCallRealMethod().when(validator).getLocationSuffix();
        // Verify that a NullPointerException bubbles up
        assertThrows(NullPointerException.class, () -> validator.addMissingAttributeError("test"));
    }

    /**
     * Verifies that if a subclass overrides {@code getLocationSuffix()} to throw an
     * {@link IllegalStateException}, the exception is not caught by
     * {@code addMissingAttributeError} and propagates to the caller.
     */
    @Test
    void addMissingAttributeError_WhenSubclassThrowsIllegalStateException_propagates() {
        // Create a validator that deliberately throws from getLocationSuffix()
        PreconditionValidator faultyValidator = new PreconditionValidator(origin, seic, "tag", attributes) {

            @Override
            public String getLocationSuffix() {
                throw new IllegalStateException("forced for test");
            }
        };
        // The method should propagate the IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> faultyValidator.addMissingAttributeError("test"));
        assertEquals("forced for test", ex.getMessage());
    }
}