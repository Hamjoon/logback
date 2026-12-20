package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DefinePropertyAction_validPreconditions_Test {

    private DefinePropertyAction definePropertyAction;

    private SaxEventInterpretationContext icMock;

    private Attributes attributesMock;

    /**
     * Simple data holder used by the parameterised test.
     */
    static class TestCase {

        // fields are package‑private so the test code can access them directly
        final String group;

        final String icValue;

        final String nameValue;

        final String attributesDesc;

        final Object expected;

        TestCase(String group, String icValue, String nameValue, String attributesDesc, Object expected) {
            this.group = group;
            this.icValue = icValue;
            this.nameValue = nameValue;
            this.attributesDesc = attributesDesc;
            this.expected = expected;
        }

        /**
         * Helper used in the test to obtain the group name.
         */
        String group() {
            return group;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        definePropertyAction = new DefinePropertyAction();
        // Mock the contextual objects passed to the method
        icMock = mock(SaxEventInterpretationContext.class);
        attributesMock = mock(Attributes.class);
    }

    /**
     * Supplies all test cases described in the JSON specification.
     */
    private static Stream<TestCase> testCasesProvider() {
        return Stream.of(// All required attributes present and valid → true
        new TestCase("validPreconditions_AllValid", "mockInterpretationContext", "define", "Attributes{class=\"java.lang.String\", name=\"myProp\"}", true), // Missing class attribute → false
        new TestCase("validPreconditions_MissingClassAttribute", "mockInterpretationContext", "define", "Attributes{name=\"myProp\"}", false), // Missing name attribute → false
        new TestCase("validPreconditions_MissingNameAttribute", "mockInterpretationContext", "define", "Attributes{class=\"java.lang.String\"}", false), // Empty class attribute → false
        new TestCase("validPreconditions_EmptyClassAttribute", "mockInterpretationContext", "define", "Attributes{class=\"\", name=\"myProp\"}", false), // Empty name attribute → false
        new TestCase("validPreconditions_EmptyNameAttribute", "mockInterpretationContext", "define", "Attributes{class=\"java.lang.String\", name=\"\"}", false), // Invalid (non‑loadable) class attribute → false
        new TestCase("validPreconditions_InvalidClassAttribute", "mockInterpretationContext", "define", "Attributes{class=\"non.existent.Class\", name=\"myProp\"}", false), // Null attributes argument → NullPointerException
        new TestCase("validPreconditions_NullAttributes", "mockInterpretationContext", "define", null, NullPointerException.class), // Null interpretation context → NullPointerException
        new TestCase("validPreconditions_NullInterpretationContext", null, "define", "Attributes{class=\"java.lang.String\", name=\"myProp\"}", NullPointerException.class), // Null element name (not used by validator) → true
        new TestCase("validPreconditions_NullElementName", "mockInterpretationContext", null, "Attributes{class=\"java.lang.String\", name=\"myProp\"}", true), // Attributes implementation throws RuntimeException → RuntimeException
        new TestCase("unnamed", "mockInterpretationContext", "define", "AttributesThrowingRuntimeException", RuntimeException.class));
    }

    /**
     * When {@link PreconditionValidator#isValid()} returns {@code true},
     * {@code validPreconditions} should also return {@code true}.
     */
    @Test
    void validPreconditions_returnsTrueWhenValidatorValid() {
        // GIVEN – mock the construction of PreconditionValidator and stub its behaviour
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            // Stub the validator's attribute‑checking methods – they are not void,
            // so we simply make them return a harmless value (null).
            when(mock.validateClassAttribute()).thenReturn(null);
            when(mock.validateNameAttribute()).thenReturn(null);
            // Stub the result of isValid()
            when(mock.isValid()).thenReturn(true);
        })) {
            // WHEN
            boolean result = definePropertyAction.validPreconditions(icMock, "someName", attributesMock);
            // THEN
            assertTrue(result, "validPreconditions should return true when validator reports valid");
            // Verify that a PreconditionValidator was indeed created with the expected arguments
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
            PreconditionValidator createdValidator = mocked.constructed().get(0);
            verify(createdValidator).validateClassAttribute();
            verify(createdValidator).validateNameAttribute();
            verify(createdValidator).isValid();
        }
    }

    /**
     * When {@link PreconditionValidator#isValid()} returns {@code false},
     * {@code validPreconditions} should also return {@code false}.
     */
    @Test
    void validPreconditions_returnsFalseWhenValidatorInvalid() {
        // GIVEN – mock the construction of PreconditionValidator and make it report invalid
        try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
            when(mock.validateClassAttribute()).thenReturn(null);
            when(mock.validateNameAttribute()).thenReturn(null);
            when(mock.isValid()).thenReturn(false);
        })) {
            // WHEN
            boolean result = definePropertyAction.validPreconditions(icMock, "anotherName", attributesMock);
            // THEN
            assertFalse(result, "validPreconditions should return false when validator reports invalid");
            // Verify construction and interaction
            assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed");
            PreconditionValidator createdValidator = mocked.constructed().get(0);
            verify(createdValidator).validateClassAttribute();
            verify(createdValidator).validateNameAttribute();
            verify(createdValidator).isValid();
        }
    }

    /**
     * Executes each scenario defined in {@link #testCasesProvider()}.
     *
     * <p>For the majority of cases we mock {@link PreconditionValidator} and
     * program its {@code isValid()} result (or an exception) according to the
     * expected outcome.  For the two {@code null} argument cases we let the
     * real constructor run and simply assert that a {@link NullPointerException}
     * is thrown.</p>
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("testCasesProvider")
//     void validPreconditions_variousScenarios(TestCase tc) {
//         // -----------------------------------------------------------------
//         // Prepare the arguments according to the test case description
//         // -----------------------------------------------------------------
//         SaxEventInterpretationContext ic = "mockInterpretationContext".equals(tc.icValue) ? icMock : null;
//         // may be null
//         String elementName = tc.nameValue;
//         Attributes attrs = null;
//         // Build a suitable Attributes mock when required
//         if (tc.attributesDesc != null) {
//             attrs = mock(Attributes.class);
//             // The content of the description is not needed because we control
//             // the validator directly; we only need a non‑null mock.
//         }
//         // -----------------------------------------------------------------
//         // Determine expected behaviour and set up the validator mock accordingly
//         // -----------------------------------------------------------------
//         if (tc.expected instanceof Class<?>) {
//             // Expected an exception – we do NOT mock the validator; the NPE
//             // (or RuntimeException) is expected to be thrown by the method
//             // itself (or by the validator's void method).
//             @SuppressWarnings("unchecked")
//             Class<? extends Throwable> expectedException = (Class<? extends Throwable>) tc.expected;
//             assertThrows(expectedException, () -> definePropertyAction.validPreconditions(ic, elementName, attrs));
//             return;
//         }
//         // For boolean expectations we mock PreconditionValidator
//         boolean expectedResult = (Boolean) tc.expected;
//         try (MockedConstruction<PreconditionValidator> mocked = Mockito.mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             // Stub the validator's attribute‑checking methods.
//             if ("unnamed".equals(tc.group())) {
//                 // Simulate a runtime failure coming from the validator.
//                 when(mock.validateClassAttribute()).thenThrow(new RuntimeException("Attributes failure"));
//                 // The name validation is not relevant for this case.
//                 when(mock.validateNameAttribute()).thenReturn(null);
//             } else {
//                 when(mock.validateClassAttribute()).thenReturn(null);
//                 when(mock.validateNameAttribute()).thenReturn(null);
//             }
//             when(mock.isValid()).thenReturn(expectedResult);
//         })) {
//             boolean actual = definePropertyAction.validPreconditions(ic, elementName, attrs);
//             assertEquals(expectedResult, actual, () -> "Group " + tc.group() + " should return " + expectedResult);
//             // Verify that exactly one validator was created and its methods were called.
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be constructed for group " + tc.group());
//             PreconditionValidator validator = mocked.constructed().get(0);
//             verify(validator).validateClassAttribute();
//             verify(validator).validateNameAttribute();
//             verify(validator).isValid();
//         }
//     }
}