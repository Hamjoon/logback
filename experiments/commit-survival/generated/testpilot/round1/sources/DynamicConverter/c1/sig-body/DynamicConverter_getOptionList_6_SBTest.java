package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.Arrays;
import java.lang.reflect.Field;

public class DynamicConverter_getOptionList_6_SBTest {

    @Test
    public void testGetOptionList() throws Exception {
        // Create a minimal concrete subclass of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // not needed for this test
            }
        };

        // Prepare the expected option list
        List<String> expected = Arrays.asList("firstOption", "secondOption");

        // Use reflection to set the protected 'optionList' field
        Field optionListField = DynamicConverter.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        optionListField.set(converter, expected);

        // Invoke the protected getter (accessible because we are in the same package)
        List<String> actual = converter.getOptionList();

        // Verify that the getter returns the exact list we set
        assertSame("The returned list should be the same instance that was set", expected, actual);
        assertEquals("The list should contain exactly two elements", 2, actual.size());
        assertThat("The list contents should match the expected order", actual,
                Matchers.contains("firstOption", "secondOption"));
    }
}
