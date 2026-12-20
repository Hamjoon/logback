package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_end_2_SBDTest {

    @Test
    public void testEnd() throws Exception {
        // ----- set up mocks -----
        SaxEventInterpretationContext ecMock = mock(SaxEventInterpretationContext.class);
        InterpretationContext icMock = mock(InterpretationContext.class);
        when(ecMock.getInterpretationContext()).thenReturn(icMock);

        // ----- create action instance -----
        ConversionRuleAction action = new ConversionRuleAction();

        // ----- use reflection to set the internal state (valid case) -----
        Field conversionWordField = ConversionRuleAction.class.getDeclaredField("conversionWord");
        conversionWordField.setAccessible(true);
        conversionWordField.set(action, "myWord");

        Field converterClassField = ConversionRuleAction.class.getDeclaredField("converterClass");
        converterClassField.setAccessible(true);
        converterClassField.set(action, "com.example.MyConverter");

        // ----- invoke end() -----
        action.end(ecMock, "conversionRule");

        // ----- verify that the rule was registered -----
        verify(icMock, times(1)).addInstanceRule("myWord", "com.example.MyConverter");

        // ----- verify that internal fields have been cleared -----
        assertNull("conversionWord should be cleared after end()", conversionWordField.get(action));
        assertNull("converterClass should be cleared after end()", converterClassField.get(action));

        // ----- reset mocks for the negative scenario -----
        reset(icMock);
        // set only converterClass, leave conversionWord null
        conversionWordField.set(action, null);
        converterClassField.set(action, "com.example.MyConverter");

        // ----- invoke end() again -----
        action.end(ecMock, "conversionRule");

        // ----- verify that no rule registration happened when conversionWord is missing -----
        verifyNoInteractions(icMock);
    }
}
