package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefaultProcessor_getPhaseTwoFilter_5_SBTest {

    @Test
    public void testGetPhaseTwoFilter() throws Exception {
        // Create the required constructor arguments.
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Create an instance of the class under test using the proper constructor.
        DefaultProcessor processor = new DefaultProcessor(context, mic);

        // By contract the field should be null before any initialization.
        assertNull("phaseTwoFilter should be null before it is set", processor.getPhaseTwoFilter());

        // Prepare a dummy filter instance to inject.
        ChainedModelFilter dummyFilter = new ChainedModelFilter();

        // Use reflection to set the private field 'phaseTwoFilter' inside DefaultProcessor.
        Field phaseTwoFilterField = DefaultProcessor.class.getDeclaredField("phaseTwoFilter");
        phaseTwoFilterField.setAccessible(true);
        phaseTwoFilterField.set(processor, dummyFilter);

        // Verify that the getter returns exactly the instance we injected.
        ChainedModelFilter returnedFilter = processor.getPhaseTwoFilter();
        assertSame("getPhaseTwoFilter should return the injected filter instance", dummyFilter, returnedFilter);
    }
}
