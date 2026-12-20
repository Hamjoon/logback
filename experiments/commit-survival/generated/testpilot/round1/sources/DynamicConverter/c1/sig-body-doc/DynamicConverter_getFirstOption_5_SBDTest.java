package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DynamicConverter_getFirstOption_5_SBDTest {

    @Test
    public void testGetFirstOption() {
        // Create a concrete instance of the abstract DynamicConverter
        DynamicConverter<Object> converter = new DynamicConverter<Object>() {
            @Override
            public String convert(Object event) {
                return null; // conversion not needed for this test
            }
        };

        // 1. optionList is null (default state) → should return null
        assertThat(converter.getFirstOption(), nullValue());

        // 2. optionList is an empty list → should return null
        converter.setOptionList(Collections.emptyList());
        assertThat(converter.getFirstOption(), nullValue());

        // 3. optionList contains several entries → should return the first one
        List<String> options = Arrays.asList("firstOption", "secondOption", "thirdOption");
        converter.setOptionList(options);
        assertThat(converter.getFirstOption(), equalTo("firstOption"));
    }
}
