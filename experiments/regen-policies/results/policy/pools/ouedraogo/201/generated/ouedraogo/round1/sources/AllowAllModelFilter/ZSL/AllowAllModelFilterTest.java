package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    /**
     * Verify that {@link AllowAllModelFilter#decide(Model)} returns {@link FilterReply#ACCEPT}
     * when the supplied model reference is {@code null}. The implementation does not
     * dereference the argument, so a {@code null} input must be handled gracefully.
     */
    @Test
    public void testDecideReturnsAcceptForNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("Filter should always return ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that the filter returns {@link FilterReply#ACCEPT} for a normal, populated
     * {@link Model} instance.
     */
    @Test
    public void testDecideReturnsAcceptForPopulatedModel() {
        // Build a model with a few properties set
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // Add a child model to increase complexity
        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(100);
        child.addText("child body");
        model.addSubModel(child);

        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(model);
        assertEquals("Filter should always return ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * Ensure that calling {@code decide} does not mutate the supplied {@link Model}
     * in any way. The test duplicates the model before the call and checks that
     * the original and the duplicate remain equal after filtering.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        // Prepare a model with several state‑changing calls
        Model original = new Model();
        original.setTag("originalTag");
        original.setLineNumber(7);
        original.addText("original text");
        original.markAsHandled();          // make it handled
        original.markAsSkipped();         // also mark as skipped (allowed by API)
        original.deepMarkAsSkipped();     // deep skip (no sub‑models yet)

        // Duplicate the model – this gives us a snapshot of the expected state
        Model snapshot = Model.duplicate(original);

        // Invoke the filter
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(original);
        assertEquals("Filter should always return ACCEPT", FilterReply.ACCEPT, reply);

        // Verify that the model after filtering is still equal to the snapshot
        // The Model class overrides equals, so a direct equality check is sufficient.
        assertEquals("Model should remain unchanged after filtering", snapshot, original);
    }

    /**
     * Re‑invoke {@code decide} several times on the same model instance to confirm
     * that the method is stateless and consistently returns {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testMultipleDecideCallsAreConsistent() {
        Model model = new Model();
        model.setTag("repeat");
        model.setLineNumber(1);

        AllowAllModelFilter filter = new AllowAllModelFilter();

        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertEquals("Each call must return ACCEPT", FilterReply.ACCEPT, reply);
        }
    }
}
