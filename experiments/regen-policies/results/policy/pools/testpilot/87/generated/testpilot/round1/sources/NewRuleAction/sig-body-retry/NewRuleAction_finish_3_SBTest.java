package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NewRuleAction_finish_3_SBTest {

    /**
     * Simple concrete {@link Action} implementation used only so that a
     * class name can be supplied to {@link NewRuleAction}.  The actual
     * instance is never created by the code under test – {@code NewRuleAction}
     * registers the class name with the {@link RuleStore}.
     */
    public static class DummyAction extends Action {
        @Override
        public void begin(ch.qos.logback.core.joran.spi.InterpretationContext ic,
                          String name,
                          Attributes attributes) {
            // no‑op
        }

        @Override
        public void end(ch.qos.logback.core.joran.spi.InterpretationContext ic,
                        String name) {
            // no‑op
        }

        @Override
        public void finish(SaxEventInterpretationContext ec) {
            // no‑op
        }
    }

    @Test
    public void testFinish() throws Exception {
        // --------------------------------------------------------------- Arrange
        final String pattern = "myPattern";
        final String className = DummyAction.class.getName();

        NewRuleAction newRuleAction = new NewRuleAction();

        // set the private fields that NewRuleAction uses
        Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(newRuleAction, pattern);

        Field classNameField = NewRuleAction.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(newRuleAction, className);

        // mock the Joran infrastructure
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(saxEc.getRuleStore()).thenReturn(ruleStore);

        // --------------------------------------------------------------- Act
        newRuleAction.finish(saxEc);

        // --------------------------------------------------------------- Assert
        // capture the arguments passed to RuleStore.addRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<String> classNameCaptor = ArgumentCaptor.forClass(String.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), classNameCaptor.capture());

        ElementSelector capturedSelector = selectorCaptor.getValue();
        String capturedClassName = classNameCaptor.getValue();

        assertThat("ElementSelector pattern should match the one set on NewRuleAction",
                capturedSelector.getPattern(), is(pattern));

        assertThat("Registered class name should be that of DummyAction",
                capturedClassName, is(className));
    }
}
