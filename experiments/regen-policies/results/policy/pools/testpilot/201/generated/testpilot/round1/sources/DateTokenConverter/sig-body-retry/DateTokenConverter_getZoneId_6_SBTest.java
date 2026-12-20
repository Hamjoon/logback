package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DateTokenConverter_getZoneId_6_SBTest {

    @Test
    public void testGetZoneId() {
        // ----- Scenario 1: explicit time‑zone supplied -----
        DateTokenConverter explicitTzConverter = new DateTokenConverter();
        List<String> explicitOpts = new ArrayList<>();
        explicitOpts.add("yyyy-MM-dd");               // pattern (required)
        explicitOpts.add("America/Los_Angeles");      // explicit zone id
        explicitTzConverter.setOptionList(explicitOpts);
        explicitTzConverter.start();

        ZoneId expectedExplicit = ZoneId.of("America/Los_Angeles");
        assertEquals("ZoneId should match the explicitly supplied value",
                expectedExplicit, explicitTzConverter.getZoneId());

        // ----- Scenario 2: no time‑zone supplied, default should be used -----
        DateTokenConverter defaultTzConverter = new DateTokenConverter();
        List<String> defaultOpts = new ArrayList<>();
        defaultOpts.add("yyyy-MM-dd"); // only pattern, no zone id
        defaultTzConverter.setOptionList(defaultOpts);
        defaultTzConverter.start();

        // DateTokenConverter falls back to the JVM's default time‑zone when none is supplied.
        ZoneId expectedDefault = ZoneId.systemDefault();
        assertEquals("ZoneId should fall back to the JVM default time‑zone when none is supplied",
                expectedDefault, defaultTzConverter.getZoneId());
    }
}
