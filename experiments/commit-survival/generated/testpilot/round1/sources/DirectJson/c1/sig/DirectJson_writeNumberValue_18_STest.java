package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;

public class DirectJson_writeNumberValue_18_STest {

    @Test
    public void testWriteNumberValue() {
        // First scenario: single numeric field
        DirectJson single = new DirectJson();
        single.startObject();
        single.writeNumberValue("age", 42L);
        single.endObject();
        String singleJson = single.toString();
        assertEquals("{\"age\":42}", singleJson);

        // Second scenario: multiple numeric fields, including zero and negative values
        DirectJson multiple = new DirectJson();
        multiple.startObject();
        multiple.writeNumberValue("zero", 0L);
        multiple.writeNumberValue("negative", -7L);
        multiple.writeNumberValue("large", 123456789012345L);
        multiple.endObject();
        String multipleJson = multiple.toString();
        // The order of insertion should be preserved
        assertEquals("{\"zero\":0,\"negative\":-7,\"large\":123456789012345}", multipleJson);
    }
}
