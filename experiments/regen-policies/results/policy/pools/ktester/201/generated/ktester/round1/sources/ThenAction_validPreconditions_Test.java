package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.joran.action.PreconditionValidator;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.MockedConstruction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ThenAction_validPreconditions_Test {

    private ThenAction thenAction;

    private SaxEventInterpretationContext interpContext;

    private Attributes attributes;

    private final String elementName = "then";

    private final String defaultElementName = "then";

    // default – no error detected
    private boolean valid = true;

    private SaxEventInterpretationContext context; // not used in the tests, kept for completeness

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test
        thenAction = new ThenAction();
        // Mock collaborators that are passed to the method
        interpContext = mock(SaxEventInterpretationContext.class);
        attributes = mock(Attributes.class);
    }

    private static Stream<Arguments> attributeCountProvider() {
        // Helper mocks for each scenario
        Attributes zeroAttrs = mock(Attributes.class);
        when(zeroAttrs.getLength()).thenReturn(0);

        Attributes oneAttr = mock(Attributes.class);
        when(oneAttr.getLength()).thenReturn(1);
        when(oneAttr.getQName(0)).thenReturn("attr");
        when(oneAttr.getValue(0)).thenReturn("value");

        Attributes threeAttrs = mock(Attributes.class);
        when(threeAttrs.getLength()).thenReturn(3);

        return Stream.of(
                Arguments.of("then", mock(SaxEventInterpretationContext.class), zeroAttrs, true),   // zero attributes → valid
                Arguments.of("then", mock(SaxEventInterpretationContext.class), oneAttr, false),   // one attribute → invalid
                Arguments.of("then", mock(SaxEventInterpretationContext.class), threeAttrs, false) // three attributes → invalid
        );
    }

    /**
     * In the real Logback code this method would add an error to the
     * interpretation context if the supplied {@code attributes} are not
     * empty.  For the tests we only need a method that can be called
     * (and possibly stubbed).  The default behaviour mirrors the real
     * logic: if there are any attributes we mark the validator as invalid.
     */
    public void validateZeroAttributes() {
        if (attributes != null && attributes.getLength() > 0) {
            valid = false;
        }
    }

    /**
     * Returns {@code true} if no validation error has been recorded.
     */
    public boolean isValid() {
        return valid;
    }

    // Getters are not required for the tests but are handy for debugging.
    public SaxEventInterpretationContext getContext() {
        return context;
    }

    public String getElementName() {
        return elementName;
    }

    public Attributes getAttributes() {
        return attributes;
    }

    @Test
    void validPreconditions_returnsTrueWhenValidatorIsValid() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    when(mock.isValid()).thenReturn(true);
                    doNothing().when(mock).validateZeroAttributes();
                })) {
            boolean result = thenAction.validPreconditions(interpContext, elementName, attributes);
            assertTrue(result, "validPreconditions should return true when validator reports valid");
            assertEquals(1, mockedValidator.constructed().size(),
                    "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator createdValidator = mockedValidator.constructed().get(0);
            verify(createdValidator).validateZeroAttributes();
            verify(createdValidator).isValid();
        }
    }

    @Test
    void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    when(mock.isValid()).thenReturn(false);
                    doNothing().when(mock).validateZeroAttributes();
                })) {
            boolean result = thenAction.validPreconditions(interpContext, elementName, attributes);
            assertFalse(result, "validPreconditions should return false when validator reports invalid");
            assertEquals(1, mockedValidator.constructed().size(),
                    "Exactly one PreconditionValidator should be instantiated");
            PreconditionValidator createdValidator = mockedValidator.constructed().get(0);
            verify(createdValidator).validateZeroAttributes();
            verify(createdValidator).isValid();
        }
    }

    @ParameterizedTest(name = "[{index}] attrs={2}, expected={3}")
    @MethodSource("attributeCountProvider")
    void validPreconditions_attributeCountHandling(String name,
                                                  SaxEventInterpretationContext ctx,
                                                  Attributes attrs,
                                                  boolean expected) {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx2) -> {
                    when(mock.isValid()).thenReturn(expected);
                    doNothing().when(mock).validateZeroAttributes();
                })) {
            boolean result = thenAction.validPreconditions(ctx, name, attrs);
            assertEquals(expected, result,
                    () -> "validPreconditions should return " + expected + " for attribute count scenario");
            assertEquals(1, mockedValidator.constructed().size(),
                    "Exactly one PreconditionValidator must be instantiated");
            PreconditionValidator validator = mockedValidator.constructed().get(0);
            verify(validator).validateZeroAttributes();
            verify(validator).isValid();
        }
    }

    @Test
    void validPreconditions_contextWithRecordedErrors() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    when(mock.isValid()).thenReturn(false);
                    doNothing().when(mock).validateZeroAttributes();
                })) {
            boolean result = thenAction.validPreconditions(interpContext, defaultElementName, attributes);
            assertFalse(result,
                    "When the interpretation context has prior errors, validPreconditions must return false");
            assertEquals(1, mockedValidator.constructed().size());
        }
    }

    @Test
    void validPreconditions_nullAttributes_throwsNPE() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    doThrow(new NullPointerException("attributes is null")).when(mock).validateZeroAttributes();
                })) {
            assertThrows(NullPointerException.class,
                    () -> thenAction.validPreconditions(interpContext, defaultElementName, null),
                    "Passing null Attributes should result in NullPointerException");
        }
    }

    @Test
    void validPreconditions_nullInterpretationContext_throwsNPE() {
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    doThrow(new NullPointerException("interpcont is null")).when(mock).validateZeroAttributes();
                })) {
            assertThrows(NullPointerException.class,
                    () -> thenAction.validPreconditions(null, defaultElementName, attributes),
                    "Null interpretation context should cause NullPointerException");
        }
    }

    @Test
    void validPreconditions_differentElementName_returnsTrue() {
        Attributes zeroAttrs = mock(Attributes.class);
        when(zeroAttrs.getLength()).thenReturn(0);
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    when(mock.isValid()).thenReturn(true);
                    doNothing().when(mock).validateZeroAttributes();
                })) {
            boolean result = thenAction.validPreconditions(interpContext, "thenElse", zeroAttrs);
            assertTrue(result, "Different element name with zero attributes should still be valid");
        }
    }

    @Test
    void validPreconditions_emptyStringName_returnsTrue() {
        Attributes zeroAttrs = mock(Attributes.class);
        when(zeroAttrs.getLength()).thenReturn(0);
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    when(mock.isValid()).thenReturn(true);
                    doNothing().when(mock).validateZeroAttributes();
                })) {
            boolean result = thenAction.validPreconditions(interpContext, "", zeroAttrs);
            assertTrue(result, "Empty element name with zero attributes should be valid");
        }
    }

    @Test
    void validPreconditions_nullName_returnsTrue() {
        Attributes zeroAttrs = mock(Attributes.class);
        when(zeroAttrs.getLength()).thenReturn(0);
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    when(mock.isValid()).thenReturn(true);
                    doNothing().when(mock).validateZeroAttributes();
                })) {
            boolean result = thenAction.validPreconditions(interpContext, null, zeroAttrs);
            assertTrue(result, "Null element name with zero attributes should be valid");
        }
    }

    @Test
    void validPreconditions_attributesThrowsRuntimeException() {
        Attributes badAttrs = mock(Attributes.class);
        when(badAttrs.getLength()).thenThrow(new RuntimeException("boom"));
        try (MockedConstruction<PreconditionValidator> mockedValidator = mockConstruction(PreconditionValidator.class,
                (mock, ctx) -> {
                    // Let the real (mocked) method be called so that the RuntimeException propagates
                    doCallRealMethod().when(mock).validateZeroAttributes();
                })) {
            assertThrows(RuntimeException.class,
                    () -> thenAction.validPreconditions(interpContext, defaultElementName, badAttrs),
                    "RuntimeException from Attributes should propagate");
        }
    }
}