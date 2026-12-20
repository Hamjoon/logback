package ch.qos.logback.core.pattern;

import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class DynamicConverter_setOptionList_4_SBTest {

    @Test
    public void testSetOptionList() throws Exception {
        // Create a concrete instance of the abstract DynamicConverter by
        // providing a minimal implementation of the required abstract method.
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                // The conversion logic is irrelevant for this test.
                return null;
            }
        };

        // Prepare a sample option list
        List<String> expected = Arrays.asList("firstOption", "secondOption");

        // Invoke the method under test
        converter.setOptionList(expected);

        // Use reflection to retrieve the internal field value
        Field optionListField = DynamicConverter.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        Object actual = optionListField.get(converter);

        // Verify that the internal field now references the list we supplied
        assertSame(
                "The optionList field should reference the exact list passed to setOptionList",
                expected,
                actual
        );
    }
}
