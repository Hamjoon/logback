package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DynamicConverter_getOptionList_6_SBTest {

    /**
     * A concrete subclass of {@link DynamicConverter} that exposes the protected
     * {@code getOptionList()} method via a public wrapper. The abstract {@code convert}
     * method is implemented trivially because it is not needed for this test.
     */
    private static class TestConverter extends DynamicConverter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }

        /** Public wrapper for the protected {@code getOptionList()} method. */
        public List<String> getOptionsPublic() {
            return super.getOptionList();
        }
    }

    @Test
    public void testGetOptionList() throws Exception {
        TestConverter converter = new TestConverter();

        // --------------------------------------------------------------------
        // Scenario 1: optionList is set to a non‑null list via reflection.
        // --------------------------------------------------------------------
        List<String> expected = Arrays.asList("firstOption", "secondOption");
        Field optionListField = DynamicConverter.class.getDeclaredField("optionList");
        optionListField.setAccessible(true);
        optionListField.set(converter, expected);

        List<String> actual = converter.getOptionsPublic();
        // The returned list should be the same instance we injected.
        assertThat("Option list should match the injected list", actual, sameInstance(expected));
        // And its contents should be as expected.
        assertThat(actual, contains("firstOption", "secondOption"));

        // --------------------------------------------------------------------
        // Scenario 2: optionList is explicitly set to null.
        // --------------------------------------------------------------------
        optionListField.set(converter, null);
        assertNull("Option list should be null when the field is cleared", converter.getOptionsPublic());
    }
}
