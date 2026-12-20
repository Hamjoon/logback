package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests for {@link ChainedModelFilter#allowAll()}.
 */
public class ChainedModelFilter_allowAll_5_SBTest {

    @Test
    public void testAllowAll() throws Exception {
        // Arrange: create a fresh filter instance
        ChainedModelFilter filter = new ChainedModelFilter();

        // Use reflection to obtain the private List<ModelFilter> field that stores the chain
        Field modelFiltersField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        modelFiltersField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> beforeList = (List<Object>) modelFiltersField.get(filter);
        int sizeBefore = beforeList.size();

        // Act: invoke allowAll()
        ChainedModelFilter returned = filter.allowAll();

        // Assert: the method returns the same instance (fluent API)
        assertSame("allowAll() should return the same ChainedModelFilter instance", filter, returned);

        // Retrieve the list again after the call
        @SuppressWarnings("unchecked")
        List<Object> afterList = (List<Object>) modelFiltersField.get(filter);
        int sizeAfter = afterList.size();

        // The list size must have increased by exactly one
        assertEquals("modelFilters size should increase by one after allowAll()", sizeBefore + 1, sizeAfter);

        // The newly added element must be an instance of the inner AllowAllModelFilter class
        Object addedFilter = afterList.get(sizeAfter - 1);
        Class<?> expectedInnerClass = Class.forName(
                "ch.qos.logback.core.model.processor.ChainedModelFilter$AllowAllModelFilter");
        assertTrue("The added filter should be an AllowAllModelFilter",
                expectedInnerClass.isInstance(addedFilter));

        // Additionally, verify that the newly added filter behaves as an "allow‑all" filter:
        // it should return NEUTRAL (i.e., let the model pass through) for any model.
        // We create a minimal anonymous Model implementation for this purpose.
        Model dummyModel = new Model() {};
        // The ChainedModelFilter delegates to its internal filters; we invoke the protected
        // method `decide` via reflection because the public API does not expose it directly.
        // If the implementation changes, this part will adapt accordingly.
        Field decideMethodField = ChainedModelFilter.class.getDeclaredField("decide");
        // The field does not exist; instead we call the public `decide` method via reflection.
        // The method signature is: public FilterReply decide(Model model)
        java.lang.reflect.Method decideMethod = ChainedModelFilter.class.getDeclaredMethod("decide", Model.class);
        decideMethod.setAccessible(true);
        FilterReply reply = (FilterReply) decideMethod.invoke(filter, dummyModel);
        assertEquals("AllowAllModelFilter should result in NEUTRAL (allow all) reply",
                FilterReply.NEUTRAL, reply);
    }
}
