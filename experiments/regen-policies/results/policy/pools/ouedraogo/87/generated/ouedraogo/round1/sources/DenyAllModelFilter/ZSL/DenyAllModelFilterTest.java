package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Verify that the filter instance implements the ModelFilter interface.
     */
    @Test
    public void testImplementsModelFilter() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        assertTrue("DenyAllModelFilter should be an instance of ModelFilter",
                filter instanceof ModelFilter);
    }

    /**
     * The filter must always return FilterReply.DENY, even when the supplied
     * model is {@code null}.
     */
    @Test
    public void testDecideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("Decide should return DENY for null model", FilterReply.DENY, reply);
    }

    /**
     * The filter must return DENY for a freshly created, untouched Model.
     */
    @Test
    public void testDecideReturnsDenyForNewModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model(); // default model
        FilterReply reply = filter.decide(model);
        assertEquals("Decide should return DENY for a new model", FilterReply.DENY, reply);
    }

    /**
     * The filter must return DENY for a model that has been marked as handled.
     */
    @Test
    public void testDecideReturnsDenyForHandledModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.markAsHandled(); // change internal state
        assertTrue("Model should be marked as handled", model.isHandled());
        FilterReply reply = filter.decide(model);
        assertEquals("Decide should return DENY for a handled model", FilterReply.DENY, reply);
    }

    /**
     * The filter must return DENY for a model that has been marked as skipped.
     */
    @Test
    public void testDecideReturnsDenyForSkippedModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.markAsSkipped(); // change internal state
        assertTrue("Model should be marked as skipped", model.isSkipped());
        FilterReply reply = filter.decide(model);
        assertEquals("Decide should return DENY for a skipped model", FilterReply.DENY, reply);
    }

    /**
     * The filter must return DENY for a model that contains sub‑models and body text.
     */
    @Test
    public void testDecideReturnsDenyForComplexModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        // Parent model
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(10);
        parent.addText("Parent body text");

        // Child model
        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(20);
        child.addText("Child body text");

        // Assemble hierarchy
        parent.addSubModel(child);
        assertEquals("Parent should contain exactly one sub‑model", 1, parent.getSubModels().size());

        // Decision should still be DENY regardless of complexity
        FilterReply reply = filter.decide(parent);
        assertEquals("Decide should return DENY for a complex model hierarchy", FilterReply.DENY, reply);
    }

    /**
     * Ensure that repeated invocations are consistent and stateless.
     */
    @Test
    public void testDecideIsStateless() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertEquals("Repeated decide calls must always return DENY", FilterReply.DENY, reply);
        }
    }
}
