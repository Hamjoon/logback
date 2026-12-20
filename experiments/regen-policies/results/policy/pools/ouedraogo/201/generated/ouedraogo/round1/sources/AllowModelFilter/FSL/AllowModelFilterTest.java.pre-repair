package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Helper subclass used to verify that {@code AllowModelFilter}
     * performs a strict class equality check (i.e. does not accept
     * subclasses of the allowed type).
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the test.
    }

    @Test
    public void shouldAcceptWhenModelClassExactlyMatchesAllowedType() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("When the model class matches the allowed type, the filter must return ACCEPT",
                FilterReply.ACCEPT, reply);
    }

    @Test
    public void shouldReturnNeutralWhenModelIsSubclassOfAllowedType() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model subModel = new SubModel();

        FilterReply reply = filter.decide(subModel);
        assertEquals("A subclass should not be considered equal to the allowed type; expect NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void shouldReturnNeutralWhenAllowedTypeIsSubclassButModelIsBaseClass() {
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("When the allowed type is a subclass but the actual model is the base class, expect NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void shouldAcceptWhenBothAllowedTypeAndModelAreSameSubclass() {
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model subModel = new SubModel();

        FilterReply reply = filter.decide(subModel);
        assertEquals("When both allowed type and model are the same subclass, expect ACCEPT",
                FilterReply.ACCEPT, reply);
    }

    @Test
    public void shouldReturnNeutralWhenAllowedTypeIsNull() {
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("A null allowed type cannot match any model class, so the result should be NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test(expected = NullPointerException.class)
    public void shouldThrowNPEWhenModelIsNull() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        // This call is expected to throw NullPointerException because the implementation
        // dereferences the argument (model.getClass()) without a null‑check.
        filter.decide(null);
    }
}
