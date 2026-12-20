package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

public class DirectJson_writeNumberValue_19_SBTest {

    @Test
    public void testWriteNumberValue() {
        // Create a real DirectJson instance and spy on it so we can verify internal calls
        DirectJson json = Mockito.spy(new DirectJson());

        // The key and numeric value we will write
        String key = "temperature";
        double value = 23.5;

        // Invoke the method under test
        json.writeNumberValue(key, value);

        // Verify the exact sequence of internal helper calls.
        // DirectJson.writeNumberValue internally calls writeString(key) twice,
        // then writeEntrySep(), and finally writeNumber(value).
        InOrder inOrder = Mockito.inOrder(json);
        inOrder.verify(json).writeString(key);      // first call to writeString
        inOrder.verify(json).writeString(key);      // second call to writeString (internal quoting)
        inOrder.verify(json).writeEntrySep();       // separator between key and value
        inOrder.verify(json).writeNumber(value);    // the numeric value itself

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(json);
    }
}
