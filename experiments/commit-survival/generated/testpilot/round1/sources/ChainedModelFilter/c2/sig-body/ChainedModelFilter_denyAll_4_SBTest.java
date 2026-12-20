package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ChainedModelFilter_denyAll_4_SBTest {

    @Test
    public void testDenyAll() throws Exception {
        // Arrange: create a fresh filter and a dummy model
        ChainedModelFilter filter = new ChainedModelFilter();
        Model dummyModel = Mockito.mock(Model.class);

        // Act: invoke denyAll()
        ChainedModelFilter returned = filter.denyAll();

        // Assert: denyAll() must return the same instance (fluent API)
        assertSame("denyAll() should return the same ChainedModelFilter instance", filter, returned);

        // The actual filtering logic is performed by a private list of ModelFilters.
        // We invoke the public filtering method via reflection to stay independent of the exact method name.
        // Most Logback filters expose a `decide(E event)` method; if the concrete class uses a different
        // name (e.g., `filter`), the reflection will still locate it because we search for a single‑argument
        // method that returns FilterReply.
        Method filteringMethod = null;
        for (Method m : filter.getClass().getMethods()) {
            if (m.getParameterCount() == 1 &&
                Model.class.isAssignableFrom(m.getParameterTypes()[0]) &&
                FilterReply.class.isAssignableFrom(m.getReturnType())) {
                filteringMethod = m;
                break;
            }
        }
        assertNotNull("ChainedModelFilter should expose a public method that takes a Model and returns FilterReply", filteringMethod);

        // Invoke the discovered method
        FilterReply reply = (FilterReply) filteringMethod.invoke(filter, dummyModel);

        // Verify that the reply is DENY, which is the contract of DenyAllModelFilter
        assertEquals("After denyAll(), the filter must deny any model", FilterReply.DENY, reply);
    }
}
