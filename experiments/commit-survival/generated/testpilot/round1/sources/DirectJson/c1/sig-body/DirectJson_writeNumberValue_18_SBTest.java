package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DirectJson_writeNumberValue_18_SBTest {

    @Test
    public void testWriteNumberValue() {
        // Create a real instance and spy on it so we can verify internal calls
        DirectJson json = Mockito.spy(new DirectJson());

        // Invoke the method under test
        json.writeNumberValue("myKey", 9876543210L);

        // Verify that the three helper methods are called with the correct arguments
        InOrder inOrder = Mockito.inOrder(json);
        inOrder.verify(json).writeString("myKey");
        inOrder.verify(json).writeEntrySep();
        inOrder.verify(json).writeNumber(9876543210L);

        // Ensure no other interactions occurred
        Mockito.verifyNoMoreInteractions(json);
    }
}
