package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.util.Map;

import static org.junit.Assert.*;

public class ConversionRuleAction_begin_1_STest {

    @Test
    public void testBegin() {
        // -----------------------------------------------------------------
        // Prepare a real Context and the SaxEventInterpretationContext that
        // the action will operate on.
        // -----------------------------------------------------------------
        ContextBase context = new ContextBase();
        SaxEventInterpretationContext saxEc = new SaxEventInterpretationContext(context);

        // -----------------------------------------------------------------
        // Build the XML attributes that mimic:
        // <conversionRule conversionWord="myWord"
        //                 converterClass="ch.qos.logback.core.pattern.color.BoldCompositeConverter"/>
        // -----------------------------------------------------------------
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", CoreConstants.CONVERSION_WORD_ATTRIBUTE, "CDATA", "myWord");
        attrs.addAttribute("", "", CoreConstants.CONVERTER_CLASS_ATTRIBUTE, "CDATA",
                "ch.qos.logback.core.pattern.color.BoldCompositeConverter");

        // -----------------------------------------------------------------
        // Initialise the action and invoke the method under test.
        // -----------------------------------------------------------------
        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(context);
        action.begin(saxEc, "conversionRule", attrs);

        // -----------------------------------------------------------------
        // Verify that the conversion rule has been stored in the interpretation
        // context's object map under the JoranConstants.CONVERSION_RULE_REGISTRY key.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<String, String> ruleMap = (Map<String, String>)
                saxEc.getInterpretationContext().getObjectMap()
                        .get(JoranConstants.CONVERSION_RULE_REGISTRY);

        assertNotNull("Conversion rule registry should have been created", ruleMap);
        assertTrue("Registry should contain the declared conversion word",
                ruleMap.containsKey("myWord"));
        assertEquals("Registry should map the word to the supplied class name",
                "ch.qos.logback.core.pattern.color.BoldCompositeConverter",
                ruleMap.get("myWord"));
    }
}
