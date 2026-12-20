package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link DateTokenConverter#getDatePattern()}.
 */
public class DateTokenConverter_getDatePattern_5_SBDTest {

    @Test
    public void testGetDatePattern() {
        // -----------------------------------------------------------------
        // 1. When no pattern option is supplied the converter should fall back
        //    to Logback's default date pattern.
        // -----------------------------------------------------------------
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // No options are set – start() should initialise the default pattern.
        defaultConverter.start();
        assertEquals(
                "The default date pattern should be used when no option is given",
                // CoreConstants.DEFAULT_DATE_PATTERN is not available in the
                // version used for the test, so we use the literal value that
                // Logback defines for its default pattern.
                "yyyy-MM-dd HH:mm:ss.SSS",
                defaultConverter.getDatePattern()
        );

        // -----------------------------------------------------------------
        // 2. When a pattern option is supplied the converter must expose the
        //    same pattern via getDatePattern().
        // -----------------------------------------------------------------
        DateTokenConverter customConverter = new DateTokenConverter();
        List<String> option = Collections.singletonList("yyyy-MM-dd_HH-mm-ss");
        // The Converter base class stores the option list; start() will read it.
        customConverter.setOptionList(option);
        customConverter.start();
        assertEquals(
                "The custom date pattern should be returned unchanged",
                "yyyy-MM-dd_HH-mm-ss",
                customConverter.getDatePattern()
        );
    }
}
