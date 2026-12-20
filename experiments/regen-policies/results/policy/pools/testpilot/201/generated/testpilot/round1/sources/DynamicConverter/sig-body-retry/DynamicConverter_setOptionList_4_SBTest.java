package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link DynamicConverter#setOptionList(java.util.List)}.
 */
public class DynamicConverter_setOptionList_4_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code optionList}
     * field via a getter for verification purposes.
     */
    private static class ConcreteDynamicConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not needed for this test
        }

        /**
         * Mirrors the visibility of the original {@code getOptionList()} method
         * in {@link DynamicConverter} (which is {@code protected}) and retrieves
         * the private {@code optionList} field via reflection.
         */
        @Override
        protected List<String> getOptionList() {
            try {
                Field field = DynamicConverter.class.getDeclaredField("optionList");
                field.setAccessible(true);
                @SuppressWarnings("unchecked")
                List<String> value = (List<String>) field.get(this);
                return value;
            } catch (Exception e) {
                throw new RuntimeException("Unable to access optionList field", e);
            }
        }
    }

    @Test
    public void testSetOptionList() {
        // Prepare a mutable list of options
        List<String> options = Arrays.asList("first", "second", "third");

        // Instantiate the concrete subclass
        ConcreteDynamicConverter converter = new ConcreteDynamicConverter();

        // Verify initial state is null
        assertNull("optionList should be null before setOptionList is called", converter.getOptionList());

        // Set the option list
        converter.setOptionList(options);

        // Verify that the internal field now references the same list instance
        assertSame("optionList should reference the exact list passed to setOptionList", options, converter.getOptionList());

        // Verify content equality as an extra safety net
        assertEquals("optionList contents should match the supplied list", options, converter.getOptionList());

        // Test that passing null clears the field
        converter.setOptionList(null);
        assertNull("optionList should be null after setting null", converter.getOptionList());
    }
}
