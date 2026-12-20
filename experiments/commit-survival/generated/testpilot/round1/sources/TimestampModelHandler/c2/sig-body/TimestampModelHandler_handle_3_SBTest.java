package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.ActionUtil.Scope;
import ch.qos.logback.core.joran.spi.InterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class TimestampModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // ----- Arrange -------------------------------------------------------
        // Mock the Logback Context to return a known birth time.
        Context mockContext = Mockito.mock(Context.class);
        long birthTime = 1_234_567_890L; // fixed timestamp
        Mockito.when(mockContext.getBirthTime()).thenReturn(birthTime);

        // Create the handler and inject the mocked Context.
        TimestampModelHandler handler = new TimestampModelHandler();
        handler.setContext(mockContext);   // ModelHandlerBase provides this setter

        // Mock the TimestampModel (the Model instance passed to the handler).
        TimestampModel mockModel = Mockito.mock(TimestampModel.class);
        Mockito.when(mockModel.getKey()).thenReturn("myKey");
        String pattern = "yyyy-MM-dd HH:mm:ss.SSS";
        Mockito.when(mockModel.getDatePattern()).thenReturn(pattern);
        // Ask the handler to use the context birth time as the reference.
        Mockito.when(mockModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
        // Use the LOCAL scope (the most common case).
        Mockito.when(mockModel.getScopeStr()).thenReturn("local");

        // Mock the ModelInterpretationContext and its underlying InterpretationContext.
        ModelInterpretationContext mockInterpretationContext = Mockito.mock(ModelInterpretationContext.class);
        InterpretationContext mockInterpretation = Mockito.mock(InterpretationContext.class);
        Mockito.when(mockInterpretationContext.getInterpretationContext()).thenReturn(mockInterpretation);

        // ----- Act -----------------------------------------------------------
        handler.handle(mockInterpretationContext, mockModel);

        // ----- Assert --------------------------------------------------------
        // Expected formatted value using the same formatter the handler uses.
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String expectedValue = formatter.format(birthTime);

        // Verify that the property was added to the InterpretationContext with the
        // correct key, value and scope (LOCAL → addSubstitutionProperty).
        Mockito.verify(mockInterpretation).addSubstitutionProperty("myKey", expectedValue);
    }
}
