package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileNamePattern_getPrimaryDateTokenConverter_6_SBTest {

    @Test
    public void testGetPrimaryDateTokenConverter() {
        // a context is required for FileNamePattern construction
        Context context = new ContextBase();

        // -----------------------------------------------------------------
        // 1) Pattern that contains a primary date token (%d) – we expect a
        //    non‑null DateTokenConverter whose isPrimary() flag is true.
        // -----------------------------------------------------------------
        FileNamePattern patternWithDate = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.gz", context);
        DateTokenConverter<?> primaryConverter = patternWithDate.getPrimaryDateTokenConverter();

        assertNotNull("Primary DateTokenConverter should be found when pattern contains %d", primaryConverter);
        assertTrue("The found DateTokenConverter must be marked as primary", primaryConverter.isPrimary());

        // -----------------------------------------------------------------
        // 2) Pattern that does NOT contain any date token – we expect null.
        // -----------------------------------------------------------------
        FileNamePattern patternWithoutDate = new FileNamePattern("log-%i.gz", context);
        assertNull("No DateTokenConverter should be returned when pattern lacks %d",
                patternWithoutDate.getPrimaryDateTokenConverter());
    }
}
