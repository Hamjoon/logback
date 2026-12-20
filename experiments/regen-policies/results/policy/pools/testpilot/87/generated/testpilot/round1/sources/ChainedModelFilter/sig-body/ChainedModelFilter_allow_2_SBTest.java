package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests the {@code allow(Class<? extends Model>)} method of {@link ChainedModelFilter}.
 * The test verifies that:
 * <ul>
 *   <li>The method returns the same {@code ChainedModelFilter} instance (fluent API).</li>
 *   <li>An {@code AllowModelFilter} is added to the internal {@code modelFilters} list.</li>
 *   <li>The stored allowed type inside the created {@code AllowModelFilter} matches the
 *       class supplied to {@code allow(..)}.</li>
 * </ul>
 */
public class ChainedModelFilter_allow_2_SBTest {

    // a minimal Model implementation used for the test
    private static class DummyModel implements Model {
        // No behaviour needed for this test
    }

    @Test
    public void testAllow() throws Exception {
        // create the filter under test
        ChainedModelFilter filter = new ChainedModelFilter();

        // invoke the method under test
        ChainedModelFilter returned = filter.allow(DummyModel.class);

        // 1) the method must return the same instance (fluent API)
        assertSame("allow() should return the same ChainedModelFilter instance", filter, returned);

        // 2) inspect the private 'modelFilters' list via reflection
        Field listField = ChainedModelFilter.class.getDeclaredField("modelFilters");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> modelFilters = (List<Object>) listField.get(filter);

        // the list must contain exactly one element after a single call to allow()
        assertEquals("modelFilters should contain one filter after allow()", 1, modelFilters.size());

        Object addedFilter = modelFilters.get(0);
        // the added filter should be an AllowModelFilter (its simple name is expected)
        assertThat("The added filter should be an AllowModelFilter",
                addedFilter.getClass().getSimpleName(),
                Matchers.equalTo("AllowModelFilter"));

        // 3) verify that the AllowModelFilter stores the correct allowed type
        Field typeField = addedFilter.getClass().getDeclaredField("allowedType");
        typeField.setAccessible(true);
        Class<?> storedType = (Class<?>) typeField.get(addedFilter);
        assertSame("AllowModelFilter must store the class passed to allow()", DummyModel.class, storedType);
    }
}
