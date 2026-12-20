package ch.qos.logback.core.joran.conditional;

import ch.qos.logback.core.joran.action.PreconditionValidator;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedConstruction;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import java.util.function.Function;
import java.util.function.Supplier;

@ExtendWith(MockitoExtension.class)
class IfAction_validPreconditions_Test {

    private IfAction ifAction;

    private SaxEventInterpretationContext interpContext;

    private Attributes attributes;

    /* --------------------------------------------------------------------- *
     *  Helper types used by the parameterised test
     * --------------------------------------------------------------------- */
    private sealed interface ExpectedResult permits ExpectedBoolean, ExpectedException {
    }

    private static final class ExpectedBoolean implements ExpectedResult {

        private final boolean value;

        ExpectedBoolean(boolean value) {
            this.value = value;
        }

        boolean value() {
            return value;
        }
    }

    private static final class ExpectedException implements ExpectedResult {

        private final Class<? extends Throwable> type;

        ExpectedException(Class<? extends Throwable> type) {
            this.type = type;
        }

        Class<? extends Throwable> type() {
            return type;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        ifAction = new IfAction();
        interpContext = mock(SaxEventInterpretationContext.class);
        attributes = mock(Attributes.class);
    }

    /**
     * --------------------------------------------------------------------- *
     *  Test data provider
     *  ---------------------------------------------------------------------
     */
//     static Stream<TestCase> provideTestCases() {
//         // Helper factories for attribute mocks
//         Function<String, Attributes> attrsWithCondition = (String value) -> {
//             Attributes a = mock(Attributes.class);
//             when(a.getLength()).thenReturn(1);
//             when(a.getLocalName(0)).thenReturn(IfAction.CONDITION_ATTRIBUTE);
//             when(a.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn(value);
//             return a;
//         };
//         Supplier<Attributes> attrsWithoutCondition = () -> {
//             Attributes a = mock(Attributes.class);
//             when(a.getLength()).thenReturn(0);
//             return a;
//         };
//         Function<String, Attributes> attrsThrowOnGetValue = (String attr) -> {
//             Attributes a = mock(Attributes.class);
//             when(a.getLength()).thenReturn(1);
//             when(a.getLocalName(0)).thenReturn(attr);
//             when(a.getValue(attr)).thenThrow(new RuntimeException("boom on getValue"));
//             return a;
//         };
//         Supplier<Attributes> attrsThrowOnGetLength = () -> {
//             Attributes a = mock(Attributes.class);
//             when(a.getLength()).thenThrow(new RuntimeException("boom on getLength"));
//             return a;
//         };
//         Supplier<Attributes> attrsThrowOnGetLocalName = () -> {
//             Attributes a = mock(Attributes.class);
//             when(a.getLength()).thenReturn(1);
//             when(a.getLocalName(0)).thenThrow(new RuntimeException("boom on getLocalName"));
//             return a;
//         };
//         Function<String, Attributes> attrsMalformedCondition = (String value) -> attrsWithCondition.apply(value);
//         SaxEventInterpretationContext mockContext = mock(SaxEventInterpretationContext.class);
//         SaxEventInterpretationContext nullContext = null;
//         return Stream.of(// 1 – condition present & non‑empty → true
//         new TestCase("Condition attribute is present and non‑empty; validator succeeds", mockContext, "if", attrsWithCondition.apply("${HOSTNAME} == 'prod'"), new ExpectedBoolean(true)), // 2 – missing condition → false
//         new TestCase("Condition attribute missing → validator reports invalid", mockContext, "if", attrsWithoutCondition.get(), new ExpectedBoolean(false)), // 3 – empty string condition → false
//         new TestCase("Condition attribute empty string → invalid", mockContext, "if", attrsWithCondition.apply(""), new ExpectedBoolean(false)), // 4 – whitespace only condition → false
//         new TestCase("Condition attribute whitespace only → invalid", mockContext, "if", attrsWithCondition.apply("   "), new ExpectedBoolean(false)), // 5 – attributes null → NPE
//         new TestCase("Attributes argument null → NPE", mockContext, "if", null, new ExpectedException(NullPointerException.class)), // 6 – interpContext null → NPE
//         new TestCase("interpContext null → NPE", nullContext, "if", attrsWithCondition.apply("true"), new ExpectedException(NullPointerException.class)), // 7 – name null → NPE
//         new TestCase("Element name null → NPE", mockContext, null, attrsWithCondition.apply("true"), new ExpectedException(NullPointerException.class)), // 8 – runtime exception from context → RuntimeException
//         new TestCase("Context throws RuntimeException during validator work", mock(SaxEventInterpretationContext.class, invocation -> {
//             throw new RuntimeException("context failure");
//         }), "if", attrsWithCondition.apply("true"), new ExpectedException(RuntimeException.class)), // 9 – empty name string, valid condition → true
//         new TestCase("Empty element name, valid condition → true", mockContext, "", attrsWithCondition.apply("true"), new ExpectedBoolean(true)), //10 – name whitespace, valid condition → true
//         new TestCase("Whitespace element name, valid condition → true", mockContext, "   ", attrsWithCondition.apply("${HOSTNAME} == 'prod'"), new ExpectedBoolean(true)), //11 – extra unrelated attributes → true
//         new TestCase("Condition attribute plus extra attributes → true", mockContext, "if", mock(Attributes.class, inv -> {
//             Attributes a = (Attributes) inv.getMock();
//             when(a.getLength()).thenReturn(2);
//             when(a.getLocalName(0)).thenReturn(IfAction.CONDITION_ATTRIBUTE);
//             when(a.getValue(IfAction.CONDITION_ATTRIBUTE)).thenReturn("${HOSTNAME} == 'prod'");
//             when(a.getLocalName(1)).thenReturn("type");
//             when(a.getValue("type")).thenReturn("conditional");
//             return a;
//         }), new ExpectedBoolean(true)), //12 – condition attribute null value → false
//         new TestCase("Condition attribute value null → invalid", mockContext, "if", attrsWithCondition.apply(null), new ExpectedBoolean(false)), //13 – attribute throws on getValue → RuntimeException
//         new TestCase("Attributes throws RuntimeException on getValue", mockContext, "if", attrsThrowOnGetValue.apply(IfAction.CONDITION_ATTRIBUTE), new ExpectedException(RuntimeException.class)), //14 – condition with surrounding whitespace → true
//         new TestCase("Condition value with leading/trailing whitespace → true", mockContext, "if", attrsWithCondition.apply("   ${HOSTNAME} == 'prod'   "), new ExpectedBoolean(true)), //15 – element name not \"if\" (e.g., \"else\") → true
//         new TestCase("Element name \"else\" with valid condition → true", mockContext, "else", attrsWithCondition.apply("true"), new ExpectedBoolean(true)), //16 – attribute throws on getLength → RuntimeException
//         new TestCase("Attributes throws RuntimeException on getLength", mockContext, "if", attrsThrowOnGetLength.get(), new ExpectedException(RuntimeException.class)), //17 – attribute throws on getLocalName → RuntimeException
//         new TestCase("Attributes throws RuntimeException on getLocalName", mockContext, "if", attrsThrowOnGetLocalName.get(), new ExpectedException(RuntimeException.class)), //18 – malformed condition expression → IllegalArgumentException
//         new TestCase("Malformed condition expression → IllegalArgumentException", mockContext, "if", attrsMalformedCondition.apply("${HOSTNAME =="), new ExpectedException(IllegalArgumentException.class)));
//     }

    @Test
    @DisplayName("validPreconditions returns true when PreconditionValidator reports valid")
    void validPreconditions_whenValidatorIsValid_returnsTrue() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(true);
        })) {
            boolean result = ifAction.validPreconditions(interpContext, "if", attributes);
            assertTrue(result, "validPreconditions should return true when the validator is valid");
            PreconditionValidator createdValidator = mocked.constructed().get(0);
            verify(createdValidator).validateGivenAttribute(IfAction.CONDITION_ATTRIBUTE);
        }
    }

    @Test
    @DisplayName("validPreconditions returns false when PreconditionValidator reports invalid")
    void validPreconditions_whenValidatorIsInvalid_returnsFalse() {
        try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
            when(mock.isValid()).thenReturn(false);
        })) {
            boolean result = ifAction.validPreconditions(interpContext, "if", attributes);
            assertFalse(result, "validPreconditions should return false when the validator is invalid");
            PreconditionValidator createdValidator = mocked.constructed().get(0);
            verify(createdValidator).validateGivenAttribute(IfAction.CONDITION_ATTRIBUTE);
        }
    }

    /**
     * --------------------------------------------------------------------- *
     *  Parameterized test that drives all scenarios
     *  ---------------------------------------------------------------------
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideTestCases")
//     void validPreconditions_variousScenarios(TestCase tc) {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, ctx) -> {
//             // Extract the attributes argument passed to the constructor
//             Attributes attrs = (Attributes) ctx.arguments().get(3);
//             // Simulate NPEs that would be thrown before validator usage
//             if (tc.interpContext() == null || tc.name() == null || attrs == null) {
//                 throw new NullPointerException("simulated NPE in PreconditionValidator ctor");
//             }
//             // Configure behaviour based on expected outcome
//             if (tc.expected() instanceof ExpectedException ee) {
//                 Class<? extends Throwable> exType = ee.type();
//                 if (exType == IllegalArgumentException.class) {
//                     doThrow(new IllegalArgumentException("malformed condition")).when(mock).validateGivenAttribute(IfAction.CONDITION_ATTRIBUTE);
//                 } else if (exType == RuntimeException.class && tc.description().contains("getValue")) {
//                     // attribute mock already throws on getValue – no extra stubbing needed
//                 } else if (exType == RuntimeException.class && tc.description().contains("getLength")) {
//                     // attribute mock already throws on getLength
//                 } else if (exType == RuntimeException.class && tc.description().contains("getLocalName")) {
//                     // attribute mock already throws on getLocalName
//                 } else if (exType == RuntimeException.class && tc.description().contains("context throws")) {
//                     // context mock throws – nothing to do
//                 } else {
//                     doThrow(new RuntimeException("simulated validator failure")).when(mock).validateGivenAttribute(anyString());
//                 }
//             }
//             // Normal boolean result
//             boolean isValid = false;
//             if (tc.expected() instanceof ExpectedBoolean eb) {
//                 isValid = eb.value();
//             }
//             when(mock.isValid()).thenReturn(isValid);
//         })) {
//             if (tc.expected() instanceof ExpectedBoolean eb) {
//                 boolean result = ifAction.validPreconditions(tc.interpContext(), tc.name(), tc.attributes());
//                 assertEquals(eb.value(), result, "Unexpected boolean result for case: " + tc.description());
//                 PreconditionValidator created = mocked.constructed().get(0);
//                 verify(created).validateGivenAttribute(IfAction.CONDITION_ATTRIBUTE);
//             } else if (tc.expected() instanceof ExpectedException ee) {
//                 Class<? extends Throwable> expectedType = ee.type();
//                 Throwable thrown = assertThrows(expectedType, () -> ifAction.validPreconditions(tc.interpContext(), tc.name(), tc.attributes()), "Expected exception for case: " + tc.description());
//                 assertNotNull(thrown.getMessage());
//             }
//         } catch (Throwable ctorEx) {
//             // Constructor threw an exception (e.g., simulated NPE)
//             if (tc.expected() instanceof ExpectedException ee) {
//                 assertEquals(ee.type(), ctorEx.getClass(), "Constructor threw unexpected exception type for case: " + tc.description());
//             } else {
//                 fail("Unexpected exception during test setup: " + ctorEx);
//             }
//         }
//     }
}