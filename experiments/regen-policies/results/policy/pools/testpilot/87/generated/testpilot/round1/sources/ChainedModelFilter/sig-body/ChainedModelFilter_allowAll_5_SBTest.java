package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ChainedModelFilter_allowAll_5_SBTest {

    @Test
    public void testAllowAll() throws Exception {
        // create the object under test
        ChainedModelFilter filterChain = new ChainedModelFilter();

        // obtain the private List that holds the model filters
        Field listField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> modelFilters = (List<Object>) listField.get(filterChain);

        int sizeBefore = modelFilters.size();

        // invoke allowAll() and verify the fluent API contract
        ChainedModelFilter returned = filterChain.allowAll();
        assertSame("allowAll() should return the same instance for fluent usage", filterChain, returned);

        // the list must have grown by exactly one element
        assertEquals("modelFilters size should increase by one after allowAll()", sizeBefore + 1, modelFilters.size());

        // the newly added filter must be an instance of the inner AllowAllModelFilter class
        Object addedFilter = modelFilters.get(modelFilters.size() - 1);
        Class<?> innerClass = addedFilter.getClass();
        assertTrue("Added filter should be an AllowAllModelFilter",
                innerClass.getSimpleName().contains("AllowAllModelFilter"));

        // the AllowAllModelFilter must always return FilterReply.ACCEPT for any Model
        Method decideMethod = innerClass.getMethod("decide", Model.class);
        Model dummyModel = Mockito.mock(Model.class);
        FilterReply reply = (FilterReply) decideMethod.invoke(addedFilter, dummyModel);
        assertEquals("AllowAllModelFilter must always return ACCEPT", FilterReply.ACCEPT, reply);
    }
}
