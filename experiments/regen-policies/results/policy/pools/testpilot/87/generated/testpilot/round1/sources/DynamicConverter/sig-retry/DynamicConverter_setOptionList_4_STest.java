package ch.qos.logback.core.pattern;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class DynamicConverter_setOptionList_4_STest {

    /**
     * Verify that {@link DynamicConverter#setOptionList(List)} stores the supplied list
     * in the internal {@code optionList} field. The test uses a concrete subclass of
     * {@link DynamicConverter} and reflection to inspect the private field.
     */
    @Test
    public void testSetOptionList() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete instance of DynamicConverter (the class is abstract)
        // --------------------------------------------------------------------
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // No conversion logic needed for this test
                return null;
            }
        };

        // --------------------------------------------------------------------
        // 2. Prepare a sample option list and invoke setOptionList
        // --------------------------------------------------------------------
        List<String> sampleOptions = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(sampleOptions);

        // --------------------------------------------------------------------
        // 3. Use reflection to obtain the (presumably) private field named
        //    "optionList" that DynamicConverter uses to keep the options.
        // --------------------------------------------------------------------
        Field optionListField = DynamicConverter.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> storedOptions = (List<String>) optionListField.get(converter);

        // --------------------------------------------------------------------
        // 4. Verify that the stored list is the same instance (or at least
        //    contains the same elements in the same order) as the one we passed.
        // --------------------------------------------------------------------
        assertNotNull("optionList field should not be null after setOptionList", storedOptions);
        assertEquals("optionList size should match the supplied list size", sampleOptions.size(), storedOptions.size());
        assertEquals("optionList contents should be identical to the supplied list", sampleOptions, storedOptions);
    }
}
