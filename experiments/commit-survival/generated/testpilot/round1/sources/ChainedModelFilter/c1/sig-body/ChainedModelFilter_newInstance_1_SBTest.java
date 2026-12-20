package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import org.junit.Test;
import static org.junit.Assert.*;

public class ChainedModelFilter_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Obtain two instances via the static factory method
        ChainedModelFilter filter1 = ChainedModelFilter.newInstance();
        ChainedModelFilter filter2 = ChainedModelFilter.newInstance();

        // Verify that each call returns a non‑null object
        assertNotNull("First instance should not be null", filter1);
        assertNotNull("Second instance should not be null", filter2);

        // Verify that the two instances are distinct objects
        assertNotSame("Each call should return a new instance", filter1, filter2);

        // Verify that the returned object's runtime type is exactly ChainedModelFilter
        assertEquals("Returned object should be of type ChainedModelFilter",
                ChainedModelFilter.class, filter1.getClass());
    }
}
