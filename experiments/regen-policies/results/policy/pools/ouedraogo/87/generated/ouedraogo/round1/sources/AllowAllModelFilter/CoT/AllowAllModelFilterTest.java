package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AllowAllModelFilterTest {

    /** 
     * List of public methods in {@link AllowAllModelFilter}:
     * <ul>
     *   <li>FilterReply decide(Model model)</li>
     * </ul>
     */

    /**
     * Basic sanity test – the filter must always return {@link FilterReply#ACCEPT}
     * no matter which {@link Model} instance is supplied.
     */
    @Test
    public void testDecideReturnsAccept() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();               // plain model
        FilterReply reply = filter.decide(model);
        assertEquals("AllowAllModelFilter must always return ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * Edge‑case test – passing a {@code null} reference as the model.
     * The implementation does not dereference the argument, therefore it should
     * still return {@link FilterReply#ACCEPT} without throwing {@link NullPointerException}.
     */
    @Test
    public void testDecideWithNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("Even a null model must result in ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that the filter does **not** mutate the supplied model.
     * The model is populated with a variety of state (tag, line number,
     * body text and a sub‑model). After invoking {@code decide} the state
     * must be unchanged.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        // Build a complex model instance
        Model parent = new Model();
        parent.setTag("parentTag");
        parent.setLineNumber(42);
        parent.addText("parent body");

        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(7);
        child.addText("child body");

        parent.addSubModel(child);

        // Snapshot the observable state
        String originalTag = parent.getTag();
        int originalLine = parent.getLineNumber();
        String originalBody = parent.getBodyText();
        int originalSubCount = parent.getSubModels().size();

        // Apply the filter
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(parent);
        assertEquals(FilterReply.ACCEPT, reply);

        // Verify that none of the observed properties changed
        assertEquals("Tag must remain unchanged", originalTag, parent.getTag());
        assertEquals("Line number must remain unchanged", originalLine, parent.getLineNumber());
        assertEquals("Body text must remain unchanged", originalBody, parent.getBodyText());
        assertEquals("Number of sub‑models must remain unchanged", originalSubCount, parent.getSubModels().size());
    }

    /**
     * Additional edge cases – different model configurations.
     * The filter is exercised with:
     * <ul>
     *   <li>a freshly constructed model (no state)</li>
     *   <li>a model with a very long tag string</li>
     *   <li>a model that has been marked as skipped/handled</li>
     * </ul>
     * In all cases the result must be {@link FilterReply#ACCEPT}.
     */
    @Test
    public void testDecideWithVariousModelConfigurations() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        // 1. Empty model
        Model empty = new Model();
        assertEquals(FilterReply.ACCEPT, filter.decide(empty));

        // 2. Model with a long tag
        Model longTag = new Model();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('x');
        }
        longTag.setTag(sb.toString());
        assertEquals(FilterReply.ACCEPT, filter.decide(longTag));

        // 3. Model that has been marked as skipped and handled
        Model marked = new Model();
        marked.markAsSkipped();
        marked.markAsHandled();
        assertTrue("Model should be marked as skipped", marked.isSkipped());
        assertTrue("Model should be marked as handled", marked.isHandled());
        assertEquals(FilterReply.ACCEPT, filter.decide(marked));
    }
}
