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

        // Verify that the returned objects are not null
        assertNotNull("First instance should not be null", filter1);
        assertNotNull("Second instance should not be null", filter2);

        // Verify that each call returns a distinct object
        assertNotSame("Each call to newInstance() should return a new object", filter1, filter2);

        // Verify that the objects are of the expected type
        assertTrue("Returned object should be an instance of ChainedModelFilter", filter1 instanceof ChainedModelFilter);
        assertTrue("Returned object should be an instance of ChainedModelFilter", filter2 instanceof ChainedModelFilter);
    }
}
