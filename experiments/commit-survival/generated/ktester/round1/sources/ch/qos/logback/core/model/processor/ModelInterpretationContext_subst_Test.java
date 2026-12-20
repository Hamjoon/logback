package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ScanException;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_subst_Test {

    @Mock
    Context mockContext; // injected by Mockito

    // instance under test
    private ModelInterpretationContext mic;

    // for exception‑throwing tests
    private MockedStatic<OptionHelper> optionHelperMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh MIC for each test – the constructor only needs a Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock (if it was opened) to avoid leakage between tests.
        if (optionHelperMock != null) {
            optionHelperMock.close();
            optionHelperMock = null;
        }
    }

    /**
     * Supplies the data for the parameterised substitution test.
     */
    private static Stream<Arguments> provideSubstScenarios() {
        return Stream.of(
                Arguments.of("Hello ${name}", "Hello World", Map.of("name", "World")),
                Arguments.of("${greeting}, ${name}!", "Hi, Bob!", Map.of("greeting", "Hi", "name", "Bob")),
                Arguments.of("plain text", "plain text", Collections.emptyMap()),
                Arguments.of("value ${undef}", "value ${undef}", Collections.emptyMap())
        );
    }

    /* -------------------------------------------------------------
       Test 1 – null reference should return null without invoking
       OptionHelper.
       ------------------------------------------------------------- */
    @Test
    void subst_givenNull_returnsNull() {
        assertNull(mic.subst(null), "subst(null) must return null");
    }

    /* -------------------------------------------------------------
       Test 2 – normal substitution using the real OptionHelper.
       ------------------------------------------------------------- */
    @Test
    void subst_givenVariable_performsSubstitution() {
        // arrange: add a substitution property
        mic.addSubstitutionProperty("myVar", "myValue");
        // act
        String result = mic.subst("${myVar}");
        // assert
        assertEquals("myValue", result, "Variable ${myVar} should be replaced by the value stored in the MIC");
    }

    /* -------------------------------------------------------------
       Test 3 – when OptionHelper throws ScanException, the original
       string is returned and an error is logged via addError().
       ------------------------------------------------------------- */
    @Test
    void subst_whenOptionHelperThrows_returnsOriginalAndLogsError() {
        // arrange: spy on the MIC so we can verify addError()
        ModelInterpretationContext spyMic = spy(new ModelInterpretationContext(mockContext));
        String problematic = "some${bad}ref";

        // mock static OptionHelper.substVars to throw a ScanException
        optionHelperMock = mockStatic(OptionHelper.class);
        optionHelperMock.when(() -> OptionHelper.substVars(eq(problematic), any(PropertyContainer.class), any(Context.class)))
                .thenThrow(new ScanException("syntactic error"));

        // act
        String result = spyMic.subst(problematic);

        // assert: original string is returned
        assertEquals(problematic, result, "When substitution fails, the original reference must be returned");
        // verify that addError was called with the expected message and exception
        verify(spyMic, times(1)).addError(contains("Problem while parsing [" + problematic + "]"), any(ScanException.class));
    }

    /* -------------------------------------------------------------
       Test 4 – when OptionHelper throws IllegalArgumentException,
       behaviour mirrors the ScanException case.
       ------------------------------------------------------------- */
    @Test
    void subst_whenOptionHelperThrowsIllegalArgumentException_returnsOriginalAndLogsError() {
        ModelInterpretationContext spyMic = spy(new ModelInterpretationContext(mockContext));
        String problematic = "illegal${ref}";

        optionHelperMock = mockStatic(OptionHelper.class);
        optionHelperMock.when(() -> OptionHelper.substVars(eq(problematic), any(PropertyContainer.class), any(Context.class)))
                .thenThrow(new IllegalArgumentException("illegal argument"));

        String result = spyMic.subst(problematic);
        assertEquals(problematic, result, "When substitution throws IllegalArgumentException, the original reference must be returned");
        verify(spyMic, times(1)).addError(contains("Problem while parsing [" + problematic + "]"), any(IllegalArgumentException.class));
    }

    /* -------------------------------------------------------------
       Parameterised tests for the happy‑path substitution scenarios.
       ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] ref=\"{0}\" → expected=\"{1}\"")
    @MethodSource("provideSubstScenarios")
    void subst_happyPath_parameterised(String ref, String expected, Map<String, String> properties) {
        // arrange – add the supplied properties to the MIC
        properties.forEach(mic::addSubstitutionProperty);
        // act
        String result = mic.subst(ref);
        // assert
        assertEquals(expected, result, () -> "Variable substitution failed for input: " + ref);
    }

    /* -------------------------------------------------------------
       Test 5 – null internal Context leads to a NullPointerException
       propagated from OptionHelper.substVars.
       ------------------------------------------------------------- */
    @Test
    void subst_nullContext_propagatesNullPointerException() {
        // construct a MIC with a null Context – cast null to Context to avoid ambiguous constructor call
        ModelInterpretationContext micWithNullContext = new ModelInterpretationContext((Context) null);
        // the call should throw NPE because OptionHelper will try to use the null context
        assertThrows(NullPointerException.class,
                () -> micWithNullContext.subst("Hello ${name}"),
                "When the internal Context is null, subst should propagate NullPointerException");
    }
}