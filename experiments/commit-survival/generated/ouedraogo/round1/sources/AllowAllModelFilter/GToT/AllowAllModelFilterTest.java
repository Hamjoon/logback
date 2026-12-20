package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    /**
     * Verify that the {@code decide} method always returns {@link FilterReply#ACCEPT}
     * when a {@code null} model is supplied. The implementation does not dereference
     * the argument, so a {@code NullPointerException} must not be thrown.
     */
    @Test
    public void testDecideReturnsAcceptForNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply result = filter.decide(null);
        assertEquals("Filter should accept null model", FilterReply.ACCEPT, result);
    }

    /**
     * Basic functionality test – a freshly created {@link Model} instance should be
     * accepted.
     */
    @Test
    public void testDecideReturnsAcceptForNewModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model(); // default, untouched model
        FilterReply result = filter.decide(model);
        assertEquals("Filter should accept a new model", FilterReply.ACCEPT, result);
    }

    /**
     * The filter must accept a model that has been marked as *skipped*.
     * This also checks that the filter does **not** change the model's state.
     */
    @Test
    public void testDecideAcceptsSkippedModelWithoutSideEffect() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();
        model.markAsSkipped();               // put model into a skipped state
        boolean wasSkippedBefore = model.isSkipped();

        FilterReply result = filter.decide(model);

        assertEquals("Filter should accept a skipped model", FilterReply.ACCEPT, result);
        assertTrue("Model should still be marked as skipped after filtering",
                model.isSkipped() == wasSkippedBefore);
    }

    /**
     * The filter must accept a model that has been marked as *handled*.
     * Again we verify that no mutation occurs.
     */
    @Test
    public void testDecideAcceptsHandledModelWithoutSideEffect() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();
        model.markAsHandled();               // put model into a handled state
        boolean wasHandledBefore = model.isHandled();

        FilterReply result = filter.decide(model);

        assertEquals("Filter should accept a handled model", FilterReply.ACCEPT, result);
        assertTrue("Model should still be marked as handled after filtering",
                model.isHandled() == wasHandledBefore);
    }

    /**
     * Verify that a model with populated fields (tag, line number, body text,
     * sub‑models) is still accepted and remains unchanged after the call.
     */
    @Test
    public void testDecideAcceptsComplexModelWithoutAlteringIt() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(42);
        parent.addText("parent body");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(99);
        child.addText("child body");

        parent.addSubModel(child);

        // Capture state before filtering
        String parentTag = parent.getTag();
        int parentLine = parent.getLineNumber();
        String parentBody = parent.getBodyText();
        int subModelCount = parent.getSubModels().size();

        FilterReply result = filter.decide(parent);

        assertEquals("Filter should accept a complex model", FilterReply.ACCEPT, result);
        assertEquals("Parent tag must remain unchanged", parentTag, parent.getTag());
        assertEquals("Parent line number must remain unchanged", parentLine, parent.getLineNumber());
        assertEquals("Parent body text must remain unchanged", parentBody, parent.getBodyText());
        assertEquals("Number of sub‑models must remain unchanged", subModelCount, parent.getSubModels().size());
    }
}
