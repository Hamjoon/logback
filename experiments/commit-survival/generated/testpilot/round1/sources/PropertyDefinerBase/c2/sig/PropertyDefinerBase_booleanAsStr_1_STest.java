package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyDefinerBase_booleanAsStr_1_STest {

    @Test
    public void testBooleanAsStr() {
        // Verify that true is converted to the string "true"
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));

        // Verify that false is converted to the string "false"
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }
}
