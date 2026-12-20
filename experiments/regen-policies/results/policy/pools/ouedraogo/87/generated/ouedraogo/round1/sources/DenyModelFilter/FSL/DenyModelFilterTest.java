package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DenyModelFilterTest {

    /**
     * Simple concrete subclass of {@link Model} used to verify that
     * {@link DenyModelFilter} only denies models whose runtime class is
     * *exactly* the one supplied to the filter (i.e. no subclass matching).
     */
    private static class SubModel extends Model {
        // No extra behaviour required for the tests
    }

    /**
     * A second level subclass to test the “exact class” rule more thoroughly.
     */
    private static class SubSubModel extends SubModel {
        // No extra behaviour required for the tests
    }

    @Test
    public void shouldDenyWhenModelClassMatchesExactly() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertThat("Filter must return DENY for a model of the exact denied type",
                reply, is(FilterReply.DENY));
    }

    @Test
    public void shouldReturnNeutralWhenModelClassDoesNotMatch() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        SubModel subModel = new SubModel();

        FilterReply reply = filter.decide(subModel);
        assertThat("Filter must return NEUTRAL for a model whose class differs from the denied type",
                reply, is(FilterReply.NEUTRAL));
    }

    @Test
    public void shouldDenyOnlyForSpecifiedSubclassAndNotForItsChildren() {
        // Deny only SubModel instances, not SubSubModel instances
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        SubModel subModel = new SubModel();
        SubSubModel subSubModel = new SubSubModel();

        FilterReply replyForSub = filter.decide(subModel);
        FilterReply replyForSubSub = filter.decide(subSubModel);

        assertThat("SubModel must be denied", replyForSub, is(FilterReply.DENY));
        assertThat("SubSubModel must be neutral because its class is not exactly SubModel",
                replyForSubSub, is(FilterReply.NEUTRAL));
    }

    @Test
    public void shouldReturnNeutralWhenDeniedClassIsDifferentFromModelClass() {
        // Deny SubModel, pass a plain Model – should be neutral
        DenyModelFilter filter = new DenyModelFilter(SubModel.class);
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertThat(reply, is(FilterReply.NEUTRAL));
    }

    @Test(expected = NullPointerException.class)
    public void shouldThrowNullPointerExceptionWhenModelIsNull() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        filter.decide(null); // Expected NPE because filter accesses model.getClass()
    }

    @Test
    public void filterIsStatelessAndReusable() {
        DenyModelFilter filter = new DenyModelFilter(Model.class);
        Model first = new Model();
        Model second = new Model();

        // First call – DENY
        assertThat(filter.decide(first), is(FilterReply.DENY));
        // Second call – also DENY (no internal state change)
        assertThat(filter.decide(second), is(FilterReply.DENY));
    }
}
