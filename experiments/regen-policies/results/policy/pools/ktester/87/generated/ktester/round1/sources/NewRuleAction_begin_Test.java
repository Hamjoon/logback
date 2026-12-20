package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.xml.sax.Attributes;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.xml.sax.SAXException;
import org.xml.sax.helpers.AttributesImpl;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.joran.spi.ElementSelector;
import java.lang.reflect.Method;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_begin_Test {

    // -----------------------------------------------------------------------
    @Mock
    SaxEventInterpretationContext ec;

    @Mock
    SaxEventInterpreter interpreter;

    @Mock
    RuleStore ruleStore;

    @Mock
    Attributes attributes;

    // we use a spy so that we can verify protected addInfo / addError calls
    NewRuleAction action;

    @BeforeEach
    void setupBeforeEach() {
        // initialise the action as a spy to capture protected method calls
        action = spy(new NewRuleAction());
        // wire the context hierarchy
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset interactions to keep each test isolated
        reset(ec, interpreter, ruleStore, attributes, action);
    }

    /**
     * Reads the package‑private {@code inError} flag via reflection.
     */
    private boolean getInErrorFlag() throws Exception {
        Field f = NewRuleAction.class.getDeclaredField("inError");
        f.setAccessible(true);
        return (boolean) f.get(action);
    }

    private static Stream<Arguments> missingPatternProvider() {
        return Stream.of(Arguments.of(null, "valid.ActionClass"), Arguments.of("", "valid.ActionClass"), Arguments.of("   ", "valid.ActionClass"));
    }

    private static Stream<Arguments> missingActionClassProvider() {
        return Stream.of(Arguments.of("valid.pattern", null), Arguments.of("valid.pattern", ""), Arguments.of("valid.pattern", "   "));
    }

    /**
     * Helper that extracts the pattern string from an {@link ElementSelector}.
     * The {@code ElementSelector} class does not expose a public getter in older
     * Logback versions, so we use reflection to obtain the private {@code pattern}
     * field (or a {@code getPattern()} method if present). If reflection fails,
     * we fall back to {@code toString()} which contains the pattern in the
     * default implementation.
     */
    private static String extractPattern(ElementSelector selector) {
        try {
            // Try a public getter first
            Method getter = selector.getClass().getMethod("getPattern");
            return (String) getter.invoke(selector);
        } catch (NoSuchMethodException ignored) {
            // Continue to field access
        } catch (Exception e) {
            // Unexpected reflection problem – fall back
            return selector.toString();
        }
        try {
            Field f = selector.getClass().getDeclaredField("pattern");
            f.setAccessible(true);
            return (String) f.get(selector);
        } catch (Exception e) {
            // As a last resort, use toString()
            return selector.toString();
        }
    }

    @Test
    void begin_whenPatternMissing_addErrorIsLogged() {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("some.ActionClass");
        // when
        action.begin(ec, "newRule", attributes);
        // then
        verify(action, times(1)).addError("No 'pattern' attribute in <newRule>");
        verify(action, never()).addInfo(anyString());
        // the rule store must never be touched
        verifyNoInteractions(ruleStore);
    }

    @Test
    void begin_whenActionClassMissing_addErrorIsLogged() {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("my.pattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(null);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        verify(action, times(1)).addError("No 'actionClass' attribute in <newRule>");
        verify(action, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
    }

//     @Test
//     void begin_whenAllAttributesPresent_addsRuleAndLogsInfo() {
//         // given
//         String pattern = "my.pattern";
//         String actionClass = "com.example.MyAction";
//         when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
//         when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
//         // when
//         action.begin(ec, "newRule", attributes);
//         // then
//         // verify that an informational message was logged
//         verify(action, times(1)).addInfo(argThat(s -> s.contains(pattern) && s.contains(actionClass)));
//         // verify that the rule was added with the correct selector and class name
//         ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
//         ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
//         verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), classCaptor.capture());
//         assertEquals(pattern, extractPattern(selectorCaptor.getValue()));
//         assertEquals(actionClass, classCaptor.getValue());
//         // no error should have been logged
//         verify(action, never()).addError(anyString());
//     }

//     @Test
//     void begin_whenRuleStoreThrowsException_addErrorIsLogged() {
//         // given
//         String pattern = "my.pattern";
//         String actionClass = "com.example.MyAction";
//         when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
//         when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
//         doThrow(new RuntimeException("boom")).when(ruleStore).addRule(any(ElementSelector.class), anyString());
//         // when
//         action.begin(ec, "newRule", attributes);
//         // then
//         // an error should be logged containing the pattern and class name
//         verify(action, times(1)).addError(argThat(s -> s.contains(pattern) && s.contains(actionClass)));
//         // info should have been logged before the failure
//         verify(action, times(1)).addInfo(argThat(s -> s.contains(pattern) && s.contains(actionClass)));
//     }

    @ParameterizedTest(name = "pattern=''{0}'' should trigger pattern‑missing error")
    @MethodSource("missingPatternProvider")
    void begin_whenPatternInvalid_addError(String patternValue, String actionClassValue) throws Exception {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(patternValue);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClassValue);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        verify(action, times(1)).addError("No 'pattern' attribute in <newRule>");
        verify(action, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
        assertTrue(getInErrorFlag(), "inError flag must be true after pattern validation failure");
    }

    @ParameterizedTest(name = "actionClass=''{1}'' should trigger actionClass‑missing error")
    @MethodSource("missingActionClassProvider")
    void begin_whenActionClassInvalid_addError(String patternValue, String actionClassValue) throws Exception {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(patternValue);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClassValue);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        verify(action, times(1)).addError("No 'actionClass' attribute in <newRule>");
        verify(action, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
        assertTrue(getInErrorFlag(), "inError flag must be true after actionClass validation failure");
    }

    @Test
    void begin_errorStateIsResetOnSecondCall() throws Exception {
        // ----- first call: trigger error -----
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("some.ActionClass");
        action.begin(ec, "newRule", attributes);
        assertTrue(getInErrorFlag(), "inError should be true after first failing call");
        // reset mock interactions for the second invocation
        reset(attributes, ruleStore);
        // ----- second call: successful path -----
        String pattern = "valid.pattern";
        String actionClass = "com.example.ValidAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        action.begin(ec, "newRule", attributes);
        // verify normal behaviour
        verify(action, times(1)).addInfo(argThat(s -> s.contains(pattern) && s.contains(actionClass)));
        verify(action, never()).addError(anyString());
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
        verify(ruleStore, times(1)).addRule(selectorCaptor.capture(), classCaptor.capture());
        assertEquals(pattern, extractPattern(selectorCaptor.getValue()));
        assertEquals(actionClass, classCaptor.getValue());
        // finally, ensure the error flag has been cleared
        assertFalse(getInErrorFlag(), "inError must be reset to false before processing the second call");
    }

    @Test
    void begin_whenEcIsNull_throwsNullPointerException() {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("p");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("c");
        // when / then
        assertThrows(NullPointerException.class, () -> action.begin(null, "newRule", attributes));
    }

    @Test
    void begin_whenAttributesIsNull_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> action.begin(ec, "newRule", null));
    }

    @Test
    void begin_whenInterpreterIsNull_throwsNullPointerException() {
        // given
        when(ec.getSaxEventInterpreter()).thenReturn(null);
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("p");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("c");
        // when / then
        assertThrows(NullPointerException.class, () -> action.begin(ec, "newRule", attributes));
    }

    @Test
    void begin_whenRuleStoreIsNull_throwsNullPointerException() {
        // given
        when(interpreter.getRuleStore()).thenReturn(null);
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("p");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("c");
        // when / then
        assertThrows(NullPointerException.class, () -> action.begin(ec, "newRule", attributes));
    }

    @Test
    void begin_whenAttributesGetValueThrowsException_propagatesRuntimeException() {
        // given
        when(attributes.getValue(anyString())).thenThrow(new RuntimeException("boom"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> action.begin(ec, "newRule", attributes));
        assertEquals("boom", ex.getMessage());
        // No logging should have happened because the exception occurs before any addInfo/addError
        verify(action, never()).addInfo(anyString());
        verify(action, never()).addError(anyString());
    }

    @Test
    void optionHelper_considersWhitespaceAsEmpty() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" x "));
    }
}