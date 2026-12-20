package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class DynamicConverter_setOptionList_4_STest {

    @Test
    public void testSetOptionList() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not relevant for this test
            }
        };

        // Access the protected field 'optionList' via reflection
        Field optionListField = DynamicConverter.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);

        // Initially the option list should be null
        assertNull("Option list should be null before any call", optionListField.get(converter));

        // Set a non‑empty list and verify the field is updated
        List<String> nonEmpty = Arrays.asList("opt1", "opt2");
        converter.setOptionList(nonEmpty);
        assertSame("Option list should reference the list that was set", nonEmpty, optionListField.get(converter));

        // Set an empty list and verify the field is updated
        List<String> empty = Collections.emptyList();
        converter.setOptionList(empty);
        assertSame("Option list should reference the empty list that was set", empty, optionListField.get(converter));

        // Set null and verify the field becomes null again
        converter.setOptionList(null);
        assertNull("Option list should be null after setting null", optionListField.get(converter));
    }
}
