package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_openArray_4_STest {

    @Test
    public void testOpenArray() {
        // Test with a non‑null name – should produce "name":[
        DirectJson jsonWithName = new DirectJson();
        jsonWithName.openArray("myArray");
        assertEquals("\"myArray\":[", jsonWithName.getStringBuilder().toString());

        // Test with a null name – should produce just [
        DirectJson jsonWithoutName = new DirectJson();
        jsonWithoutName.openArray(null);
        assertEquals("[", jsonWithoutName.getStringBuilder().toString());
    }
}
