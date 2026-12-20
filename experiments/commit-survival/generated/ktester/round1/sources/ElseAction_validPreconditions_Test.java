package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ElseAction_validPreconditions_Test {

    @Mock
    SaxEventInterpretationContext interpContext;

    @Mock
    Attributes attributes;

    private ElseAction elseAction;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test method
        elseAction = new ElseAction();
    }

    private static Stream<Arguments> provideAttributeCounts() {
        return Stream.of(// Zero attributes – should be valid
        Arguments.of("Zero attributes - valid preconditions", "else", 0, true), // Any non‑zero attribute count – should be invalid
        Arguments.of("One attribute - invalid preconditions", "else", 1, false), Arguments.of("Two attributes - invalid preconditions", "if", 2, false), // Empty element name with zero attributes – still valid
        Arguments.of("Empty name with zero attributes - valid", "", 0, true));
    }

    @Test
    void validPreconditions_returnsTrue_whenNoAttributes() {
        // given: an Attributes mock that reports zero attributes
        when(attributes.getLength()).thenReturn(0);
        // when: the method under test is invoked
        boolean result = elseAction.validPreconditions(interpContext, "else", attributes);
        // then: the pre‑condition validation should succeed
        assertTrue(result, "validPreconditions should return true when there are no attributes");
    }

    @Test
    void validPreconditions_returnsFalse_whenAttributesPresent() {
        // given: an Attributes mock that reports a non‑zero number of attributes
        when(attributes.getLength()).thenReturn(3);
        // when: the method under test is invoked
        boolean result = elseAction.validPreconditions(interpContext, "else", attributes);
        // then: the pre‑condition validation should fail
        assertFalse(result, "validPreconditions should return false when attributes are present");
    }

    /**
     * Verifies that {@code validPreconditions} returns {@code true}
     * when the supplied {@link Attributes} reports zero attributes,
     * regardless of the element name.
     */
    @ParameterizedTest(name = "[{index}] name=''{1}'', attrs={2} → expected={3}")
    @MethodSource("provideAttributeCounts")
    void validPreconditions_booleanResult(String testName, String elementName, int attributeCount, boolean expectedResult) {
        // arrange
        when(attributes.getLength()).thenReturn(attributeCount);
        // act
        boolean result = elseAction.validPreconditions(interpContext, elementName, attributes);
        // assert
        assertEquals(expectedResult, result, () -> String.format("Expected %s for name='%s' with %d attributes", expectedResult, elementName, attributeCount));
    }

    @Test
    void validPreconditions_throws_NullPointerException_whenAttributesIsNull() {
        // arrange: attributes is null, other parameters are non‑null
        Attributes nullAttributes = null;
        // act & assert
        assertThrows(NullPointerException.class, () -> elseAction.validPreconditions(interpContext, "else", nullAttributes), "Passing a null Attributes should result in NPE");
    }

    @Test
    void validPreconditions_throws_NullPointerException_whenInterpretationContextIsNull() {
        // arrange: interpContext is null
        SaxEventInterpretationContext nullContext = null;
        when(attributes.getLength()).thenReturn(0);
        // act & assert
        assertThrows(NullPointerException.class, () -> elseAction.validPreconditions(nullContext, "else", attributes), "Passing a null SaxEventInterpretationContext should result in NPE");
    }

    @Test
    void validPreconditions_throws_NullPointerException_whenElementNameIsNull() {
        // arrange: element name is null
        String nullName = null;
        when(attributes.getLength()).thenReturn(0);
        // act & assert
        assertThrows(NullPointerException.class, () -> elseAction.validPreconditions(interpContext, nullName, attributes), "Passing a null element name should result in NPE");
    }

    @Test
    void validPreconditions_propagates_exception_fromAttributes_getLength() {
        // arrange: Attributes.getLength() throws IllegalStateException
        when(attributes.getLength()).thenThrow(new IllegalStateException("boom"));
        // act & assert
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> elseAction.validPreconditions(interpContext, "else", attributes), "Exception from Attributes.getLength() must propagate");
        assertEquals("boom", ex.getMessage());
    }
}
