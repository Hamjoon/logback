package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ChainedModelFilter_allow_2_STest {

    // a simple Model implementation for testing
    private static class DummyModel implements Model {
        // no additional behavior needed
    }

    @Test
    public void testAllow() throws Exception {
        // create the filter instance
        ChainedModelFilter filter = new ChainedModelFilter();

        // invoke the method under test
        ChainedModelFilter returned = filter.allow(DummyModel.class);

        // the method should return the same instance (fluent API)
        assertSame("allow() should return the same filter instance for chaining", filter, returned);

        // verify that the allowed type has been recorded internally
        // (the implementation stores allowed types in a private field named 'allowedTypes')
        Field allowedTypesField = ChainedModelFilter.class.getDeclaredField("allowedTypes");
        allowedTypesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<? extends Model>> allowedTypes =
                (Collection<Class<? extends Model>>) allowedTypesField.get(filter);

        assertNotNull("allowedTypes collection should not be null", allowedTypes);
        assertTrue("allowedTypes should contain the class passed to allow()", allowedTypes.contains(DummyModel.class));
    }
}
