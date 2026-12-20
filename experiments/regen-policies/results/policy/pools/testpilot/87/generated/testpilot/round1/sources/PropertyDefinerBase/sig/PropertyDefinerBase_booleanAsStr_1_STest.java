package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyDefinerBase_booleanAsStr_1_STest {

    @Test
    public void testBooleanAsStr() {
        // true should be converted to the string "true"
        String trueResult = PropertyDefinerBase.booleanAsStr(true);
        assertEquals("true", trueResult);

        // false should be converted to the string "false"
        String falseResult = PropertyDefinerBase.booleanAsStr(false);
        assertEquals("false", falseResult);
    }
}
