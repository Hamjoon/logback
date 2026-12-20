package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.JoranInterpreter;
import ch.qos.logback.core.joran.spi.Rule;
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
     * A minimal {@link Rule} implementation used only for the purpose of this test.
     */
    public static class TestRule extends Rule {
        @Override
        public void apply(SaxEventInterpretationContext ec, String name) {
            // no‑op
        }
    }

    @Test
    public void testEnd() throws Exception {
        // -----------------------------------------------------------------
        // Prepare the NewRuleAction instance with the data it expects from
        // the <newRule> element (pattern and class name).
        // -----------------------------------------------------------------
        NewRuleAction action = new NewRuleAction();

        // pattern attribute
        Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, "myPattern");

        // class attribute – fully qualified name of the test rule class
        try {
            Field classNameField = NewRuleAction.class.getDeclaredField("className");
            classNameField.setAccessible(true);
            classNameField.set(action, TestRule.class.getName());
        } catch (NoSuchFieldException ignored) {
            // some Logback versions name the field "clazz"
            Field clazzField = NewRuleAction.class.getDeclaredField("clazz");
            clazzField.setAccessible(true);
            clazzField.set(action, TestRule.class.getName());
        }

        // -----------------------------------------------------------------
        // Mock the Joran infrastructure that NewRuleAction interacts with.
        // -----------------------------------------------------------------
        SaxEventInterpretationContext ec = Mockito.mock(SaxEventInterpretationContext.class);
        JoranInterpreter interpreter = Mockito.mock(JoranInterpreter.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);

        Mockito.when(ec.getJoranInterpreter()).thenReturn(interpreter);
        Mockito.when(interpreter.getRuleStore()).thenReturn(ruleStore);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        action.end(ec, "newRule");

        // -----------------------------------------------------------------
        // Capture the arguments passed to RuleStore.addRule and verify them.
        // -----------------------------------------------------------------
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Rule> ruleCaptor = ArgumentCaptor.forClass(Rule.class);

        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), ruleCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        Rule capturedRule = ruleCaptor.getValue();

        // The selector must contain the pattern we supplied.
        assertThat(capturedSelector.getPattern(), is("myPattern"));

        // The rule instance must be of the type we specified.
        assertThat(capturedRule, instanceOf(TestRule.class));
    }
}
