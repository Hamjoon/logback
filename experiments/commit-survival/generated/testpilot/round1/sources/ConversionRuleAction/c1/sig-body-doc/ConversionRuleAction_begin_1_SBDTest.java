package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class ConversionRuleAction_begin_1_SBDTest {

    @Test
    public void testBegin() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock the Context that the Action will use
        Context mockContext = mock(Context.class);
        // a simple backing map to emulate Context's object store
        Map<String, Object> contextStore = new HashMap<>();
        // getObject returns whatever is stored under the key (or null)
        when(mockContext.getObject(anyString())).thenAnswer(new Answer<Object>() {
            @Override
            public Object answer(InvocationOnMock invocation) {
                String key = invocation.getArgument(0);
                return contextStore.get(key);
            }
        });
        // putObject stores the value under the key
        doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) {
                String key = invocation.getArgument(0);
                Object value = invocation.getArgument(1);
                contextStore.put(key, value);
                return null;
            }
        }).when(mockContext).putObject(anyString(), any());

        // Mock the SaxEventInterpretationContext – we only need to verify that
        // no error is added to it.
        SaxEventInterpretationContext mockEc = mock(SaxEventInterpretationContext.class);

        // Mock the Attributes that carry the conversionWord and converterClass
        Attributes mockAttrs = mock(Attributes.class);
        String conversionWord = "foo";
        String converterClass = "com.example.FooConverter";
        when(mockAttrs.getValue(JoranConstants.CONVERSION_WORD_ATTRIBUTE)).thenReturn(conversionWord);
        when(mockAttrs.getValue(JoranConstants.CONVERTER_CLASS_ATTRIBUTE)).thenReturn(converterClass);

        // Create the action under test and inject the mocked Context
        ConversionRuleAction action = new ConversionRuleAction();
        action.setContext(mockContext);

        // ----- Act -----------------------------------------------------------
        action.begin(mockEc, "conversionRule", mockAttrs);

        // ----- Assert --------------------------------------------------------
        // Verify that no error was reported to the interpretation context
        verify(mockEc, never()).addError(anyString());

        // Retrieve the rule registry that the action should have created/updated
        @SuppressWarnings("unchecked")
        Map<String, String> ruleRegistry = (Map<String, String>) contextStore.get(CoreConstants.PATTERN_RULE_REGISTRY);
        assertNotNull("Pattern rule registry should have been created", ruleRegistry);
        assertEquals("Converter class should be registered for the conversion word",
                converterClass, ruleRegistry.get(conversionWord));

        // Additionally, ensure that the internal error flag of the action is false.
        // The field 'inError' is protected in ActionBase, so we access it via reflection.
        boolean inError = (boolean) java.lang.reflect.Field.class
                .cast(ActionBase.class.getDeclaredField("inError"))
                .setAccessible(true);
        java.lang.reflect.Field f = ActionBase.class.getDeclaredField("inError");
        f.setAccessible(true);
        assertFalse("Action should not be in error state after successful begin", f.getBoolean(action));
    }
}
