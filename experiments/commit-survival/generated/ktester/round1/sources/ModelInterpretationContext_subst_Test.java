package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import ch.qos.logback.core.spi.ScanException;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_subst_Test {

    @Mock
    Context // injected by Mockito
    mockContext;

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
        return Stream.of(// simple substitution
        Arguments.of("Hello ${name}", "Hello World", Map.of("name", "World")), // multiple substitutions
        Arguments.of("${greeting}, ${name}!", "Hi, Bob!", Map.of("greeting", "Hi", "name", "Bob")), // no placeholders – should be returned unchanged
        Arguments.of("plain text", "plain text", Collections.emptyMap()), // undefined property – OptionHelper leaves the placeholder untouched
        Arguments.of("value ${undef}", "value ${undef}", Collections.emptyMap()));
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
       The MIC implements PropertyContainer, so we can add a property
       and let OptionHelper perform the variable expansion.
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
        ModelInterpretationContext spyMic = Mockito.spy(new ModelInterpretationContext(mockContext));
        String problematic = "some${bad}ref";
        // mock static OptionHelper.substVars to throw a ScanException
        optionHelperMock = Mockito.mockStatic(OptionHelper.class);
        optionHelperMock.when(() -> OptionHelper.substVars(eq(problematic), any(), any())).thenThrow(new ScanException("syntactic error"));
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
        ModelInterpretationContext spyMic = Mockito.spy(new ModelInterpretationContext(mockContext));
        String problematic = "illegal${ref}";
        optionHelperMock = Mockito.mockStatic(OptionHelper.class);
        optionHelperMock.when(() -> OptionHelper.substVars(eq(problematic), any(), any())).thenThrow(new IllegalArgumentException("illegal argument"));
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
       propagated from OptionHelper.substVars (the method does not catch it).
       ------------------------------------------------------------- */
    @Test
    void subst_nullContext_propagatesNullPointerException() {
        // construct a MIC with a null Context – cast null to Context to avoid ambiguous constructor call
        ModelInterpretationContext micWithNullContext = new ModelInterpretationContext((Context) null);
        // the call should throw NPE because OptionHelper will try to use the null context
        assertThrows(NullPointerException.class, () -> micWithNullContext.subst("Hello ${name}"), "When the internal Context is null, subst should propagate NullPointerException");
    }
}
