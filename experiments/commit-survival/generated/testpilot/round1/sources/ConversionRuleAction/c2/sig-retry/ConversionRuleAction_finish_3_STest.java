package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_finish_3_STest {

    @Test
    public void testFinish() {
        // -----------------------------------------------------------------
        // Arrange – create a mock InterpretationContext
        // -----------------------------------------------------------------
        InterpretationContext ic = mock(InterpretationContext.class);

        // -----------------------------------------------------------------
        // Arrange – mock the SAX attributes that the <conversionRule> element
        // would provide
        // -----------------------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTR)).thenReturn("myWord");
        when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTR)).thenReturn("my.pkg.MyConverter");

        // -----------------------------------------------------------------
        // Act – invoke the normal life‑cycle: begin → finish
        // -----------------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();
        // begin stores the conversionWord and converterClass inside the action
        action.begin(ic, "conversionRule", attrs);
        // finish should register the rule with the underlying InterpretationContext
        action.finish(ic);

        // -----------------------------------------------------------------
        // Assert – the rule was added exactly once with the expected values
        // -----------------------------------------------------------------
        verify(ic, times(1)).addInstanceConverter("myWord", "my.pkg.MyConverter");

        // -----------------------------------------------------------------
        // Additional scenario: missing conversionWord – finish must do nothing
        // -----------------------------------------------------------------
        // reset mocks to isolate the second scenario
        reset(ic, attrs);
        // conversionWord missing, converterClass present
        when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTR)).thenReturn(null);
        when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTR)).thenReturn("my.pkg.MyConverter");

        // Re‑run the life‑cycle with the incomplete attributes
        action = new ConversionRuleAction();
        action.begin(ic, "conversionRule", attrs);
        action.finish(ic);

        // No interaction with the InterpretationContext should have happened
        verifyNoInteractions(ic);
    }
}
