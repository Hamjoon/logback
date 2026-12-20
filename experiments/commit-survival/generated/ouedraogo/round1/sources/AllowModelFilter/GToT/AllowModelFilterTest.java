package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AllowModelFilterTest {

    /** 
     * Simple model that extends {@link Model}. Used to verify that the filter
     * uses exact class comparison (==) and not {@code instanceof}.
     */
    static class SubModel extends Model {
        // No additional behaviour required for the tests
    }

    /**
     * Verify that when the model class exactly matches the allowed type,
     * {@link AllowModelFilter#decide(Model)} returns {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testDecideAcceptsExactMatch() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model(); // exact type Model
        FilterReply reply = filter.decide(model);
        assertThat(reply, is(FilterReply.ACCEPT));
    }

    /**
     * Verify that when the model class does NOT match the allowed type,
     * the filter returns {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralOnDifferentClass() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        SubModel subModel = new SubModel(); // subclass, not exact match
        FilterReply reply = filter.decide(subModel);
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    /**
     * Verify that the filter works correctly when the allowed type is a subclass
     * and the supplied model is of the base class – it should still be {@code NEUTRAL}
     * because the comparison is based on exact class equality.
     */
    @Test
    public void testDecideNeutralWhenAllowedIsSubclassButModelIsBase() {
        AllowModelFilter filter = new AllowModelFilter(SubModel.class);
        Model baseModel = new Model(); // base class, not SubModel
        FilterReply reply = filter.decide(baseModel);
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    /**
     * Verify that passing {@code null} as the model results in a {@link NullPointerException}.
     * The current implementation does not guard against null, so a NPE is expected.
     */
    @Test(expected = NullPointerException.class)
    public void testDecideThrowsNPEOnNullModel() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        filter.decide(null); // should throw NPE
    }

    /**
     * Verify behaviour when the filter is constructed with a {@code null} allowed type.
     * Since the comparison uses {@code ==}, any non‑null model class will never be equal
     * to {@code null}, and the filter should return {@link FilterReply#NEUTRAL}.
     */
    @Test
    public void testDecideNeutralWhenAllowedTypeIsNull() {
        AllowModelFilter filter = new AllowModelFilter(null);
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    /**
     * Verify that the filter is stateless with respect to repeated calls.
     * Calling {@code decide} multiple times with the same model should yield the same result.
     */
    @Test
    public void testDecideIdempotent() {
        AllowModelFilter filter = new AllowModelFilter(Model.class);
        Model model = new Model();
        FilterReply first = filter.decide(model);
        FilterReply second = filter.decide(model);
        assertThat(first, is(FilterReply.ACCEPT));
        assertThat(second, is(FilterReply.ACCEPT));
    }
}
