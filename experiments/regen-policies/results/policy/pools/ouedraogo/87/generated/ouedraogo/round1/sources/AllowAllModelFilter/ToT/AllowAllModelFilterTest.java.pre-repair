package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    /**
     * Expert 1 – basic contract test.
     * The filter must always return {@link FilterReply#ACCEPT} regardless of the supplied model.
     */
    @Test
    public void decide_ShouldAlwaysReturnAccept_ForSimpleModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model(); // plain model, no configuration

        FilterReply reply = filter.decide(model);
        assertEquals("Filter must return ACCEPT for a plain model", FilterReply.ACCEPT, reply);
    }

    /**
     * Expert 2 – robustness test with a {@code null} argument.
     * The implementation does not use the argument, so it should still return ACCEPT
     * and must not throw a {@link NullPointerException}.
     */
    @Test
    public void decide_ShouldReturnAccept_WhenModelIsNull() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(null);
        assertEquals("Filter must return ACCEPT even when the model is null", FilterReply.ACCEPT, reply);
    }

    /**
     * Expert 3 – state‑preservation test.
     * The filter must be side‑effect free: after invoking {@code decide},
     * the supplied model should remain unchanged (tags, line numbers, skipped/handled flags, sub‑models, etc.).
     */
    @Test
    public void decide_ShouldNotMutateModel_StatePreservation() {
        // Build a model with a rich internal state
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        model.markAsHandled();
        model.addSubModel(new Model());

        // Capture the state before the call
        String tagBefore = model.getTag();
        int lineBefore = model.getLineNumber();
        String bodyBefore = model.getBodyText();
        boolean handledBefore = model.isHandled();
        int subModelCountBefore = model.getSubModels().size();

        // Invoke the filter
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(model);
        assertEquals("Filter must still return ACCEPT", FilterReply.ACCEPT, reply);

        // Verify that nothing has changed
        assertEquals("Tag must remain unchanged", tagBefore, model.getTag());
        assertEquals("Line number must remain unchanged", lineBefore, model.getLineNumber());
        assertEquals("Body text must remain unchanged", bodyBefore, model.getBodyText());
        assertEquals("Handled flag must remain unchanged", handledBefore, model.isHandled());
        assertEquals("Sub‑model count must remain unchanged", subModelCountBefore, model.getSubModels().size());
    }

    /**
     * Additional sanity check – calling decide repeatedly yields the same result.
     */
    @Test
    public void decide_MultipleInvocations_ShouldAlwaysReturnAccept() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            assertEquals("Repeated invocation must always return ACCEPT", FilterReply.ACCEPT, filter.decide(model));
        }
    }
}
