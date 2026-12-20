package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ModelInterpretationContext_subst_18_SBTest {

    @Test
    public void testSubst() {
        // ----- arrange -------------------------------------------------------
        // Mock the required collaborators
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);

        // Create a real instance and then spy it so we can stub getProperty / verify addError
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);
        ModelInterpretationContext spyMic = Mockito.spy(mic);

        // Stub property lookup – the substitution mechanism will ask the
        // PropertyContainer (i.e., the ModelInterpretationContext) for the value of "myVar".
        Mockito.doReturn("value").when(spyMic).getProperty("myVar");

        // ----- act & assert: normal substitution -------------------------------
        String input = "prefix-${myVar}-suffix";
        String expected = "prefix-value-suffix";
        String actual = spyMic.subst(input);
        assertThat("Variable should be substituted", actual, is(expected));

        // ----- act & assert: null handling --------------------------------------
        assertNull("null input must yield null", spyMic.subst(null));

        // ----- act & assert: malformed variable triggers error handling ----------
        // The string below is deliberately malformed (no closing '}') so that
        // OptionHelper.substVars throws a ScanException.
        String malformed = "bad-${";
        String result = spyMic.subst(malformed);
        // The method must return the original string when an exception occurs.
        assertThat("On error the original string must be returned", result, is(malformed));

        // Verify that addError was called with a message containing the offending input
        Mockito.verify(spyMic).addError(Mockito.contains(malformed), Mockito.any(Exception.class));
    }
}
