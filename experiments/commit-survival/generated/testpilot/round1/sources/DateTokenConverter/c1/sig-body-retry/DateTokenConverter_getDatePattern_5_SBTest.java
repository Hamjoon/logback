package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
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
        // When a pattern is supplied explicitly, the converter should return exactly that pattern.
        assertEquals("yyyy-MM-dd", explicitConverter.getDatePattern());

        // Scenario 2: no pattern supplied – should fall back to the default date pattern (yyyy-MM-dd)
        DateTokenConverter defaultConverter = new DateTokenConverter();
        defaultConverter.start();
        // The default pattern used by DateTokenConverter is CoreConstants.DATE_PATTERN.
        assertEquals(CoreConstants.DATE_PATTERN, defaultConverter.getDatePattern());
    }
}
