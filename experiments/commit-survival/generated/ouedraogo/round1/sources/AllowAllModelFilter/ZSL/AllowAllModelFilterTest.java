package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    /**
     * The filter should always return {@link FilterReply#ACCEPT} regardless of the
     * supplied {@link Model} instance (including {@code null}).
     */
    @Test
    public void testDecideReturnsAcceptForNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("Filter must return ACCEPT for null model", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that a freshly created {@link Model} is accepted.
     */
    @Test
    public void testDecideReturnsAcceptForSimpleModel() {
        Model model = new Model(); // assume default constructor exists
        AllowAllModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(model);
        assertEquals("Filter must return ACCEPT for a simple model", FilterReply.ACCEPT, reply);
    }

    /**
     * The filter must not mutate the supplied model. This test mutates a model
     * in several ways, records its observable state, invokes the filter and
     * then checks that none of the recorded properties have changed.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        // Build a model with a variety of state
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        Model child = new Model();
        child.setTag("childTag");
        model.addSubModel(child);
        model.markAsHandled(); // change handled flag
        model.markAsSkipped(); // change skipped flag

        // Capture the observable state before invoking the filter
        String originalTag = model.getTag();
        int originalLine = model.getLineNumber();
        String originalBody = model.getBodyText();
        List<Model> originalSubModels = new ArrayList<>(model.getSubModels());
        boolean originalHandled = model.isHandled();
        boolean originalSkipped = model.isSkipped();

        // Apply the filter
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);

        // Verify that the model's state is unchanged
        assertEquals("Tag must remain unchanged after filter", originalTag, model.getTag());
        assertEquals("Line number must remain unchanged after filter", originalLine, model.getLineNumber());
        assertEquals("Body text must remain unchanged after filter", originalBody, model.getBodyText());

        // Sub‑model list should be equal in content and order
        assertEquals("Sub‑model list size must remain unchanged after filter",
                originalSubModels.size(), model.getSubModels().size());
        for (int i = 0; i < originalSubModels.size(); i++) {
            assertSame("Sub‑model instance must remain the same after filter",
                    originalSubModels.get(i), model.getSubModels().get(i));
        }

        assertEquals("Handled flag must remain unchanged after filter", originalHandled, model.isHandled());
        assertEquals("Skipped flag must remain unchanged after filter", originalSkipped, model.isSkipped());
    }

    /**
     * A more complex model (multiple sub‑models, nested tags, etc.) should also
     * be accepted without side effects.
     */
    @Test
    public void testDecideReturnsAcceptForComplexModel() {
        // Root model
        Model root = new Model();
        root.setTag("root");
        root.setLineNumber(1);
        root.addText("root body");

        // First level child
        Model child1 = new Model();
        child1.setTag("child1");
        child1.setLineNumber(2);
        child1.addText("child1 body");
        root.addSubModel(child1);

        // Second level child
        Model child2 = new Model();
        child2.setTag("child2");
        child2.setLineNumber(3);
        child2.addText("child2 body");
        child1.addSubModel(child2);

        // Add another sibling at first level
        Model sibling = new Model();
        sibling.setTag("sibling");
        sibling.setLineNumber(4);
        sibling.addText("sibling body");
        root.addSubModel(sibling);

        // Record a snapshot of the whole hierarchy (tags & line numbers)
        List<String> originalTags = new ArrayList<>();
        List<Integer> originalLines = new ArrayList<>();
        collectModelInfo(root, originalTags, originalLines);

        // Apply filter
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(root);
        assertEquals("Complex model must be accepted", FilterReply.ACCEPT, reply);

        // Verify hierarchy unchanged
        List<String> postTags = new ArrayList<>();
        List<Integer> postLines = new ArrayList<>();
        collectModelInfo(root, postTags, postLines);

        assertEquals("Tags hierarchy must be unchanged after filter", originalTags, postTags);
        assertEquals("Line numbers hierarchy must be unchanged after filter", originalLines, postLines);
    }

    /**
     * Helper method that walks a model tree and records tags and line numbers.
     */
    private void collectModelInfo(Model model, List<String> tags, List<Integer> lines) {
        tags.add(model.getTag());
        lines.add(model.getLineNumber());
        for (Model sub : model.getSubModels()) {
            collectModelInfo(sub, tags, lines);
        }
    }
}
