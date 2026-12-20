package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.contains;   // <-- added import for Mockito's string matcher

public class ConversionRuleAction_begin_1_SBTest {

    @Test
    public void testBegin() {
        /* -------------------------------------------------
         * 1. Happy path – both attributes present, rule is registered
         * ------------------------------------------------- */
        ContextBase ctxHappy = new ContextBase();
        ConversionRuleAction actionHappy = new ConversionRuleAction();
        actionHappy.setContext(ctxHappy);

        Attributes attrsHappy = Mockito.mock(Attributes.class);
        Mockito.when(attrsHappy.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("myWord");
        Mockito.when(attrsHappy.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.pkg.MyConverter");

        SaxEventInterpretationContext ecHappy = Mockito.mock(SaxEventInterpretationContext.class);

        actionHappy.begin(ecHappy, "conversionRule", attrsHappy);

        @SuppressWarnings("unchecked")
        Map<String, String> registryHappy = (Map<String, String>) ctxHappy.getObject(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Registry should have been created", registryHappy);
        assertEquals("my.pkg.MyConverter", registryHappy.get("myWord"));
        Mockito.verify(ecHappy, Mockito.never()).addError(Mockito.anyString());

        /* -------------------------------------------------
         * 2. Missing conversionWord – action should log an error on its own context
         * ------------------------------------------------- */
        ContextBase ctxMissingWord = new ContextBase();
        ConversionRuleAction actionMissingWord = new ConversionRuleAction();
        actionMissingWord.setContext(ctxMissingWord);

        Attributes attrsMissingWord = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingWord.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(null);
        Mockito.when(attrsMissingWord.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn("my.pkg.MyConverter");

        SaxEventInterpretationContext ecMissingWord = Mockito.mock(SaxEventInterpretationContext.class);

        actionMissingWord.begin(ecMissingWord, "conversionRule", attrsMissingWord);

        // No registry should be created
        assertNull("Registry must not be created when conversionWord is missing",
                ctxMissingWord.getObject(CoreConstants.PATTERN_RULE_REGISTRY));

        // The error should be recorded in the context's StatusManager
        StatusManager smMissingWord = ctxMissingWord.getStatusManager();
        List<Status> errorsMissingWord = smMissingWord.getCopyOfStatusList();
        assertThat(errorsMissingWord, hasItem(hasProperty("message", containsString("No 'conversionWord' attribute"))));

        // ec should not receive an error (the code uses addError on the Action itself)
        Mockito.verify(ecMissingWord, Mockito.never()).addError(Mockito.anyString());

        /* -------------------------------------------------
         * 3. Missing converterClass – the interpretation context should receive an error
         * ------------------------------------------------- */
        ContextBase ctxMissingClass = new ContextBase();
        ConversionRuleAction actionMissingClass = new ConversionRuleAction();
        actionMissingClass.setContext(ctxMissingClass);

        Attributes attrsMissingClass = Mockito.mock(Attributes.class);
        Mockito.when(attrsMissingClass.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn("anotherWord");
        Mockito.when(attrsMissingClass.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(null);

        SaxEventInterpretationContext ecMissingClass = Mockito.mock(SaxEventInterpretationContext.class);

        actionMissingClass.begin(ecMissingClass, "conversionRule", attrsMissingClass);

        // Registry must not be created because of the error
        assertNull("Registry must not be created when converterClass is missing",
                ctxMissingClass.getObject(CoreConstants.PATTERN_RULE_REGISTRY));

        // Verify that the interpretation context was notified of the error
        Mockito.verify(ecMissingClass, Mockito.times(1))
                .addError(contains("No 'converterClass' attribute"));

        // The action itself should not have logged an error (it delegates to ec in this branch)
        StatusManager smMissingClass = ctxMissingClass.getStatusManager();
        List<Status> errorsMissingClass = smMissingClass.getCopyOfStatusList();
        assertThat(errorsMissingClass, not(hasItem(hasProperty("message", containsString("No 'converterClass'")))));
    }
}
