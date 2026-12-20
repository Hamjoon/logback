package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify that
     * {@link DenyModelFilter} performs an *exact* class comparison
     * (i.e. it does not use {@code instanceof} semantics).
     */
    private static class SubModel extends Model {
        // No additional behaviour needed for the tests.
    }

    @Test
    public void shouldDenyWhenModelClassMatchesDeniedType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("When the model class equals the denied type, the filter must return DENY",
                FilterReply.DENY, reply);
    }

    @Test
    public void shouldReturnNeutralWhenModelClassDoesNotMatchDeniedType() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // plain Model, not a SubModel

        FilterReply reply = filter.decide(model);
        assertEquals("When the model class differs from the denied type, the filter must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void shouldReturnNeutralWhenModelIsSubclassOfDeniedType() {
        // Denied type is the base Model class
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // subclass instance

        FilterReply reply = filter.decide(subModel);
        assertEquals("Exact class comparison must not treat subclasses as denied", 
                FilterReply.NEUTRAL, reply);
    }

    @Test
    public void shouldDenyWhenSubclassExactlyMatchesDeniedType() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model subModel = new SubModel();

        FilterReply reply = filter.decide(subModel);
        assertEquals("When the subclass exactly matches the denied type, the filter must return DENY",
                FilterReply.DENY, reply);
    }

    @Test
    public void shouldReturnNeutralWhenDeniedTypeIsSubclassButInstanceIsSuperClass() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // super class instance

        FilterReply reply = filter.decide(model);
        assertEquals("A super‑class instance must not be denied when the denied type is a subclass",
                FilterReply.NEUTRAL, reply);
    }

    @Test(expected = NullPointerException.class)
    public void decideShouldThrowNullPointerExceptionWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // should NPE because the implementation calls model.getClass()
    }
}
