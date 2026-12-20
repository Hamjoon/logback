package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Collection;

/**
 * Tests for {@link ChainedModelFilter#allow(Class)}.
 */
public class ChainedModelFilter_allow_2_STest {

    // a simple Model implementation used only for the test
    private static class DummyModel implements Model {
        // no members needed
    }

    @Test
    public void testAllow() throws Exception {
        // create the filter under test
        ChainedModelFilter filter = new ChainedModelFilter();

        // invoke the method under test
        ChainedModelFilter returned = filter.allow(DummyModel.class);

        // 1. The method must return the same instance (fluent API)
        assertSame("allow() should return the same filter instance for chaining", filter, returned);

        // 2. The allowed type must be stored internally.
        // We look for a Collection field that now contains DummyModel.class.
        boolean found = false;
        for (Field f : filter.getClass().getDeclaredFields()) {
            if (Collection.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                @SuppressWarnings("unchecked")
                Collection<Class<? extends Model>> col = (Collection<Class<? extends Model>>) f.get(filter);
                if (col != null && col.contains(DummyModel.class)) {
                    found = true;
                    break;
                }
            }
        }
        assertTrue("The allowed type should be recorded inside the filter after allow()", found);
    }
}
