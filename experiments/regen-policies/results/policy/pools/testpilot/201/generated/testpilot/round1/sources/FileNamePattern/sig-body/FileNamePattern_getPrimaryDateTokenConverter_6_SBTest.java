package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FileNamePattern_getPrimaryDateTokenConverter_6_SBTest {

    @Test
    public void testGetPrimaryDateTokenConverter() {
        // -------------------------------------------------
        // 1) Pattern that contains a primary date token (%d)
        // -------------------------------------------------
        Context ctxWithDate = new ContextBase();
        FileNamePattern patternWithDate = new FileNamePattern("log-%d{yyyy-MM-dd}.%i.log", ctxWithDate);

        // The method should locate the primary DateTokenConverter
        DateTokenConverter<Object> primary = patternWithDate.getPrimaryDateTokenConverter();

        assertNotNull("Primary DateTokenConverter should be found", primary);
        assertThat(primary, instanceOf(DateTokenConverter.class));
        assertTrue("The found DateTokenConverter must be marked as primary", primary.isPrimary());

        // -------------------------------------------------
        // 2) Pattern that does NOT contain any date token
        // -------------------------------------------------
        Context ctxWithoutDate = new ContextBase();
        FileNamePattern patternWithoutDate = new FileNamePattern("log-%i.log", ctxWithoutDate);

        DateTokenConverter<Object> none = patternWithoutDate.getPrimaryDateTokenConverter();

        assertNull("No DateTokenConverter should be found when pattern lacks %d", none);
    }
}
