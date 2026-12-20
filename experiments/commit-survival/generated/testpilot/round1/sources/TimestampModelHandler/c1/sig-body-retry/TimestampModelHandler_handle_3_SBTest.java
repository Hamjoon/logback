package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimestampModelHandler_handle_3_SBTest {

    @Test
    public void testHandle() {
        // ----- arrange -------------------------------------------------------
        // mock TimestampModel with valid attributes
        TimestampModel timestampModel = mock(TimestampModel.class);
        when(timestampModel.getKey()).thenReturn("testKey");
        when(timestampModel.getDatePattern()).thenReturn("yyyy-MM-dd");
        when(timestampModel.getTimeReference()).thenReturn(TimestampModel.CONTEXT_BIRTH);
        when(timestampModel.getScopeStr()).thenReturn("local"); // maps to ActionUtil.Scope.LOCAL

        // mock Context – needed for the handler to obtain birth time
        Context context = mock(Context.class);
        long fixedBirthTime = 1_000L; // 1 second after epoch
        when(context.getBirthTime()).thenReturn(fixedBirthTime);

        // mock ModelInterpretationContext – used by ActionUtil.setProperty
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        when(mic.getContext()).thenReturn(context);

        // create the handler – the constructor requires a Context
        TimestampModelHandler handler = new TimestampModelHandler(context);

        // ----- act -----------------------------------------------------------
        handler.handle(mic, timestampModel);

        // ----- assert --------------------------------------------------------
        // compute the expected formatted value
        CachingDateFormatter formatter = new CachingDateFormatter("yyyy-MM-dd");
        String expectedValue = formatter.format(fixedBirthTime);

        // verify that the property was added to the local scope (i.e. addInstanceVariable)
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(mic).addInstanceVariable(keyCaptor.capture(), valueCaptor.capture());

        assertEquals("testKey", keyCaptor.getValue());
        assertEquals(expectedValue, valueCaptor.getValue());

        // ensure that no error was reported
        verify(mic, never()).addError(anyString());
    }
}
