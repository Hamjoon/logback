package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import java.util.Arrays;

/**
 * Tests for {@link DynamicConverter#getOptionList()}.
 */
public class DynamicConverter_getOptionList_6_SBTest {

    /**
     * A concrete subclass of {@link DynamicConverter} that exposes the protected
     * {@code getOptionList()} method and allows us to set the {@code optionList}
     * field directly.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {
        // expose the protected setter for the test
        void setOptionList(List<String> list) {
            this.optionList = list;
        }

        // expose the protected getter for the test
        List<String> exposeGetOptionList() {
            return getOptionList();
        }

        @Override
        public String convert(Object event) {
            // not needed for this test
            return null;
        }
    }

    @Test
    public void testGetOptionList() {
        TestDynamicConverter converter = new TestDynamicConverter();

        // 1. When no option list has been set, the getter should return null.
        assertNull("Option list should be null before it is set", converter.exposeGetOptionList());

        // 2. After setting a non‑empty list, the getter should return the same instance.
        List<String> expected = Arrays.asList("first", "second", "third");
        converter.setOptionList(expected);
        List<String> actual = converter.exposeGetOptionList();

        assertNotNull("Option list should not be null after being set", actual);
        assertSame("Getter should return the exact list instance that was set", expected, actual);
        assertEquals("Getter should return a list with the expected contents", expected, actual);
    }
}
