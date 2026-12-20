package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Verify that {@code decide(null)} returns {@link FilterReply#DENY}
     * and does not throw a {@link NullPointerException}.
     */
    @Test
    public void decideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertSame("The reply should be the constant DENY", FilterReply.DENY, reply);
    }

    /**
     * Verify that a freshly created {@link Model} (with default state)
     * is always denied.
     */
    @Test
    public void decideReturnsDenyForNewModel() {
        Model model = new Model(); // default instance
        DenyAllModelFilter filter = new DenyAllModelFilter();

        FilterReply reply = filter.decide(model);
        assertSame("The reply should be DENY for a brand‑new model", FilterReply.DENY, reply);
    }

    /**
     * Verify that a {@link Model} that has been mutated (tags, line number,
     * sub‑models, skipped/handled flags) is still denied and remains unchanged
     * after the call.
     */
    @Test
    public void decideDoesNotAlterModelState() {
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);
        model.markAsHandled();   // change internal flags
        model.markAsSkipped();

        // capture snapshot of observable state before filtering
        String tagBefore = model.getTag();
        int lineBefore = model.getLineNumber();
        String bodyBefore = model.getBodyText();
        boolean handledBefore = model.isHandled();
        boolean skippedBefore = model.isSkipped();
        int subCountBefore = model.getSubModels().size();

        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(model);
        assertSame("The reply must still be DENY", FilterReply.DENY, reply);

        // Verify that none of the observable properties changed
        assertEquals(tagBefore, model.getTag());
        assertEquals(lineBefore, model.getLineNumber());
        assertEquals(bodyBefore, model.getBodyText());
        assertEquals(handledBefore, model.isHandled());
        assertEquals(skippedBefore, model.isSkipped());
        assertEquals(subCountBefore, model.getSubModels().size());
    }

    /**
     * Verify that repeated invocations are consistent and stateless.
     */
    @Test
    public void multipleCallsAlwaysReturnDeny() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model1 = new Model();
        Model model2 = new Model();
        model2.setTag("different");

        // first call
        assertSame(FilterReply.DENY, filter.decide(model1));
        // second call with same model
        assertSame(FilterReply.DENY, filter.decide(model1));
        // call with a different model instance
        assertSame(FilterReply.DENY, filter.decide(model2));
        // call with null again
        assertSame(FilterReply.DENY, filter.decide(null));
    }
}
