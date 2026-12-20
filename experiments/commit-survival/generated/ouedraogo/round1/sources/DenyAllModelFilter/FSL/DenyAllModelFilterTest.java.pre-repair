package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    @Test
    public void testDecideAlwaysReturnsDeny_ForSimpleModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model(); // empty model
        assertEquals("Filter should always return DENY", FilterReply.DENY, filter.decide(model));
    }

    @Test
    public void testDecideAlwaysReturnsDeny_ForPopulatedModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        // Build a model with a few properties
        Model parent = new Model();
        parent.setTag("parentTag");
        parent.setLineNumber(42);
        parent.addText("Parent body");

        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(99);
        child.addText("Child body");

        parent.addSubModel(child);
        parent.markAsHandled(); // change internal state

        // Capture state before calling decide
        String originalTag = parent.getTag();
        int originalLine = parent.getLineNumber();
        boolean originalHandled = parent.isHandled();
        int subModelCount = parent.getSubModels().size();

        // Invoke filter
        FilterReply reply = filter.decide(parent);
        assertEquals("Filter should always return DENY", FilterReply.DENY, reply);

        // Verify that the model has not been altered by the filter
        assertEquals("Tag must remain unchanged", originalTag, parent.getTag());
        assertEquals("Line number must remain unchanged", originalLine, parent.getLineNumber());
        assertEquals("Handled flag must remain unchanged", originalHandled, parent.isHandled());
        assertEquals("Sub‑model list must remain unchanged", subModelCount, parent.getSubModels().size());
    }

    @Test
    public void testDecideReturnsDenyWhenModelIsNull() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        // The implementation does not dereference the argument, so null is acceptable
        assertEquals("Filter should return DENY even for null model", FilterReply.DENY, filter.decide(null));
    }

    @Test
    public void testDecideDoesNotMarkModelAsSkippedOrHandled() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        Model model = new Model();
        model.setTag("test");
        model.setLineNumber(1);
        model.markAsHandled();   // set handled flag
        model.markAsSkipped();   // set skipped flag

        // Record flags before filter invocation
        boolean wasHandled = model.isHandled();
        boolean wasSkipped = model.isSkipped();

        // Call filter
        filter.decide(model);

        // Ensure filter has not changed the flags
        assertEquals("Handled flag must stay the same after filter", wasHandled, model.isHandled());
        assertEquals("Skipped flag must stay the same after filter", wasSkipped, model.isSkipped());
    }
}
