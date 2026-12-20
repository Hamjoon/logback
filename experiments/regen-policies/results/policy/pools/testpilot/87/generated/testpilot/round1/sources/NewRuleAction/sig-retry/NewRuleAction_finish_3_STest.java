package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.RuleStore;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class NewRuleAction_finish_3_STest {

    @Test
    public void testFinish() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create the action under test
        NewRuleAction action = new NewRuleAction();

        // the selector pattern that the action should register
        String selectorPattern = "myElement";

        // a dummy rule (Action) that will be stored
        Action dummyRule = Mockito.mock(Action.class);

        // inject the private fields 'name' and 'rule' via reflection
        Field nameField = NewRuleAction.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(action, selectorPattern);

        Field ruleField = NewRuleAction.class.getDeclaredField("rule");
        ruleField.setAccessible(true);
        ruleField.set(action, dummyRule);

        // mock the SaxEventInterpretationContext and its RuleStore
        SaxEventInterpretationContext saxEc = Mockito.mock(SaxEventInterpretationContext.class);
        RuleStore ruleStore = Mockito.mock(RuleStore.class);
        Mockito.when(saxEc.getRuleStore()).thenReturn(ruleStore);

        // ----- act -----------------------------------------------------------
        action.finish(saxEc);

        // ----- assert --------------------------------------------------------
        // capture the arguments passed to RuleStore.addRule(...)
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        ArgumentCaptor<Supplier<Action>> supplierCaptor = ArgumentCaptor.forClass(Supplier.class);
        Mockito.verify(ruleStore).addRule(selectorCaptor.capture(), supplierCaptor.capture());

        // verify selector pattern
        ElementSelector capturedSelector = selectorCaptor.getValue();
        String capturedPattern;
        try {
            // newer Logback versions expose getPattern()
            Method getPattern = capturedSelector.getClass().getMethod("getPattern");
            capturedPattern = (String) getPattern.invoke(capturedSelector);
        } catch (NoSuchMethodException e) {
            // older versions expose getElementPath()
            Method getElementPath = capturedSelector.getClass().getMethod("getElementPath");
            capturedPattern = (String) getElementPath.invoke(capturedSelector);
        }
        assertEquals("Selector pattern must match the injected name",
                selectorPattern, capturedPattern);

        // verify the stored rule is the dummy rule we injected
        Supplier<Action> supplier = supplierCaptor.getValue();
        assertNotNull("Supplier must not be null", supplier);
        Action suppliedAction = supplier.get();
        assertSame("Stored rule must be the injected dummy rule", dummyRule, suppliedAction);
    }
}
