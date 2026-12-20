package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    /**
     * Verify that {@link AllowAllModelFilter#decide(Model)} always returns
     * {@link FilterReply#ACCEPT} for a normal, non‑null {@link Model}
     * instance and that the model is left untouched.
     */
    @Test
    public void testDecideReturnsAcceptAndDoesNotMutateModel() {
        // --------------------------------------------------------------------
        // Arrange – create a model with a fair amount of state
        // --------------------------------------------------------------------
        Model original = new Model();
        original.setTag("root");
        original.setLineNumber(10);
        original.addText("some body text");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(20);
        child.addText("child text");
        original.addSubModel(child);

        // mark the model as handled to make the state richer
        original.markAsHandled();

        // take a deep copy that we can compare against after the call
        Model snapshot = Model.duplicate(original);

        // --------------------------------------------------------------------
        // Act – invoke the filter
        // --------------------------------------------------------------------
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(original);

        // --------------------------------------------------------------------
        // Assert – the reply must be ACCEPT and the model must be unchanged
        // --------------------------------------------------------------------
        assertSame("Filter must return the ACCEPT constant", FilterReply.ACCEPT, reply);
        assertEquals("Model must remain equal to its snapshot after filtering", snapshot, original);
        // a few spot checks to be extra safe
        assertEquals("root", original.getTag());
        assertEquals(10, original.getLineNumber());
        assertTrue("Model should still be marked as handled", original.isHandled());
        assertEquals(1, original.getSubModels().size());
        assertEquals("child", original.getSubModels().get(0).getTag());
    }

    /**
     * The filter should also return {@code ACCEPT} when the supplied model is {@code null}.
     * The implementation does not dereference the argument, so a NPE must not be thrown.
     */
    @Test
    public void testDecideWithNullModelReturnsAccept() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertSame("Even a null model must result in ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * Repeated invocations on the same model must always yield {@code ACCEPT}
     * and must never alter the model between calls.
     */
    @Test
    public void testRepeatedCallsAreIdempotent() {
        Model model = new Model();
        model.setTag("repeat");
        model.setLineNumber(99);
        model.addText("repeat text");

        AllowAllModelFilter filter = new AllowAllModelFilter();

        // first call
        FilterReply first = filter.decide(model);
        assertSame(FilterReply.ACCEPT, first);

        // capture state after first call
        Model afterFirst = Model.duplicate(model);

        // second call
        FilterReply second = filter.decide(model);
        assertSame(FilterReply.ACCEPT, second);

        // verify state unchanged
        assertEquals(afterFirst, model);
    }

    /**
     * Two independent filter instances must behave identically.
     */
    @Test
    public void testMultipleFilterInstancesAreStateless() {
        Model model = new Model();
        model.setTag("stateless");
        model.setLineNumber(1);
        model.addText("stateless test");

        AllowAllModelFilter filter1 = new AllowAllModelFilter();
        AllowAllModelFilter filter2 = new AllowAllModelFilter();

        FilterReply reply1 = filter1.decide(model);
        FilterReply reply2 = filter2.decide(model);

        assertSame("Both filters must return ACCEPT", FilterReply.ACCEPT, reply1);
        assertSame("Both filters must return ACCEPT", FilterReply.ACCEPT, reply2);
    }

    /**
     * Ensure that the filter does not accidentally change the handling status
     * of a model that is already marked as skipped.
     */
    @Test
    public void testDoesNotChangeSkippedFlag() {
        Model model = new Model();
        model.setTag("skipped");
        model.markAsSkipped(); // put the model into a skipped state

        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(model);

        assertSame(FilterReply.ACCEPT, reply);
        assertTrue("Model must still be reported as skipped after filtering", model.isSkipped());
    }
}
