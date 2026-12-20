package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class ChainedModelFilter_deny_3_SBTest {

    // Simple Model implementations for testing
    static class MyModel implements Model { /* no members needed */ }
    static class OtherModel implements Model { /* no members needed */ }

    @Test
    public void testDeny() {
        // Create the filter chain and add a deny rule for MyModel
        ChainedModelFilter filter = new ChainedModelFilter();
        ChainedModelFilter returned = filter.deny(MyModel.class);

        // The method should be fluent – it must return the same instance
        assertSame("deny() should return the same ChainedModelFilter instance", filter, returned);

        // Verify that a MyModel instance is denied
        Model myInstance = new MyModel();
        FilterReply myReply = filter.decide(myInstance);
        assertEquals("MyModel should be denied", FilterReply.DENY, myReply);

        // Verify that a different Model type is not denied (i.e., not DENY)
        Model otherInstance = new OtherModel();
        FilterReply otherReply = filter.decide(otherInstance);
        assertNotEquals("OtherModel should not be denied", FilterReply.DENY, otherReply);
    }
}
