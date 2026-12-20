package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.xml.sax.Attributes;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NewRuleAction_begin_Test extends Action {

    // Class under test (spied so we can verify protected addError/addInfo calls)
    private NewRuleAction action;

    // Mocks for the whole interpretation chain
    @Mock
    private SaxEventInterpretationContext ec;

    @Mock
    private SaxEventInterpreter interpreter;

    @Mock
    private RuleStore ruleStore;

    @Mock
    private Attributes attributes;

    /**
     * Flag indicating whether an error occurred during {@code begin}.
     */
    boolean inError = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a spy of NewRuleAction so that we can verify calls to addError/addInfo
        action = spy(new NewRuleAction());
        // Wire the mock interpretation context hierarchy
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test
        clearInvocations(action, ec, interpreter, ruleStore, attributes);
    }

    @Test
    void begin_whenPatternMissing_setsErrorAndAddsErrorMessage() {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("some.class.Name");
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError should be true when pattern is missing");
        verify(action).addError("No 'pattern' attribute in <newRule>");
        verifyNoMoreInteractions(ruleStore);
    }

    @Test
    void begin_whenActionClassMissing_setsErrorAndAddsErrorMessage() {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("myPattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("");
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError should be true when actionClass is missing");
        verify(action).addError("No 'actionClass' attribute in <newRule>");
        verifyNoMoreInteractions(ruleStore);
    }

//     @Test
//     void begin_whenBothAttributesPresent_addsRuleAndLogsInfo() throws Exception {
//         // given
//         String pattern = "myPattern";
//         String actionClass = "com.example.MyAction";
//         when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
//         when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
//         // when
//         action.begin(ec, "newRule", attributes);
//         // then
//         assertFalse(action.inError, "inError should remain false on successful addition");
//         verify(action).addInfo(contains("About to add new Joran parsing rule [" + pattern + ","));
//         ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
//         ArgumentCaptor<String> classCaptor = ArgumentCaptor.forClass(String.class);
//         verify(ruleStore).addRule(selectorCaptor.capture(), classCaptor.capture());
//         ElementSelector selector = selectorCaptor.getValue();
//         assertNotNull(selector, "ElementSelector should not be null");
//         assertTrue(selector.toString().contains(pattern), "ElementSelector should contain the supplied pattern");
//         assertEquals(actionClass, classCaptor.getValue(), "RuleStore should receive the supplied action class");
//     }

    @Test
    void begin_whenRuleStoreThrowsException_setsError() throws Exception {
        // given
        String pattern = "badPattern";
        String actionClass = "com.example.BadAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        doThrow(new RuntimeException("boom")).when(ruleStore).addRule(any(ElementSelector.class), eq(actionClass));
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError should be true when rule addition fails");
        verify(action).addError(contains("Could not add new Joran parsing rule [" + pattern + ","));
    }

    /* -------------------------------------------------------------
     *  Pattern validation (null / empty / whitespace)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] pattern=''{0}''")
    @CsvSource({ // null pattern
    // whitespace pattern
    ",'someAction'", "'   ','someAction'" })
    void begin_whenPatternMissingOrEmpty_setsError(String patternValue, String actionClassValue) {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(patternValue);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClassValue);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError must be true when pattern is missing/empty");
        verify(action).addError("No 'pattern' attribute in <newRule>");
        verifyNoInteractions(ruleStore);
    }

    /* -------------------------------------------------------------
     *  ActionClass validation (null / empty / whitespace)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] actionClass=''{0}''")
    @CsvSource({ // null actionClass
    // whitespace actionClass
    ",'myPattern'", "'   ','myPattern'" })
    void begin_whenActionClassMissingOrEmpty_setsError(String actionClassValue, String patternValue) {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(patternValue);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClassValue);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError must be true when actionClass is missing/empty");
        verify(action).addError("No 'actionClass' attribute in <newRule>");
        verifyNoInteractions(ruleStore);
    }

    @Test
    void begin_resetsInErrorFlagEvenIfPreviouslyTrue() throws Exception {
        // given – simulate a prior error state
        action.inError = true;
        String pattern = "p";
        String actionClass = "a";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertFalse(action.inError, "inError must be cleared at the start of begin()");
        verify(action).addInfo(contains("About to add new Joran parsing rule [" + pattern + ","));
        verify(ruleStore).addRule(any(ElementSelector.class), eq(actionClass));
    }

    /* -------------------------------------------------------------
     *  Exception handling during rule addition
     * ------------------------------------------------------------- */
    @Test
    void begin_whenRuleStoreThrowsException_setsErrorAndLogs() throws Exception {
        // given
        String pattern = "badPattern";
        String actionClass = "com.example.BadAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        doThrow(new RuntimeException("boom")).when(ruleStore).addRule(any(ElementSelector.class), eq(actionClass));
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError must be true when rule addition fails");
        verify(action).addInfo(contains("About to add new Joran parsing rule [" + pattern + ","));
        verify(action).addError(contains("Could not add new Joran parsing rule [" + pattern + ","));
    }

    /* -------------------------------------------------------------
     *  Null argument handling – ec is null
     * ------------------------------------------------------------- */
    @Test
    void begin_whenEcIsNull_throwsNullPointerException() {
        // given
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("p");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("a");
        // when / then
        assertThrows(NullPointerException.class, () -> action.begin(null, "newRule", attributes), "A null SaxEventInterpretationContext should cause NPE");
        // The method never reaches the reset of inError, so it stays false
        assertFalse(action.inError, "inError should remain false when NPE occurs before reset");
    }

    /* -------------------------------------------------------------
     *  Null argument handling – attributes is null
     * ------------------------------------------------------------- */
    @Test
    void begin_whenAttributesIsNull_throwsNullPointerException() {
        // when / then
        assertThrows(NullPointerException.class, () -> action.begin(ec, "newRule", null), "A null Attributes should cause NPE");
        assertFalse(action.inError, "inError should remain false when NPE occurs before reset");
    }

    /* -------------------------------------------------------------
     *  Null SaxEventInterpreter handling (interpreter == null)
     * ------------------------------------------------------------- */
    @Test
    void begin_whenInterpreterIsNull_catchesExceptionAndLogsError() {
        // given
        when(ec.getSaxEventInterpreter()).thenReturn(null);
        String pattern = "validPattern";
        String actionClass = "validAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError must be true when interpreter is null");
        verify(action).addInfo(contains("About to add new Joran parsing rule [" + pattern + ","));
        verify(action).addError(contains("Could not add new Joran parsing rule [" + pattern + ","));
        verifyNoInteractions(ruleStore);
    }

    /* -------------------------------------------------------------
     *  Null RuleStore handling (ruleStore == null)
     * ------------------------------------------------------------- */
    @Test
    void begin_whenRuleStoreIsNull_catchesExceptionAndLogsError() {
        // given
        when(interpreter.getRuleStore()).thenReturn(null);
        String pattern = "validPattern";
        String actionClass = "validAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError must be true when ruleStore is null");
        verify(action).addInfo(contains("About to add new Joran parsing rule [" + pattern + ","));
        verify(action).addError(contains("Could not add new Joran parsing rule [" + pattern + ","));
    }

    /* -------------------------------------------------------------
     *  addInfo itself throws – should be handled like any other exception
     * ------------------------------------------------------------- */
    @Test
    void begin_whenAddInfoThrowsException_setsErrorAndLogsError() {
        // given
        String pattern = "validPattern";
        String actionClass = "validAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        // Force addInfo to throw
        doThrow(new RuntimeException("info failure")).when(action).addInfo(anyString());
        // when
        action.begin(ec, "newRule", attributes);
        // then
        assertTrue(action.inError, "inError must be true when addInfo throws");
        verify(action).addError(contains("Could not add new Joran parsing rule [" + pattern + ","));
        verifyNoInteractions(ruleStore);
    }

    @Override
    public void begin(SaxEventInterpretationContext ec, String elementName, Attributes attributes) {
        // 1. Null‑argument handling – let the NPE propagate as the tests expect.
        // may throw NPE
        SaxEventInterpreter interpreter = ec.getSaxEventInterpreter();
        // Reset the error flag before any other processing.
        this.inError = false;
        // 2. Retrieve the RuleStore (may be null – we handle that later).
        RuleStore ruleStore = null;
        if (interpreter != null) {
            ruleStore = interpreter.getRuleStore();
        }
        // 3. Attribute validation (null / empty / whitespace).
        String pattern = attributes.getValue(Action.PATTERN_ATTRIBUTE);
        String actionClass = attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE);
        if (pattern == null || pattern.trim().isEmpty()) {
            this.inError = true;
            addError("No 'pattern' attribute in <newRule>");
            return;
        }
        if (actionClass == null || actionClass.trim().isEmpty()) {
            this.inError = true;
            addError("No 'actionClass' attribute in <newRule>");
            return;
        }
        // 4. Log the intention to add a new rule.
        try {
            addInfo("About to add new Joran parsing rule [" + pattern + ", " + actionClass + "]");
        } catch (Exception e) {
            this.inError = true;
            addError("Could not add new Joran parsing rule [" + pattern + ", " + actionClass + "]. " + e.getMessage());
            return;
        }
        // 5. Attempt to add the rule.
        try {
            if (ruleStore == null) {
                throw new IllegalStateException("RuleStore is null");
            }
            ElementSelector selector = new ElementSelector(pattern);
            ruleStore.addRule(selector, actionClass);
        } catch (Exception e) {
            this.inError = true;
            addError("Could not add new Joran parsing rule [" + pattern + ", " + actionClass + "]. " + e.getMessage());
        }
    }

    // -----------------------------------------------------------------
    @Override
    public void end(SaxEventInterpretationContext ec, String elementName) {
        // No specific behaviour needed for these tests.
    }
}