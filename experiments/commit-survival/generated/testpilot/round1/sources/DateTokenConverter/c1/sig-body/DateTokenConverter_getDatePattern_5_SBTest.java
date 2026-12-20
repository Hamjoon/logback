package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.Assert.*;

public class DateTokenConverter_getDatePattern_5_SBTest {

    @Test
    public void testGetDatePattern() {
        // Scenario 1: explicit pattern supplied via options
        DateTokenConverter explicitConverter = new DateTokenConverter();
        List<String> explicitOptions = new ArrayList<>();
        explicitOptions.add("yyyy-MM-dd");
        explicitConverter.setOptionList(explicitOptions);
        explicitConverter.start();
        assertEquals("yyyy-MM-dd", explicitConverter.getDatePattern());

        // Scenario 2: no pattern supplied – should fall back to the default ISO8601 pattern
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.start();
        assertEquals(CoreConstants.ISO8601_PATTERN, defaultConverter.getDatePattern());
    }
}
