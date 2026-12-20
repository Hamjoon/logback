package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.spi.ContextAware;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class PreconditionValidator_isInvalidAttribute_Test {

    // -----------------------------------------------------------------------
    @Mock
    ContextAware // supplied to the constructor
    mockOrigin;

    @Mock
    SaxEventInterpretationContext // supplied to the constructor
    mockSeic;

    @Mock
    Attributes // supplied to the constructor
    mockAttributes;

    // -----------------------------------------------------------------------
    PreconditionValidator validator;

    /**
     * Holds a single test scenario.
     */
    private static class TestScenario {

        // value passed to isInvalidAttribute
        final String attributeName;

        // value that mockAttributes.getValue(..) should return (null means return null)
        final String attributesReturn;

        // true/false when no exception is expected
        final Boolean expectedResult;

        // non‑null when an exception is expected
        final Class<? extends Throwable> expectedException;

        final String description;

        TestScenario(String attributeName, String attributesReturn, Boolean expectedResult, Class<? extends Throwable> expectedException, String description) {
            this.attributeName = attributeName;
            this.attributesReturn = attributesReturn;
            this.expectedResult = expectedResult;
            this.expectedException = expectedException;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the Mockito annotations (handled automatically by @ExtendWith)
        // Create a fresh instance of the class under test for each test method.
        validator = new PreconditionValidator(mockOrigin, mockSeic, "testTag", mockAttributes);
        // Some test cases will replace this instance with a different one.
        validator = new PreconditionValidator(mockOrigin, mockSeic, "testTag", mockAttributes);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid interaction leakage between tests.
        // MockitoExtension already resets @Mock fields, but we clear the reference
        // to the validator to aid garbage collection.
        validator = null;
        // help GC
        validator = null;
    }

    /**
     * Supplies all scenarios defined in the JSON document.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideScenarios() {
        return Stream.of(// attribute does not exist → getValue returns null
        arguments(new TestScenario("nonExisting", null, true, null, "Attribute name does not exist; getValue returns null, should be invalid")), // empty string value
        arguments(new TestScenario("empty", "", true, null, "Empty string value is invalid")), // only spaces
        arguments(new TestScenario("spaces", "   ", true, null, "Value consisting only of spaces is invalid")), // normal valid value
        arguments(new TestScenario("valid", "someValue", false, null, "Non‑blank value is valid")), // null attribute name (Attributes#getValue(null) returns null)
        arguments(new TestScenario(null, null, true, null, "Null attribute name leads to null value, should be invalid")), // mixed whitespace and characters – valid after trimming
        arguments(new TestScenario("mixed", "  abc  ", false, null, "Value with both whitespace and characters is valid")), // only tab and newline – considered whitespace → invalid
        arguments(new TestScenario("whitespace", "\t\n", true, null, "Tab and newline only are invalid")), // literal string "null" – not a Java null, therefore valid
        arguments(new TestScenario("nullLiteral", "null", false, null, "Literal \"null\" string is valid")), // numeric string – valid
        arguments(new TestScenario("numeric", "0", false, null, "Numeric string is valid")), // attribute name is empty string – getValue("") returns null → invalid
        arguments(new TestScenario("", null, true, null, "Empty attribute name results in null value, invalid")), // attribute name is whitespace only – getValue("   ") returns null → invalid
        arguments(new TestScenario("   ", null, true, null, "Whitespace‑only attribute name results in null value, invalid")), // attributes field itself is null → NullPointerException
        arguments(new TestScenario("any", "ignored", null, NullPointerException.class, "Validator with null Attributes field should throw NPE")));
    }

    @Test
    void whenAttributeValueIsNull_isInvalidAttributeReturnsTrue() {
        // GIVEN
        String attrName = "someAttribute";
        when(mockAttributes.getValue(attrName)).thenReturn(null);
        // WHEN
        boolean result = validator.isInvalidAttribute(attrName);
        // THEN
        assertTrue(result, "Attribute value null should be considered invalid");
        verify(mockAttributes).getValue(attrName);
    }

    @Test
    void whenAttributeValueIsEmptyString_isInvalidAttributeReturnsTrue() {
        // GIVEN
        String attrName = "emptyAttribute";
        when(mockAttributes.getValue(attrName)).thenReturn("");
        // WHEN
        boolean result = validator.isInvalidAttribute(attrName);
        // THEN
        assertTrue(result, "Empty attribute value should be considered invalid");
        verify(mockAttributes).getValue(attrName);
    }

    @Test
    void whenAttributeValueIsAllSpaces_isInvalidAttributeReturnsTrue() {
        // GIVEN
        String attrName = "blankAttribute";
        when(mockAttributes.getValue(attrName)).thenReturn("   \t\n  ");
        // WHEN
        boolean result = validator.isInvalidAttribute(attrName);
        // THEN
        assertTrue(result, "Attribute value containing only whitespace should be considered invalid");
        verify(mockAttributes).getValue(attrName);
    }

    @Test
    void whenAttributeValueIsNonBlank_isInvalidAttributeReturnsFalse() {
        // GIVEN
        String attrName = "validAttribute";
        when(mockAttributes.getValue(attrName)).thenReturn("someValue");
        // WHEN
        boolean result = validator.isInvalidAttribute(attrName);
        // THEN
        assertFalse(result, "Non‑blank attribute value should be considered valid");
        verify(mockAttributes).getValue(attrName);
    }

    // -----------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("provideScenarios")
    void testIsInvalidAttribute(TestScenario scenario) {
        // -------------------------------------------------------------------
        // Arrange
        // -------------------------------------------------------------------
        // For the special case where we want the validator's `attributes`
        // field to be null we must create a new instance that receives `null`.
        if (scenario.expectedException != null && scenario.expectedException == NullPointerException.class) {
            validator = new PreconditionValidator(mockOrigin, mockSeic, "testTag", null);
        } else {
            // Normal case – configure the mock to return the desired value.
            when(mockAttributes.getValue(scenario.attributeName)).thenReturn(scenario.attributesReturn);
        }
        // -------------------------------------------------------------------
        // Act & Assert
        // -------------------------------------------------------------------
        if (scenario.expectedException != null) {
            // Expect an exception (currently only NullPointerException is relevant)
            assertThrows(scenario.expectedException, () -> validator.isInvalidAttribute(scenario.attributeName), scenario.description);
        } else {
            boolean result = validator.isInvalidAttribute(scenario.attributeName);
            assertEquals(scenario.expectedResult, result, scenario.description);
            // Verify that the mock was consulted exactly once with the given name.
            verify(mockAttributes, times(1)).getValue(scenario.attributeName);
            // Reset interactions for the next iteration (MockitoExtension does it automatically,
            // but we keep the verification scoped to this test case).
            reset(mockAttributes);
        }
    }
}
