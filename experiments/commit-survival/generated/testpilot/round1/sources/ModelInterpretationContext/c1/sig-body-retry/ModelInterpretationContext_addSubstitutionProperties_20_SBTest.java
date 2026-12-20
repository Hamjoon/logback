package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Properties;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_addSubstitutionProperties_20_SBTest {

    @Test
    public void testAddSubstitutionProperties() {
        // ----- case 1: null argument should result in no interaction -----
        Context mockContext1 = mock(Context.class);
        ModelInterpretationContext micNull = Mockito.spy(new ModelInterpretationContext(mockContext1));
        micNull.addSubstitutionProperties(null);
        // verify that addSubstitutionProperty was never invoked
        verify(micNull, never()).addSubstitutionProperty(anyString(), anyString());

        // ----- case 2: non‑null Properties should delegate each entry -----
        Context mockContext2 = mock(Context.class);
        ModelInterpretationContext mic = Mockito.spy(new ModelInterpretationContext(mockContext2));

        Properties props = new Properties();
        props.setProperty("firstKey", "firstValue");
        props.setProperty("secondKey", "secondValue");

        mic.addSubstitutionProperties(props);

        // each key/value pair must be passed to addSubstitutionProperty exactly once
        verify(mic).addSubstitutionProperty("firstKey", "firstValue");
        verify(mic).addSubstitutionProperty("secondKey", "secondValue");

        // total number of invocations must equal the number of entries
        verify(mic, times(2)).addSubstitutionProperty(anyString(), anyString());
    }
}
