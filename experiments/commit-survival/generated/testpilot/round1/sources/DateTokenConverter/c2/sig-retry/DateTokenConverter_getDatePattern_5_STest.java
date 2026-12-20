package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.DynamicConverter;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link DateTokenConverter#getDatePattern()}.
 *
 * The test covers the two expected behaviours:
 * <ul>
 *   <li>When no pattern option is supplied the converter should fall back to {@link CoreConstants#DEFAULT_DATE_PATTERN}.</li>
 *   <li>When a pattern option is supplied the converter should return exactly that pattern.</li>
 * </ul>
 */
public class DateTokenConverter_getDatePattern_5_STest {

    @Test
    public void testGetDatePattern() {
        // -----------------------------------------------------------------
        // 1. No option supplied – expect the default pattern from CoreConstants
        // -----------------------------------------------------------------
        DateTokenConverter defaultConverter = new DateTokenConverter();
        // start() triggers option processing; with no options it should keep the default
        defaultConverter.start();
        String defaultPattern = defaultConverter.getDatePattern();
        assertEquals("The default date pattern should be CoreConstants.DEFAULT_DATE_PATTERN",
                CoreConstants.DEFAULT_DATE_PATTERN, defaultPattern);

        // -----------------------------------------------------------------
        // 2. Custom pattern supplied – expect the same pattern to be returned
        // -----------------------------------------------------------------
        DateTokenConverter customConverter = new DateTokenConverter();
        List<String> options = Collections.singletonList("yyyy/MM/dd-HH.mm.ss");
        // The converter inherits setOptionList from its superclass (DynamicConverter)
        customConverter.setOptionList(options);
        customConverter.start();
        String customPattern = customConverter.getDatePattern();
        assertEquals("The custom date pattern should be returned unchanged",
                "yyyy/MM/dd-HH.mm.ss", customPattern);
    }
}
