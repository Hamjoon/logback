package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConversionRuleAction_begin_1_SDTest {

    @Test
    public void testBegin() {
        // ----- arrange -------------------------------------------------------
        // real InterpretationContext backed by a simple Context
        ContextBase context = new ContextBase();
        InterpretationContext ic = new InterpretationContext(context, null);

        // mock SaxEventInterpretationContext to return our real InterpretationContext
        SaxEventInterpretationContext sec = Mockito.mock(SaxEventInterpretationContext.class);
        Mockito.when(sec.getInterpretationContext()).thenReturn(ic);

        // mock Attributes to supply conversionWord and converterClass
        Attributes attrs = Mockito.mock(Attributes.class);
        String conversionWord = "myWord";
        String converterClass = "ch.qos.logback.core.pattern.color.BoldRedCompositeConverter";
        Mockito.when(attrs.getValue(CoreConstants.CONVERSION_WORD)).thenReturn(conversionWord);
        Mockito.when(attrs.getValue(CoreConstants.CONVERTER_CLASS)).thenReturn(converterClass);

        // ----- act -----------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();
        action.begin(sec, "conversionRule", attrs);

        // ----- assert ---------------------------------------------------------
        // The ConversionRuleAction stores a map under the key JoranConstants.CONVERSION_RULES
        @SuppressWarnings("unchecked")
        Map<String, String> ruleMap = (Map<String, String>) ic.getObjectMap()
                .get(JoranConstants.CONVERSION_RULES);
        assertThat("Conversion rule map should have been created", ruleMap, is(notNullValue()));
        assertThat("Map should contain the supplied conversion word",
                ruleMap, hasKey(conversionWord));
        assertThat("Map should map the word to the supplied class name",
                ruleMap.get(conversionWord), equalTo(converterClass));
    }
}
