package ch.qos.logback.core;

import ch.qos.logback.core.PropertyDefinerBase;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.PropertyDefiner;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// ch.qos.logback.core.PropertyDefinerBase
// static protected String booleanAsStr(boolean bool)
public class PropertyDefinerBase_booleanAsStr_1_STest {

    @Test
    public void testBooleanAsStr() {
        // Verify that true is converted to the string "true"
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));

        // Verify that false is converted to the string "false"
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }
}
