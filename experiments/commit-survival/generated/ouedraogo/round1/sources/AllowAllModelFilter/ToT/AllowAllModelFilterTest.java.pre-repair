package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AllowAllModelFilterTest {

    /**
     * Expert 1 – Basic functionality.
     * Verify that {@code decide} always returns {@link FilterReply#ACCEPT}
     * for a plain, newly‑created {@link Model} instance.
     */
    @Test
    public void testDecideReturnsAcceptForFreshModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();               // a brand‑new model, no state set

        FilterReply reply = filter.decide(model);

        assertThat("The filter must always ACCEPT", reply, is(FilterReply.ACCEPT));
    }

    /**
     * Expert 2 – Null‑argument handling.
     * The implementation does not dereference the argument, therefore a {@code null}
     * reference must also be accepted without throwing an exception.
     */
    @Test
    public void testDecideAcceptsNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(null); // pass null deliberately

        assertThat("null model should be accepted", reply, is(FilterReply.ACCEPT));
    }

    /**
     * Expert 3 – Non‑mutation guarantee.
     * The filter must never alter the supplied {@link Model}.  This test creates a
     * model with a rich state (tag, line number, body text and a sub‑model),
     * duplicates it, runs the filter and then asserts that the original model
     * is still equal to its duplicate.
     */
    @Test
    public void testDecideDoesNotMutateModelState() {
        // ----- arrange ---------------------------------------------------------
        Model parent = new Model();
        parent.setTag("parentTag");
        parent.setLineNumber(42);
        parent.addText("parent body text");

        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(7);
        child.addText("child body text");
        child.markAsHandled();            // give the child a different internal flag

        parent.addSubModel(child);

        // duplicate the fully‑initialised model – Model.duplicate performs a deep copy
        Model before = Model.duplicate(parent);

        AllowAllModelFilter filter = new AllowAllModelFilter();

        // ----- act -------------------------------------------------------------
        FilterReply reply = filter.decide(parent);

        // ----- assert ----------------------------------------------------------
        assertThat("The filter must always ACCEPT", reply, is(FilterReply.ACCEPT));
        // The model must be unchanged; Model implements a proper equals()
        assertEquals("Model must remain unchanged after filtering", before, parent);
    }

    /**
     * Additional sanity check – repeated invocations are idempotent.
     */
    @Test
    public void testDecideIsIdempotent() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();
        model.setTag("idempotent");
        model.setLineNumber(1);
        model.addText("some text");

        // first call
        FilterReply first = filter.decide(model);
        // second call
        FilterReply second = filter.decide(model);

        assertThat(first, is(FilterReply.ACCEPT));
        assertThat(second, is(FilterReply.ACCEPT));
        assertThat("Both replies must be identical", first, is(second));
    }
}
