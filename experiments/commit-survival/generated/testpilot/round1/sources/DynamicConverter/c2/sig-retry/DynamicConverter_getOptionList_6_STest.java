package ch.qos.logback.core.pattern;

import org.junit.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;

public class DynamicConverter_getOptionList_6_STest {

    /**
     * A concrete subclass that simply exposes the protected {@code getOptionList()}
     * method so that it can be exercised from the test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            // Stub implementation – the conversion result is irrelevant for this test.
            return null;
        }

        // expose the protected method
        List<String> exposeGetOptionList() {
            return super.getOptionList();
        }
    }

    @Test
    public void testGetOptionList() {
        TestConverter converter = new TestConverter();

        // Initially the option list should be null (no options have been set)
        assertNull("Option list should be null before any call to setOptionList()", converter.exposeGetOptionList());

        // Prepare a list of options and set it on the converter
        List<String> expected = Arrays.asList("firstOption", "secondOption");
        converter.setOptionList(expected);

        // The getter should now return the exact same list instance that was set
        List<String> actual = converter.exposeGetOptionList();
        assertSame("Option list returned by getOptionList() should be the same instance set via setOptionList()", expected, actual);

        // Verify the contents are as expected
        assertEquals("Option list size should match", 2, actual.size());
        assertEquals("First option should match", "firstOption", actual.get(0));
        assertEquals("Second option should match", "secondOption", actual.get(1));
    }
}
