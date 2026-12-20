package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Basic functionality test: {@link DenyAllModelFilter#decide(Model)} must always return {@link FilterReply#DENY}
     * for a regular (non‑null) {@link Model} instance.
     */
    @Test
    public void testDecideReturnsDenyForNonNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();                // a simple, empty model
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");

        FilterReply reply = filter.decide(model);
        assertEquals("Filter should always return DENY", FilterReply.DENY, reply);
    }

    /**
     * Edge‑case test: the implementation does not dereference the argument, therefore passing {@code null}
     * must also yield {@link FilterReply#DENY} and must not throw an exception.
     */
    @Test
    public void testDecideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        FilterReply reply = filter.decide(null);
        assertEquals("Filter should return DENY even when the model is null", FilterReply.DENY, reply);
    }

    /**
     * Consistency test: multiple invocations (with the same or different model instances) must always
     * return the same {@link FilterReply#DENY} value.
     */
    @Test
    public void testDecideIsConsistentAcrossCalls() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        Model modelA = new Model();
        Model modelB = new Model();
        modelB.setTag("another");
        modelB.addSubModel(new Model());

        // first call
        assertEquals(FilterReply.DENY, filter.decide(modelA));
        // second call with a different model
        assertEquals(FilterReply.DENY, filter.decide(modelB));
        // third call with null
        assertEquals(FilterReply.DENY, filter.decide(null));
        // fourth call again with the first model
        assertEquals(FilterReply.DENY, filter.decide(modelA));
    }

    /**
     * Side‑effect test: the filter must not modify the supplied {@link Model}. After calling {@code decide},
     * the model's observable state (tag, line number, body text, sub‑models) should remain unchanged.
     */
    @Test
    public void testDecideDoesNotMutateModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        Model model = new Model();
        model.setTag("immutableTag");
        model.setLineNumber(100);
        model.addText("immutable body");
        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);

        // Capture state before invoking decide
        String beforeTag = model.getTag();
        int beforeLine = model.getLineNumber();
        String beforeBody = model.getBodyText();
        int beforeSubCount = model.getSubModels().size();

        // Invoke filter
        filter.decide(model);

        // Verify state is unchanged
        assertEquals(beforeTag, model.getTag());
        assertEquals(beforeLine, model.getLineNumber());
        assertEquals(beforeBody, model.getBodyText());
        assertEquals(beforeSubCount, model.getSubModels().size());
    }
}
