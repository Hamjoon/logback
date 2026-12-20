package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.CoreConstants;
import ch.qos.logback.core.joran.event.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;

import static org.mockito.Mockito.*;

public class ConversionRuleAction_begin_1_STest {

    @Test
    public void testBegin() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock the Attributes object to return a valid conversionWord and a
        // converterClass that is guaranteed to exist (java.lang.String).
        Attributes attributes = mock(Attributes.class);
        when(attributes.getValue(CoreConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
        when(attributes.getValue(CoreConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("java.lang.String");

        // Mock the InterpretationContext that the SaxEventInterpretationContext
        // will delegate to.  We only need to verify that addInstanceConverter is
        // called with the expected arguments.
        InterpretationContext ic = mock(InterpretationContext.class);

        // Mock the SaxEventInterpretationContext to return the mocked
        // InterpretationContext.
        SaxEventInterpretationContext saxEc = mock(SaxEventInterpretationContext.class);
        when(saxEc.getInterpretationContext()).thenReturn(ic);

        // Create the action under test.
        ConversionRuleAction action = new ConversionRuleAction();

        // ----- act -----------------------------------------------------------
        action.begin(saxEc, "conversionRule", attributes);

        // ----- assert --------------------------------------------------------
        // Verify that the InterpretationContext received a request to add the
        // conversion rule with the correct word and class.
        verify(ic, times(1)).addInstanceConverter(eq("myWord"), eq(String.class));
    }
}
