package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Extracted public methods of {@link DenyAllModelFilter}:
     * <ul>
     *   <li> {@code public FilterReply decide(Model model)} </li>
     * </ul>
     */

    /**
     * Basic sanity test – the filter must always return {@link FilterReply#DENY}
     * regardless of the supplied model instance.
     */
    @Test
    public void testDecideReturnsDenyForSimpleModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();               // plain, empty model
        FilterReply reply = filter.decide(model);
        assertEquals("DenyAllModelFilter should always return DENY", FilterReply.DENY, reply);
    }

    /**
     * Edge‑case test – passing {@code null} as the model argument.
     * The implementation does not dereference the argument, so it should still
     * return {@link FilterReply#DENY} without throwing {@link NullPointerException}.
     */
    @Test
    public void testDecideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("DenyAllModelFilter should return DENY even when model is null",
                FilterReply.DENY, reply);
    }

    /**
     * More exhaustive scenario – a model that is fully populated (tags, line
     * numbers, sub‑models, text, and various state flags).  The filter must
     * still return {@link FilterReply#DENY}.
     */
    @Test
    public void testDecideReturnsDenyForComplexModel() {
        // Build a complex model
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(10);
        parent.addText("parent body");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(20);
        child.addText("child body");
        child.markAsHandled();       // change internal state
        child.markAsSkipped();       // change internal state

        parent.addSubModel(child);

        // Verify that the model is indeed in a non‑default state (not required for the filter,
        // but useful for documentation purposes)
        assertTrue("Child should be marked as handled", child.isHandled());
        assertTrue("Child should be marked as skipped", child.isSkipped());

        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(parent);
        assertEquals("Even a fully populated model must be denied",
                FilterReply.DENY, reply);
    }

    /**
     * Idempotence test – calling {@code decide} repeatedly with the same
     * model (or null) must always yield the same result.
     */
    @Test
    public void testDecideIsIdempotent() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            assertEquals("Decide should be idempotent across multiple invocations",
                    FilterReply.DENY, filter.decide(model));
        }

        for (int i = 0; i < 5; i++) {
            assertEquals("Decide should be idempotent when model is null",
                    FilterReply.DENY, filter.decide(null));
        }
    }
}
