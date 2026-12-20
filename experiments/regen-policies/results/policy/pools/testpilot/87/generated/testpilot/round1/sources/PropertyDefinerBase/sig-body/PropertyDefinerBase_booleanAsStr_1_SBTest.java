package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyDefinerBase_booleanAsStr_1_SBTest {

    @Test
    public void testBooleanAsStr() {
        // Verify true maps to the string "true"
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));

        // Verify false maps to the string "false"
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }
}
