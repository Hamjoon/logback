package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyModelFilterTest {

    /**
     * Helper subclass used to verify that {@code DenyModelFilter}
     * checks class equality with {@code ==} and not {@code instanceof}.
     */
    private static class SubModel extends Model {
        // No additional behaviour required for the tests
    }

    /**
     * When the model's runtime class is exactly the denied type,
     * {@link DenyModelFilter#decide(Model)} must return {@link FilterReply#DENY}.
     */
    @Test
    public void testDecideDeniesExactType() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model(); // runtime class is Model
        FilterReply reply = filter.decide(model);
        assertEquals("Filter should DENY a model of the exact denied type",
                FilterReply.DENY, reply);
    }

    /**
     * When the model's runtime class differs from the denied type,
     * the filter must return {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralForDifferentType() {
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model(); // not a SubModel
        FilterReply reply = filter.decide(model);
        assertEquals("Filter should be NEUTRAL for a model of a different type",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * A subclass of the denied type must **not** be denied because the
     * implementation uses {@code ==} rather than {@code instanceof}.
     * The expected reply is {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralForSubclass() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model subModel = new SubModel(); // runtime class is SubModel
        FilterReply reply = filter.decide(subModel);
        assertEquals("Filter should be NEUTRAL for a subclass of the denied type",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * Passing {@code null} as the denied model type is allowed by the constructor.
     * In this scenario the filter can never match and must always return NEUTRAL.
     */
    @Test
    public void testConstructorAllowsNullDeniedType() {
        DenyModelFilter filter = new DenyModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals("When deniedModelType is null, filter must return NEUTRAL",
                FilterReply.NEUTRAL, reply);
    }

    /**
     * The {@code decide} method does not guard against a {@code null} model.
     * Supplying {@code null} should therefore raise a {@link NullPointerException}.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsOnNullModel() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }
}
