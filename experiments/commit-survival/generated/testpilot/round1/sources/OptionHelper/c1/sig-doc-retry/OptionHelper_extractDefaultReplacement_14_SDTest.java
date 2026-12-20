package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_extractDefaultReplacement_14_SDTest {

    @Test
    public void testExtractDefaultReplacement() {
        // null input should yield [null, null]
        String[] result = OptionHelper.extractDefaultReplacement(null);
        assertArrayEquals(new String[]{null, null}, result);

        // key without a default separator should yield [key, null]
        result = OptionHelper.extractDefaultReplacement("myKey");
        assertArrayEquals(new String[]{"myKey", null}, result);

        // key with a default value using the proper ":-" separator should be split correctly
        result = OptionHelper.extractDefaultReplacement("myKey:-defaultValue");
        assertArrayEquals(new String[]{"myKey", "defaultValue"}, result);

        // trailing ":-" means an empty default value
        result = OptionHelper.extractDefaultReplacement("myKey:-");
        assertArrayEquals(new String[]{"myKey", ""}, result);

        // leading ":-" means an empty key part
        result = OptionHelper.extractDefaultReplacement(":-defaultOnly");
        assertArrayEquals(new String[]{"", "defaultOnly"}, result);
    }
}
