package ch.qos.logback.core.model.processor;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.model.processor.DefaultProcessor;
import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefaultProcessor_getPhaseTwoFilter_5_SBTest {

    @Test
    public void testGetPhaseTwoFilter() throws Exception {
        // Create an instance of the class under test.
        DefaultProcessor processor = new DefaultProcessor();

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
