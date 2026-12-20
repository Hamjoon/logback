package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    private final AllowAllModelFilter filter = new AllowAllModelFilter();

    /**
     * Verify that the filter always returns {@link FilterReply#ACCEPT}
     * for a freshly created {@link Model} with no state changes.
     */
    @Test
    public void decide_returnsAccept_forNewModel() {
        Model model = new Model();
        assertEquals("Filter should ACCEPT a brand‑new Model", FilterReply.ACCEPT, filter.decide(model));
    }

    /**
     * Verify that the filter returns ACCEPT even when the model is marked as
     * {@code skipped}. The internal state of the model must not influence the
     * filter outcome.
     */
    @Test
    public void decide_returnsAccept_forSkippedModel() {
        Model model = new Model();
        model.markAsSkipped();          // put model into a "skipped" state
        assertTrue("Model should report being skipped", model.isSkipped());
        assertEquals("Filter must still ACCEPT a skipped Model", FilterReply.ACCEPT, filter.decide(model));
    }

    /**
     * Verify that the filter returns ACCEPT for a model that has been marked as
     * {@code handled}. Again, the filter is state‑agnostic.
     */
    @Test
    public void decide_returnsAccept_forHandledModel() {
        Model model = new Model();
        model.markAsHandled();          // put model into a "handled" state
        assertTrue("Model should report being handled", model.isHandled());
        assertEquals("Filter must ACCEPT a handled Model", FilterReply.ACCEPT, filter.decide(model));
    }

    /**
     * Verify that the filter returns ACCEPT for a model that contains sub‑models,
     * body text and a custom tag. This exercises a richer object graph without
     * affecting the filter logic.
     */
    @Test
    public void decide_returnsAccept_forComplexModel() {
        // root model
        Model root = new Model();
        root.setTag("rootTag");
        root.setLineNumber(10);
        root.addText("Root body text");

        // first child
        Model child1 = new Model();
        child1.setTag("child1");
        child1.setLineNumber(20);
        child1.addText("First child text");
        child1.markAsSkipped(); // mix of states

        // second child
        Model child2 = new Model();
        child2.setTag("child2");
        child2.setLineNumber(30);
        child2.addText("Second child text");
        child2.markAsHandled();

        // assemble hierarchy
        root.addSubModel(child1);
        root.addSubModel(child2);

        // sanity checks on the constructed hierarchy
        assertEquals("Root should have exactly two sub‑models", 2, root.getSubModels().size());
        assertTrue("First child must be reported as skipped", child1.isSkipped());
        assertTrue("Second child must be reported as handled", child2.isHandled());

        // the filter must still ACCEPT the complex model
        assertEquals("Filter must ACCEPT a complex Model hierarchy", FilterReply.ACCEPT, filter.decide(root));
    }

    /**
     * Verify that passing {@code null} to {@link AllowAllModelFilter#decide(Model)}
     * does not throw an exception and still returns {@link FilterReply#ACCEPT}.
     * The implementation does not dereference the argument.
     */
    @Test
    public void decide_returnsAccept_forNullModel() {
        assertEquals("Filter should ACCEPT when the input Model is null", FilterReply.ACCEPT, filter.decide(null));
    }

    /**
     * Verify that repeated invocations on the same filter instance always
     * return ACCEPT, demonstrating that the filter is stateless.
     */
    @Test
    public void decide_isStateless_multipleCalls() {
        Model model = new Model();
        for (int i = 0; i < 5; i++) {
            assertEquals("Each call must return ACCEPT", FilterReply.ACCEPT, filter.decide(model));
        }
    }
}
