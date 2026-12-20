package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.InOrder;
import org.xml.sax.Attributes;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_finish_3_STest {

    @Test
    public void testFinish() {
        // -----------------------------------------------------------------
        // Arrange – create mocks for the interpretation context hierarchy
        // -----------------------------------------------------------------
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        InterpretationContext ic = mock(InterpretationContext.class);
        when(saxEc.getInterpretationContext()).thenReturn(ic);

        // -----------------------------------------------------------------
        // Arrange – mock the SAX attributes that the <conversionRule> element
        // would provide
        // -----------------------------------------------------------------
        Attributes attrs = mock(Attributes.class);
        when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
        when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.pkg.MyConverter");

        // -----------------------------------------------------------------
        // Act – invoke the normal life‑cycle: begin → finish
        // -----------------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();
        // begin stores the conversionWord and converterClass inside the action
        action.begin(saxEc, "conversionRule", attrs);
        // finish should register the rule with the underlying InterpretationContext
        action.finish(saxEc);

        // -----------------------------------------------------------------
        // Assert – the rule was added exactly once with the expected values
        // -----------------------------------------------------------------
        verify(ic, times(1)).addInstanceConverter("myWord", "my.pkg.MyConverter");

        // -----------------------------------------------------------------
        // Additional scenario: missing conversionWord – finish must do nothing
        // -----------------------------------------------------------------
        // reset mocks to isolate the second scenario
        reset(saxEc, ic, attrs);
        when(saxEc.getInterpretationContext()).thenReturn(ic);
        // conversionWord missing, converterClass present
        when(attrs.getValue(CoreConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
        when(attrs.getValue(CoreConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.pkg.MyConverter");

        // Re‑run the life‑cycle with the incomplete attributes
        action = new ConversionRuleAction();
        action.begin(saxEc, "conversionRule", attrs);
        action.finish(saxEc);

        // No interaction with the InterpretationContext should have happened
        verifyNoInteractions(ic);
    }
}
