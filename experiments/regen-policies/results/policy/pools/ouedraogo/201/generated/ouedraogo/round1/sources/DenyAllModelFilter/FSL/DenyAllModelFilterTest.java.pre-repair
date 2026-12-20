package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Verify that the filter returns {@link FilterReply#DENY} when the
     * supplied {@link Model} reference is {@code null}. The implementation
     * does not perform any null‑check, so it should simply return DENY.
     */
    @Test
    public void testDecideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("Filter must return DENY for null model", FilterReply.DENY, reply);
    }

    /**
     * Verify that the filter returns {@link FilterReply#DENY} for a freshly
     * created, empty {@link Model} instance.
     */
    @Test
    public void testDecideReturnsDenyForEmptyModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model emptyModel = new Model(); // default model
        FilterReply reply = filter.decide(emptyModel);
        assertEquals("Filter must return DENY for an empty model", FilterReply.DENY, reply);
    }

    /**
     * Ensure that calling {@link DenyAllModelFilter#decide(Model)} never
     * mutates the supplied model. The model is populated with a variety of
     * state (tag, line number, body text, sub‑models) before the call and
     * the state is verified after the call.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        // Prepare a model with diverse state
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(7);
        child.addText("child text");
        model.addSubModel(child);

        // Capture the state before filtering
        String beforeTag = model.getTag();
        int beforeLine = model.getLineNumber();
        String beforeBody = model.getBodyText();
        int beforeSubCount = model.getSubModels().size();
        String beforeChildTag = model.getSubModels().get(0).getTag();

        // Apply the filter
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.DENY, reply);

        // Verify that none of the captured properties changed
        assertEquals("Tag must remain unchanged", beforeTag, model.getTag());
        assertEquals("Line number must remain unchanged", beforeLine, model.getLineNumber());
        assertEquals("Body text must remain unchanged", beforeBody, model.getBodyText());
        assertEquals("Number of sub‑models must remain unchanged", beforeSubCount, model.getSubModels().size());
        assertEquals("Child tag must remain unchanged", beforeChildTag,
                model.getSubModels().get(0).getTag());
    }

    /**
     * Verify that repeated invocations always yield {@link FilterReply#DENY}
     * regardless of the model instance supplied.
     */
    @Test
    public void testDecideMultipleCallsConsistent() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model modelA = new Model();
        Model modelB = new Model();
        modelB.setTag("different");

        for (int i = 0; i < 5; i++) {
            assertEquals("Call " + i + " with modelA must return DENY",
                    FilterReply.DENY, filter.decide(modelA));
            assertEquals("Call " + i + " with modelB must return DENY",
                    FilterReply.DENY, filter.decide(modelB));
            assertEquals("Call " + i + " with null must return DENY",
                    FilterReply.DENY, filter.decide(null));
        }
    }

    /**
     * Simple sanity check that {@link DenyAllModelFilter} implements the
     * {@link ModelFilter} interface.
     */
    @Test
    public void testImplementsModelFilter() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        assertTrue("DenyAllModelFilter should be an instance of ModelFilter",
                filter instanceof ModelFilter);
    }
}
