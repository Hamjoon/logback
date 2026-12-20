package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyDefinerBase_booleanAsStr_1_SBTest {

    @Test
    public void testBooleanAsStr() {
        // true should be converted to the string "true"
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));

        // false should be converted to the string "false"
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));

        // Ensure the method never returns null
        assertNotNull(PropertyDefinerBase.booleanAsStr(true));
        assertNotNull(PropertyDefinerBase.booleanAsStr(false));
    }
}
