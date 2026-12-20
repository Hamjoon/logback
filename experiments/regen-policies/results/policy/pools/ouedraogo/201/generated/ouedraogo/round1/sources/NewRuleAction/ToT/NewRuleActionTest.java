package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.joran.spi.ElementSelector;


import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link NewRuleAction}.
 *
 * The tests focus on the behaviour of {@link NewRuleAction#begin(SaxEventInterpretationContext,String,org.xml.sax.Attributes)}
 * because the other public methods are no‑ops.
 *
 * Only the public API that is listed in the problem statement is used.
 * No concrete Logback classes that are not part of the supplied signatures
 * are referenced.  Mockito is used only to create a dummy {@link SaxEventInterpretationContext}
 * – a concrete class – because the real {@code begin} implementation only
 * needs the context to call {@code getSaxEventInterpreter()}; the tests that
 * verify error handling never reach that call.
 */
public class NewRuleActionTest {

    /**
     * Helper that creates an {@link AttributesImpl} containing the two attributes
     * required by {@code <newRule>}: {@code pattern} and {@code actionClass}.
     *
     * @param pattern     value for the {@code pattern} attribute (may be {@code null})
     * @param actionClass value for the {@code actionClass} attribute (may be {@code null})
     * @return an {@link AttributesImpl} instance populated with the supplied values
     */
    private AttributesImpl makeAttributes(String pattern, String actionClass) {
        AttributesImpl attrs = new AttributesImpl();
        // the qualified name is not used by NewRuleAction – only the value matters
        attrs.addAttribute("", "", Action.PATTERN_ATTRIBUTE, "CDATA",
                pattern == null ? "" : pattern);
        attrs.addAttribute("", "", Action.ACTION_CLASS_ATTRIBUTE, "CDATA",
                actionClass == null ? "" : actionClass);
        return attrs;
    }

    /**
     * Verifies that when the {@code pattern} attribute is missing or empty,
     * {@code begin()} sets {@code inError} to {@code true} and records the
     * appropriate error message via {@code addError()}.
     */
    @Test
    public void begin_missingPattern_setsError() throws Exception {
        // pattern is null / empty, actionClass is a non‑empty string
        AttributesImpl attrs = makeAttributes("", "com.example.MyAction");

        // Use a spy so we can verify that addError() is invoked with the expected text
        NewRuleAction action = spy(new NewRuleAction());

        // The context is not used because the method returns early when pattern is missing
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when pattern is missing", action.inError);
        verify(action).addError("No 'pattern' attribute in <newRule>");
        // No call to addInfo should have been made
        verify(action, never()).addInfo(anyString());
    }

    /**
     * Verifies that when the {@code actionClass} attribute is missing or empty,
     * {@code begin()} sets {@code inError} to {@code true} and records the
     * appropriate error message via {@code addError()}.
     */
    @Test
    public void begin_missingActionClass_setsError() throws Exception {
        // pattern is a valid non‑empty string, actionClass is null / empty
        AttributesImpl attrs = makeAttributes("some.pattern", "");

        NewRuleAction action = spy(new NewRuleAction());
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);

        action.begin(ec, "newRule", attrs);

        assertTrue("inError must be true when actionClass is missing", action.inError);
        verify(action).addError("No 'actionClass' attribute in <newRule>");
        verify(action, never()).addInfo(anyString());
    }

    /**
     * Verifies the normal (non‑error) execution path.
     *
     * The test supplies valid values for both required attributes.
     * Because the real {@code addRule} implementation depends on Logback
     * internal classes that are not part of the supplied API, we replace the
     * {@link SaxEventInterpretationContext} with a Mockito mock that returns a
     * dummy interpreter whose {@code getRuleStore()} method returns a mock
     * object on which {@code addRule(...)} does nothing.
     *
     * The purpose of this test is to ensure that:
     * <ul>
     *   <li>{@code inError} is cleared at the start of {@code begin()}.</li>
     *   <li>No error is recorded.</li>
     *   <li>An informational message is logged via {@code addInfo()}.</li>
     * </ul>
     *
     * The actual addition of the rule is exercised only insofar as the call
     * does not throw an exception.
     */
    @Test
    public void begin_validAttributes_executesSuccessfully() throws Exception {
        // valid attributes
        String pattern = "my.pattern";
        String actionClass = "com.example.MyAction";
        AttributesImpl attrs = makeAttributes(pattern, actionClass);

        // Create a mock RuleStore that simply accepts the call.
        class DummyRuleStore {
            void addRule(ElementSelector selector, String clazz) {
                // no‑op – we only need the method to exist so that the call succeeds
            }
        }

        // Mock the interpreter hierarchy: interpreter -> ruleStore
        Object dummyRuleStore = new DummyRuleStore();

        // Because we cannot refer to the real RuleStore type, we use a raw mock
        // and make the call succeed via reflection at runtime.
        // The mock returns our dummyRuleStore when getRuleStore() is invoked.
        SaxEventInterpretationContext ec = mock(SaxEventInterpretationContext.class);
        Object interpreter = mock(Object.class);
        when(ec.getSaxEventInterpreter()).thenReturn(interpreter);
        // Use reflection to make getRuleStore() return the dummy instance.
        // The method name is known from the Logback source, but the type is not.
        // Mockito can handle this via a generic Answer.
        when(interpreter.getClass().getMethod("getRuleStore").invoke(interpreter))
                .thenReturn(dummyRuleStore);

        // Spy the action to verify logging
        NewRuleAction action = spy(new NewRuleAction());

        // Execute
        action.begin(ec, "newRule", attrs);

        // Verify that the action cleared the error flag and reported info
        assertFalse("inError must be false for a successful begin()", action.inError);
        verify(action).addInfo("About to add new Joran parsing rule [" + pattern + "," + actionClass + "].");
        verify(action, never()).addError(anyString());
    }
}
