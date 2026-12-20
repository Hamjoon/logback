package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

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

        // Verify that the three helper methods are called with the correct arguments
        InOrder inOrder = Mockito.inOrder(json);
        inOrder.verify(json).writeString(key);
        inOrder.verify(json).writeEntrySep();
        inOrder.verify(json).writeNumber(value);

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(json);
    }
}
