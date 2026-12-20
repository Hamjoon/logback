package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.StringWriter;
import java.lang.reflect.Field;

public class DirectJson_writeSep_12_STest {

    @Test
    public void testWriteSep() throws Exception {
        // Arrange: a DirectJson that writes into a StringWriter
        StringWriter writer = new StringWriter();
        DirectJson json = new DirectJson(writer);

        // Access the private flag that controls separator emission
        Field needSepField = DirectJson.class.getDeclaredField("needSep");
        needSepField.setAccessible(true);

        // -----------------------------------------------------------------
        // 1. When the flag is false, writeSep must not emit anything.
        // -----------------------------------------------------------------
        needSepField.setBoolean(json, false);
        json.writeSep();
        assertEquals("Writer should remain empty when needSep is false", "", writer.toString());

        // -----------------------------------------------------------------
        // 2. When the flag is true, writeSep must write a single comma.
        // -----------------------------------------------------------------
        needSepField.setBoolean(json, true);
        json.writeSep();
        assertEquals("Writer should contain a single comma when needSep is true", ",", writer.toString());
    }
}
