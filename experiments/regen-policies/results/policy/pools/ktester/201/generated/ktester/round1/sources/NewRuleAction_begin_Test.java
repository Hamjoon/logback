package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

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

    // real instance
    NewRuleAction action;

    // spy that suppresses logging
    NewRuleAction spyAction;

    /**
     * attribute name for the pattern
     */
    public static final String PATTERN_ATTRIBUTE = "pattern";

    /**
     * attribute name for the action class
     */
    public static final String ACTION_CLASS_ATTRIBUTE = "actionClass";

    /**
     * flag set when an error occurs while processing the element
     */
    protected boolean inError = false;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real action and spy it so we can verify addInfo / addError calls
        action = new NewRuleAction();
        spyAction = spy(action);
        // Suppress the actual logging performed by Action#addInfo / addError
        doNothing().when(spyAction).addInfo(anyString());
        doNothing().when(spyAction).addError(anyString());
        // Wire the interpretation context hierarchy
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);
        when(interpreter.getRuleStore()).thenReturn(ruleStore);
    }

    /**
     * logging helpers – the real implementation writes to the status manager,
     *  here they are empty because the tests replace them with spies.
     */
    protected void addInfo(String msg) {
        // no‑op (will be stubbed in tests)
    }

    protected void addError(String msg) {
        // no‑op (will be stubbed in tests)
    }

    @Test
    void begin_whenPatternAndActionClassAreValid_addsRuleAndLogsInfo() throws Exception {
        // given
        String pattern = "myPattern";
        String actionClass = "my.package.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        // when
        spyAction.begin(ec, "newRule", attributes);
        // then
        verify(ruleStore).addRule(new ElementSelector(pattern), actionClass);
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
        verify(spyAction, never()).addError(anyString());
    }

    @Test
    void begin_whenPatternIsMissing_reportsError() {
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("some.Action");
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addError("No 'pattern' attribute in <newRule>");
        verify(spyAction, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
        assertTrue(spyAction.inError, "inError must be true after missing pattern");
    }

    @Test
    void begin_whenActionClassIsMissing_reportsError() {
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("somePattern");
        // spaces are treated as empty
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("   ");
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addError("No 'actionClass' attribute in <newRule>");
        verify(spyAction, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
    }

    @Test
    void begin_whenRuleStoreThrowsException_reportsError() throws Exception {
        String pattern = "p";
        String actionClass = "c";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        doThrow(new RuntimeException("boom")).when(ruleStore).addRule(any(ElementSelector.class), anyString());
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addError(contains("Could not add new Joran parsing rule"));
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
    }

    @Test
    void begin_whenPatternIsBlankSpaces_reportsError() {
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("   ");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("some.Action");
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addError("No 'pattern' attribute in <newRule>");
        verify(spyAction, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
        assertTrue(spyAction.inError);
    }

    @Test
    void begin_whenPatternIsEmptyString_reportsError() {
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("some.Action");
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addError("No 'pattern' attribute in <newRule>");
        verify(spyAction, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
        assertTrue(spyAction.inError);
    }

    @Test
    void begin_whenActionClassIsBlankSpaces_reportsError() {
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("somePattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("   ");
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addError("No 'actionClass' attribute in <newRule>");
        verify(spyAction, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
        assertTrue(spyAction.inError);
    }

    @Test
    void begin_whenActionClassIsEmptyString_reportsError() {
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn("somePattern");
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("");
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addError("No 'actionClass' attribute in <newRule>");
        verify(spyAction, never()).addInfo(anyString());
        verifyNoInteractions(ruleStore);
        assertTrue(spyAction.inError);
    }

    @Test
    void begin_whenRuleStoreThrowsException_reportsErrorAndKeepsInfoLog() throws Exception {
        String pattern = "p";
        String actionClass = "c";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        doThrow(new RuntimeException("boom")).when(ruleStore).addRule(any(ElementSelector.class), anyString());
        spyAction.begin(ec, "newRule", attributes);
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
        verify(spyAction).addError(contains("Could not add new Joran parsing rule"));
        assertTrue(spyAction.inError);
    }

    @Test
    void begin_whenPatternHasLeadingTrailingSpaces_isAcceptedAsIs() throws Exception {
        String pattern = "  myPattern  ";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        spyAction.begin(ec, "newRule", attributes);
        verify(ruleStore).addRule(new ElementSelector(pattern), actionClass);
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
        verify(spyAction, never()).addError(anyString());
        assertFalse(spyAction.inError);
    }

    @Test
    void begin_whenActionClassHasLeadingTrailingSpaces_isAcceptedAsIs() throws Exception {
        String pattern = "myPattern";
        String actionClass = "  com.example.MyAction  ";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        spyAction.begin(ec, "newRule", attributes);
        verify(ruleStore).addRule(new ElementSelector(pattern), actionClass);
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
        verify(spyAction, never()).addError(anyString());
        assertFalse(spyAction.inError);
    }

    @Test
    void begin_stateResetAfterPreviousError_successfulSecondCall() throws Exception {
        // First call – error case
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(null);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn("com.example.MyAction");
        spyAction.begin(ec, "newRule", attributes);
        assertTrue(spyAction.inError, "First call should set inError true");

        // Reset mock behaviour for second call
        reset(spyAction, ruleStore);
        doNothing().when(spyAction).addInfo(anyString());
        doNothing().when(spyAction).addError(anyString());

        String pattern = "myPattern";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);

        // Second call – happy path
        spyAction.begin(ec, "newRule", attributes);
        assertFalse(spyAction.inError, "inError must be reset to false before processing");
        verify(ruleStore).addRule(new ElementSelector(pattern), actionClass);
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
        verify(spyAction, never()).addError(anyString());
    }

    @Test
    void begin_localNameParameterIsIgnored() throws Exception {
        String pattern = "myPattern";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        spyAction.begin(ec, "someOtherElement", attributes);
        verify(ruleStore).addRule(new ElementSelector(pattern), actionClass);
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
        verify(spyAction, never()).addError(anyString());
        assertFalse(spyAction.inError);
    }

    @Test
    void begin_irrelevantAttributesAreIgnored() throws Exception {
        String pattern = "myPattern";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        // extra attribute
        when(attributes.getValue("unused")).thenReturn("foo");
        spyAction.begin(ec, "newRule", attributes);
        verify(ruleStore).addRule(new ElementSelector(pattern), actionClass);
        verify(spyAction).addInfo(contains(pattern));
        verify(spyAction).addInfo(contains(actionClass));
        verify(spyAction, never()).addError(anyString());
        assertFalse(spyAction.inError);
    }

    @Test
    void begin_nullEc_throwsNullPointerException_andLeavesInErrorFalse() {
        String pattern = "myPattern";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        assertThrows(NullPointerException.class, () -> spyAction.begin(null, "newRule", attributes));
        assertFalse(spyAction.inError, "inError should remain false when NPE occurs before it is set");
    }

    @Test
    void begin_nullAttributes_throwsNullPointerException_andLeavesInErrorFalse() {
        assertThrows(NullPointerException.class, () -> spyAction.begin(ec, "newRule", null));
        assertFalse(spyAction.inError, "inError should remain false when NPE occurs before it is set");
    }

    @Test
    void begin_nullInterpreter_throwsNullPointerException() {
        when(ec.getSaxEventInterpreter()).thenReturn(null);
        String pattern = "myPattern";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        assertThrows(NullPointerException.class, () -> spyAction.begin(ec, "newRule", attributes));
        assertFalse(spyAction.inError, "inError should stay false when interpreter is null");
    }

    @Test
    void begin_nullRuleStore_throwsNullPointerException() {
        when(interpreter.getRuleStore()).thenReturn(null);
        String pattern = "myPattern";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        assertThrows(NullPointerException.class, () -> spyAction.begin(ec, "newRule", attributes));
        assertFalse(spyAction.inError, "inError should stay false when rule store is null");
    }

    @Test
    void begin_addInfoThrowsException_propagatesAndSkipsRuleAddition() throws Exception {
        String pattern = "myPattern";
        String actionClass = "com.example.MyAction";
        when(attributes.getValue(Action.PATTERN_ATTRIBUTE)).thenReturn(pattern);
        when(attributes.getValue(Action.ACTION_CLASS_ATTRIBUTE)).thenReturn(actionClass);
        // Force addInfo to throw
        doThrow(new RuntimeException("addInfo failed")).when(spyAction).addInfo(anyString());
        RuntimeException thrown = assertThrows(RuntimeException.class,
                () -> spyAction.begin(ec, "newRule", attributes));
        assertEquals("addInfo failed", thrown.getMessage());
        verify(ruleStore, never()).addRule(any(ElementSelector.class), anyString());
        verify(spyAction, never()).addError(anyString());
        assertFalse(spyAction.inError);
    }
}