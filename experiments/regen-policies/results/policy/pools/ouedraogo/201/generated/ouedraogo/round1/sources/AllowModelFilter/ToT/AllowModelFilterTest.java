package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used for testing.
     */
    private static final class SubModel extends Model {
        // No additional behaviour – we only need a distinct concrete class.
    }

    /**
     * Verify that the filter returns {@link FilterReply#ACCEPT}
     * when the model instance is **exactly** of the allowed type.
     */
    @Test
    public void testDecideAcceptsExactAllowedType() {
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model model = new SubModel();

        FilterReply reply = filter.decide(model);
        assertEquals("Exact allowed type should be ACCEPTed", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that the filter returns {@link FilterReply#NEUTRAL}
     * when the model instance is of a different concrete type.
     */
    @Test
    public void testDecideNeutralForDifferentType() {
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model otherModel = new Model(); // plain Model, not SubModel

        FilterReply reply = filter.decide(otherModel);
        assertEquals("Different type should be NEUTRAL", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that a subclass of the allowed type is **not** accepted.
     * The filter uses strict class equality (==), not {@code instanceof}.
     */
    @Test
    public void testDecideNeutralForSubclassOfAllowedType() {
        // Allowed type is the base Model class.
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model subclassInstance = new SubModel(); // SubModel extends Model

        FilterReply reply = filter.decide(subclassInstance);
        assertEquals("Subclass should be NEUTRAL because class equality is required", FilterReply.NEUTRAL, reply);
    }

    /**
     * Verify that passing {@code null} as the model causes a {@link NullPointerException}.
     * This matches the implementation which dereferences {@code model.getClass()} without a null‑check.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEOnNullModel() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        filter.decide(null);
    }

    /**
     * Verify that when the allowed type itself is {@link Model} and the instance
     * is exactly a {@link Model}, the filter returns {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testDecideAcceptWhenAllowedIsBaseModelAndInstanceIsBaseModel() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("Base Model instance should be ACCEPTed when allowed type is Model", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that two separate filters with different allowed types do not interfere
     * with each other's decisions.
     */
    @Test
    public void testMultipleFiltersIndependence() {
        AllowModelFilter filterForSubModel = new AllowModelFilter(SubModel.class);
        AllowModelFilter filterForModel = new AllowModelFilter(Model.class);

        Model subModel = new SubModel();
        Model baseModel = new Model();

        // SubModel filter
        assertEquals(FilterReply.ACCEPT, filterForSubModel.decide(subModel));
        assertEquals(FilterReply.NEUTRAL, filterForSubModel.decide(baseModel));

        // Model filter
        assertEquals(FilterReply.NEUTRAL, filterForModel.decide(subModel));
        assertEquals(FilterReply.ACCEPT, filterForModel.decide(baseModel));
    }
}
