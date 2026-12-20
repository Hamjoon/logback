package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.util.VariableSubstitutionsHelper;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.ContextBase;
import static org.mockito.ArgumentMatchers.argThat;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_subst_Test {

    private Context context;

    // real instance
    private ModelInterpretationContext mic;

    // spy to verify addInfo calls
    private ModelInterpretationContext micSpy;

    // mock injected via reflection
    private VariableSubstitutionsHelper helperMock;

    @BeforeEach
    void setupBeforeEach() {
        // Use ContextBase – a concrete implementation of ch.qos.logback.core.Context
        context = new ContextBase();
        // Create the object under test
        mic = new ModelInterpretationContext(context);
        // --------------------------------------------------------------------
        // Inject a mock VariableSubstitutionsHelper so that we can control
        // the substitution result for every test case.
        // --------------------------------------------------------------------
//         helperMock = mock(VariableSubstitutionsHelper.class);
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        helperField.set(mic, helperMock);
        // Spy on the instance to verify protected addInfo invocations
//         micSpy = spy(mic);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the spy and context for the next test
        mic = null;
        micSpy = null;
        if (context instanceof ContextBase) {
            // clean up logger resources
            ((ContextBase) context).stop();
        }
        context = null;
    }

    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// null input – no logging
        Arguments.of(null, null, false), // unchanged string – no logging
        Arguments.of("plainText", "plainText", false), // substituted value – logging expected
        Arguments.of("${myVar}", "substitutedValue", true));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(// empty string – no logging
        Arguments.of("", "", false), // unresolved placeholder – helper returns the same token
        Arguments.of("${same}", "${same}", false), // two placeholders – both substituted, logging once
        Arguments.of("${var1}-${var2}", "value1-value2", true), // placeholder resolves to null – logging expected, result null
        Arguments.of("${nullVar}", null, true), // escaped placeholder – treated as literal, no logging
        Arguments.of("${escaped\\\\$}", "${escaped\\\\$}", false));
    }

//     @Test
//     void subst_performsVariableSubstitution_andLogsInfo() {
//         // GIVEN
//         String input = "${myVar}";
//         // Mock the helper to return the substituted value
//         when(helperMock.subst(input)).thenReturn("substitutedValue");
//         // WHEN
//         String result = micSpy.subst(input);
//         // THEN
//         assertEquals("substitutedValue", result, "The variable should be substituted");
//         // Verify that addInfo was called with a message that contains the substituted value
//         verify(micSpy).addInfo(argThat((String msg) -> msg != null && msg.contains("substitutedValue") && msg.contains(input)));
//     }

//     @Test
//     void subst_whenNoSubstitution_returnsSameString_andDoesNotLogInfo() {
//         // GIVEN
//         String input = "plainString";
//         // Mock the helper to return the same string (no substitution)
//         when(helperMock.subst(input)).thenReturn(input);
//         // WHEN
//         String result = micSpy.subst(input);
//         // THEN
//         assertEquals(input, result, "String without variables should be returned unchanged");
//         // No info should be logged because nothing was substituted
//         verify(micSpy, never()).addInfo(anyString());
//     }

//     @Test
//     void subst_withNullInput_returnsNull_andDoesNotLogInfo() {
//         // GIVEN
//         String input = null;
//         // WHEN
//         String result = micSpy.subst(input);
//         // THEN
//         assertNull(result, "Null input should result in null output");
//         // No info should be logged for null input
//         verify(micSpy, never()).addInfo(anyString());
//     }

//     @ParameterizedTest(name = "[{index}] ref=\"{0}\" → expected=\"{1}\" log={2}")
//     @MethodSource("branchCoverageProvider")
//     void subst_branchCoverage(String ref, String expected, boolean expectLog) {
//         // Arrange: mock the helper to return the expected value
//         when(helperMock.subst(ref)).thenReturn(expected);
//         // Act
//         String result = micSpy.subst(ref);
//         // Assert result
//         assertEquals(expected, result, "Returned value must match the mocked substitution");
//         // Verify logging behaviour
//         if (expectLog) {
//             verify(micSpy, times(1)).addInfo(argThat((String msg) -> msg != null && msg.contains(String.valueOf(expected)) && msg.contains(String.valueOf(ref))));
//         } else {
//             verify(micSpy, never()).addInfo(anyString());
//         }
//     }

//     @ParameterizedTest(name = "[{index}] ref=\"{0}\" → expected=\"{1}\" log={2}")
//     @MethodSource("edgeCasesProvider")
//     void subst_additionalEdgeCases(String ref, String expected, boolean expectLog) {
//         // Arrange
//         when(helperMock.subst(ref)).thenReturn(expected);
//         // Act
//         String result = micSpy.subst(ref);
//         // Assert
//         assertEquals(expected, result, "Returned value must match the mocked substitution");
//         // Verify logging
//         if (expectLog) {
//             // The message must contain the *string* representation of the substituted value.
//             // For a null result the literal "null" is used in the message.
//             String substitutedText = String.valueOf(expected);
//             verify(micSpy, times(1)).addInfo(argThat((String msg) -> msg != null && msg.contains(substitutedText) && msg.contains(String.valueOf(ref))));
//         } else {
//             verify(micSpy, never()).addInfo(anyString());
//         }
//     }

    @Test
    void subst_whenHelperIsNull_throwsNullPointerException() throws Exception {
        // Arrange: force the helper field to be null via reflection
        Field helperField = ModelInterpretationContext.class.getDeclaredField("variableSubstitutionsHelper");
        helperField.setAccessible(true);
        // now the real instance has a null helper
        helperField.set(mic, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> mic.subst("anyValue"), "Calling subst when VariableSubstitutionsHelper is null should throw NPE");
    }

//     @Test
//     void subst_whenHelperThrowsException_propagatesException() {
//         // Arrange: mock helper to throw IllegalArgumentException
//         when(helperMock.subst("badInput")).thenThrow(new IllegalArgumentException("bad var"));
//         // Act & Assert
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> micSpy.subst("badInput"), "Exception from VariableSubstitutionsHelper should propagate");
//         assertEquals("bad var", ex.getMessage());
//         // No logging should happen because the method never reaches the logging branch
//         verify(micSpy, never()).addInfo(anyString());
//     }
}