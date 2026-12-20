package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.Rule;
import ch.qos.logback.core.joran.event.SaxEventInterpretationContext;   // <-- corrected package
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class NewRuleAction_end_2_SBDTest {

    @Test
    public void testEnd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create the action under test
        NewRuleAction action = new NewRuleAction();

        // set the private field 'pattern' that begin() would normally initialise
        java.lang.reflect.Field patternField = NewRuleAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        patternField.set(action, "myPattern");

        // mock the Rule that is expected to be on the object stack
        Rule mockRule = mock(Rule.class);

        // mock the InterpretationContext that receives the new rule
        InterpretationContext mockIC = mock(InterpretationContext.class);

        // mock the SaxEventInterpretationContext used during parsing
        SaxEventInterpretationContext mockEC = mock(SaxEventInterpretationContext.class);
        when(mockEC.peekObject()).thenReturn(mockRule);
        when(mockEC.getInterpretationContext()).thenReturn(mockIC);
        // popObject is expected to be called – we let it return the rule (any value works)
        when(mockEC.popObject()).thenReturn(mockRule);

        // ----- act -----------------------------------------------------------
        action.end(mockEC, "newRule");

        // ----- assert --------------------------------------------------------
        // verify that the rule was popped from the stack
        verify(mockEC).popObject();

        // capture the selector passed to addInstanceRule
        ArgumentCaptor<ElementSelector> selectorCaptor = ArgumentCaptor.forClass(ElementSelector.class);
        verify(mockIC).addInstanceRule(selectorCaptor.capture(), eq(mockRule));

        ElementSelector capturedSelector = selectorCaptor.getValue();
        assertNotNull("ElementSelector should not be null", capturedSelector);
        assertThat("Selector pattern should match the one set on the action",
                capturedSelector.getElementPath(), is("myPattern"));
    }
}
