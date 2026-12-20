package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_end_2_SBTest {

    /**
     * The test verifies that {@link NewRuleAction#end(SaxEventInterpretationContext, String)}
     * creates a rule instance of the class supplied via the {@code class} attribute and
     * registers it with the {@link RuleStore} using the pattern supplied via the {@code pattern}
     * attribute.
     *
     * <p>Because {@code JoranInterpreter} and {@code Rule} are package‑private in the
     * Logback core library, they cannot be imported directly.  The test therefore
     * creates mocks of those types via reflection and uses generic {@code Object}
     * references when stubbing their behaviour.</p>
     */
    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // 1. Prepare a NewRuleAction instance and inject the attributes it
        //    expects from the <newRule> element (pattern and class name).
        // -----------------------------------------------------------------
        NewRuleAction action = new NewRuleAction();

        // pattern attribute
        Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, "myPattern");

        // class attribute – use a concrete Rule implementation that is
        // available in the Logback core library.  NOPRule is a public
        // no‑op implementation of Rule.
        String ruleClassName = "ch.qos.logback.core.joran.spi.NOPRule";
        try {
            Field classNameField = NewRuleAction.class.getDeclaredField("className");
            classNameField.setAccessible(true);
            classNameField.set(action, ruleClassName);
        } catch (NoSuchFieldException ignored) {
            // some Logback versions name the field "clazz"
            Field clazzField = NewRuleAction.class.getDeclaredField("clazz");
            clazzField.setAccessible(true);
            clazzField.set(action, ruleClassName);
        }

        // -----------------------------------------------------------------
        // 2. Mock the Joran infrastructure that NewRuleAction interacts with.
        //    Because JoranInterpreter and Rule are package‑private we create
        //    the mocks via reflection and provide a generic Answer that
        //    returns the required objects.
        // -----------------------------------------------------------------
        // mock RuleStore – this is public, so we can use it directly
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        // Load the (package‑private) JoranInterpreter class via reflection
        Class<?> joranInterpreterClass = Class.forName("ch.qos.logback.core.joran.spi.JoranInterpreter");

        // Create a mock JoranInterpreter that returns the mocked RuleStore
        Object interpreterMock = Mockito.mock(joranInterpreterClass, invocation -> {
            if ("getRuleStore".equals(invocation.getMethod().getName())) {
                return ruleStore;
            }
            return null;
        });

        // mock SaxEventInterpretationContext – also public
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        // make ec.getJoranInterpreter() return our interpreter mock
        Mockito.when(ec.getJoranInterpreter()).thenReturn(interpreterMock);

        // -----------------------------------------------------------------
        // 3. Invoke the method under test.
        // -----------------------------------------------------------------
        action.end(ec, "newRule");

        // -----------------------------------------------------------------
        // 4. Verify that RuleStore.addRule was called with the expected selector
        //    and a rule instance of the class we supplied.
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Object> ruleCaptor = ArgumentCaptor.forClass(Object.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), ruleCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Object capturedRule = ruleCaptor.getValue();

        // The selector must contain the pattern we supplied.
        assertThat(capturedSelector.getPattern(), is("myPattern"));

        // The rule instance must be of the type we specified (NOPRule).
        assertThat(capturedRule.getClass().getName(), is(ruleClassName));
    }
}
