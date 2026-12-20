package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link DenyAllModelFilter}.
 *
 * <p>The class under test is deliberately simple – it always returns
 * {@link FilterReply#DENY} regardless of the supplied {@link Model}.  Nevertheless,
 * the test suite explores a variety of scenarios to guarantee that the contract
 * holds even when the input model is complex, mutated, or {@code null}.</p>
 *
 * <p>Only the public API exposed in the problem statement is used; no mocks,
 * no subclassing of library types and no external library calls are introduced.</p>
 */
public class DenyAllModelFilterTest {

    /**
     * Helper to create a moderately populated {@link Model} instance.
     */
    private Model createPopulatedModel() {
        Model model = new Model();

        // Basic properties
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // Sub‑model hierarchy
        Model child1 = new Model();
        child1.setTag("child1");
        child1.setLineNumber(100);
        child1.addText("child1 text");

        Model child2 = new Model();
        child2.setTag("child2");
        child2.setLineNumber(200);
        child2.addText("child2 text");

        List<Model> subModels = new ArrayList<>();
        subModels.add(child1);
        subModels.add(child2);
        // The Model API only provides addSubModel, so we use it iteratively.
        model.addSubModel(child1);
        model.addSubModel(child2);

        // Change handling state
        model.markAsHandled();

        return model;
    }

    @Test
    public void testDecideAlwaysDenyWithSimpleModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model simpleModel = new Model(); // empty model

        FilterReply reply = filter.decide(simpleModel);
        assertSame("The filter must return the constant DENY", FilterReply.DENY, reply);
    }

    @Test
    public void testDecideAlwaysDenyWithComplexModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model complexModel = createPopulatedModel();

        FilterReply reply = filter.decide(complexModel);
        assertSame("Even a populated model must be denied", FilterReply.DENY, reply);
    }

    @Test
    public void testDecideWithNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        // The implementation does not dereference the argument, so null is allowed.
        FilterReply reply = filter.decide(null);
        assertSame("Null model should also be denied", FilterReply.DENY, reply);
    }

    @Test
    public void testMultipleInstancesReturnSameReply() {
        DenyAllModelFilter filter1 = new DenyAllModelFilter();
        DenyAllModelFilter filter2 = new DenyAllModelFilter();

        Model model = new Model();

        assertSame("First instance must return DENY", FilterReply.DENY, filter1.decide(model));
        assertSame("Second instance must also return DENY", FilterReply.DENY, filter2.decide(model));

        // Re‑invoke to ensure idempotence
        assertSame("Repeated calls must stay consistent", FilterReply.DENY, filter1.decide(model));
        assertSame("Repeated calls must stay consistent", FilterReply.DENY, filter2.decide(model));
    }

    @Test
    public void testDecideDoesNotModifyModelState() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = createPopulatedModel();

        // Capture state before calling decide()
        String tagBefore = model.getTag();
        int lineBefore = model.getLineNumber();
        String bodyBefore = model.getBodyText();
        boolean handledBefore = model.isHandled();
        boolean skippedBefore = model.isSkipped();
        List<Model> childrenBefore = new ArrayList<>(model.getSubModels());

        // Invoke the filter
        filter.decide(model);

        // Verify that none of the captured properties changed
        assertEquals("Tag must remain unchanged", tagBefore, model.getTag());
        assertEquals("Line number must remain unchanged", lineBefore, model.getLineNumber());
        assertEquals("Body text must remain unchanged", bodyBefore, model.getBodyText());
        assertEquals("Handled flag must remain unchanged", handledBefore, model.isHandled());
        assertEquals("Skipped flag must remain unchanged", skippedBefore, model.isSkipped());

        // Sub‑model list identity may differ (implementation detail), but content must match
        assertEquals("Sub‑model count must remain unchanged", childrenBefore.size(), model.getSubModels().size());
        for (int i = 0; i < childrenBefore.size(); i++) {
            Model before = childrenBefore.get(i);
            Model after = model.getSubModels().get(i);
            assertEquals("Sub‑model tag must stay the same", before.getTag(), after.getTag());
            assertEquals("Sub‑model line number must stay the same", before.getLineNumber(), after.getLineNumber());
            assertEquals("Sub‑model body text must stay the same", before.getBodyText(), after.getBodyText());
            // No need to recursively check deeper hierarchies for this simple contract test
        }
    }

    @Test
    public void testFilterImplementsModelFilterInterface() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        assertTrue("DenyAllModelFilter must implement ModelFilter",
                filter instanceof ModelFilter);
    }
}
