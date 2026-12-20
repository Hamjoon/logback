package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

public class ChainedModelFilter_allow_2_SBTest {

    // a minimal Model implementation for testing
    static class DummyModel implements Model {
        // no additional behaviour needed
    }

    @Test
    public void testAllow() throws Exception {
        // create the filter under test
        ChainedModelFilter filter = new ChainedModelFilter();

        // invoke the method under test and verify fluent return
        ChainedModelFilter returned = filter.allow(DummyModel.class);
        assertSame("allow() should return the same instance for fluent usage", filter, returned);

        // use reflection to inspect the private list that stores the model filters
        Field listField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<?> modelFilters = (List<?>) listField.get(filter);

        // after a single allow() call the list must contain exactly one element
        assertEquals("modelFilters should contain exactly one filter after one allow()", 1, modelFilters.size());

        // the stored filter must be an AllowModelFilter (inner class of ChainedModelFilter)
        Object allowFilter = modelFilters.get(0);
        String expectedInnerClassName = ChainedModelFilter.class.getName() + "$AllowModelFilter";
        assertEquals("The stored filter should be an AllowModelFilter", expectedInnerClassName, allowFilter.getClass().getName());

        // the AllowModelFilter should keep the allowed type we passed in
        Field typeField = allowFilter.getClass().getDeclaredField("allowedType");
        typeField.setAccessible(true);
        Class<?> allowedType = (Class<?>) typeField.get(allowFilter);
        assertEquals("AllowModelFilter must store the correct allowed type", DummyModel.class, allowedType);
    }
}
