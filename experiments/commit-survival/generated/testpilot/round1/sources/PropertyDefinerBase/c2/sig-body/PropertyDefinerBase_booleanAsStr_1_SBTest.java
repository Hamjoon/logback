package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyDefinerBase_booleanAsStr_1_SBTest {

    @Test
    public void testBooleanAsStr() {
        // true should be converted to the string "true"
        assertEquals(Boolean.TRUE.toString(), PropertyDefinerBase.booleanAsStr(true));

        // false should be converted to the string "false"
        assertEquals(Boolean.FALSE.toString(), PropertyDefinerBase.booleanAsStr(false));
    }
}
