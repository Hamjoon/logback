package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ChainedModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ChainedModelFilter#deny(Class)}.
 */
public class ChainedModelFilter_deny_3_STest {

    /**
     * Verifies that {@code deny(Class)} adds the supplied type to the deny list.
     * After the call:
     * <ul>
     *   <li>instances of the denied type are filtered out (FilterReply.DENY)</li>
     *   <li>instances of any other type remain unaffected (FilterReply.NEUTRAL)</li>
     * </ul>
     */
    @Test
    public void testDeny() {
        // Arrange: a fresh filter with no deny rules
        ChainedModelFilter filter = new ChainedModelFilter();

        // A generic model that is *not* of the type we will deny
        Model otherModel = Mockito.mock(Model.class);
        assertEquals("Before adding a deny rule the filter should be neutral",
                FilterReply.NEUTRAL, filter.decide(otherModel));

        // Act: add a deny rule for DummyModel
        filter.deny(DummyModel.class);

        // Assert: an instance of DummyModel is denied
        Model dummyInstance = new DummyModel();
        assertEquals("Instances of the denied type must be filtered out",
                FilterReply.DENY, filter.decide(dummyInstance));

        // Assert: other model instances are still neutral
        assertEquals("Instances of other types must remain neutral",
                FilterReply.NEUTRAL, filter.decide(otherModel));
    }

    /**
     * Simple concrete {@link Model} implementation used only for testing.
     */
    private static class DummyModel extends Model {
        // No additional behaviour required for the test.
    }
}
