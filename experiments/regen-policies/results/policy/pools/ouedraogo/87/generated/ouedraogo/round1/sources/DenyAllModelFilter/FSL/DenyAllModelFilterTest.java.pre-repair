package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Verify that {@link DenyAllModelFilter#decide(Model)} always returns {@link FilterReply#DENY}
     * for a freshly created {@link Model} instance.
     */
    @Test
    public void testDecideReturnsDenyForNewModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("The filter must always return DENY", FilterReply.DENY, reply);
    }

    /**
     * Verify that the filter returns DENY for a model that has been heavily mutated.
     * The method must not depend on any internal state of the model.
     */
    @Test
    public void testDecideReturnsDenyForConfiguredModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        model.markAsHandled();
        model.markAsSkipped(); // both flags can be set; the filter should ignore them

        // add a few sub‑models
        Model child1 = new Model();
        child1.setTag("child1");
        Model child2 = new Model();
        child2.setTag("child2");
        model.addSubModel(child1);
        model.addSubModel(child2);

        FilterReply reply = filter.decide(model);
        assertEquals("Even a fully populated model must be denied", FilterReply.DENY, reply);
    }

    /**
     * The contract of {@link ModelFilter#decide(Model)} does not forbid a {@code null}
     * argument. The implementation of {@code DenyAllModelFilter} does not dereference
     * the argument, therefore it should safely return DENY for {@code null}.
     */
    @Test
    public void testDecideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("Null model must be denied as well", FilterReply.DENY, reply);
    }

    /**
     * Ensure that invoking {@code decide} does not mutate the supplied model.
     * The method is expected to be side‑effect free.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        Model model = new Model();
        model.setTag("immutable");
        model.setLineNumber(7);
        model.addText("original text");
        model.markAsHandled();

        Model child = new Model();
        child.setTag("child");
        model.addSubModel(child);

        // Capture state before the call
        String beforeTag = model.getTag();
        int beforeLine = model.getLineNumber();
        String beforeBody = model.getBodyText();
        boolean beforeHandled = model.isHandled();
        boolean beforeSkipped = model.isSkipped();
        List<Model> beforeSubModels = new ArrayList<>(model.getSubModels());

        // Invoke the filter
        filter.decide(model);

        // Verify that every observable property is unchanged
        assertEquals("Tag must remain unchanged", beforeTag, model.getTag());
        assertEquals("Line number must remain unchanged", beforeLine, model.getLineNumber());
        assertEquals("Body text must remain unchanged", beforeBody, model.getBodyText());
        assertEquals("Handled flag must remain unchanged", beforeHandled, model.isHandled());
        assertEquals("Skipped flag must remain unchanged", beforeSkipped, model.isSkipped());
        assertEquals("Sub‑model list must remain unchanged (size)", beforeSubModels.size(), model.getSubModels().size());
        assertEquals("Sub‑model list must remain unchanged (content)", beforeSubModels, model.getSubModels());
    }

    /**
     * Repeated calls must consistently return DENY.
     */
    @Test
    public void testRepeatedCallsAlwaysReturnDeny() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            assertEquals("Call #" + i + " must return DENY", FilterReply.DENY, filter.decide(model));
        }
    }
}
