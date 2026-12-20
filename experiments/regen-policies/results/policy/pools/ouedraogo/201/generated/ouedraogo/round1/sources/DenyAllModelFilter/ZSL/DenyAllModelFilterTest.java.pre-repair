package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DenyAllModelFilterTest {

    /**
     * Verify that {@link DenyAllModelFilter#decide(Model)} always returns {@link FilterReply#DENY}
     * for a freshly created (empty) Model instance.
     */
    @Test
    public void testDecideReturnsDenyForEmptyModel() {
        // Arrange
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model emptyModel = new Model(); // default, no configuration

        // Act
        FilterReply reply = filter.decide(emptyModel);

        // Assert
        assertEquals("Filter should always return DENY", FilterReply.DENY, reply);
    }

    /**
     * Verify that the filter returns DENY even when the Model contains
     * a tag, line number, sub‑models and body text.
     */
    @Test
    public void testDecideReturnsDenyForPopulatedModel() {
        // Arrange
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");

        // Add a child model
        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(100);
        model.addSubModel(child);

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals(FilterReply.DENY, reply);
        // Ensure the model's data is still intact (the filter must be side‑effect free)
        assertEquals("testTag", model.getTag());
        assertEquals(42, model.getLineNumber());
        assertEquals("some body text", model.getBodyText());
        assertThat(model.getSubModels(), hasSize(1));
        Model retrievedChild = model.getSubModels().get(0);
        assertEquals("childTag", retrievedChild.getTag());
        assertEquals(100, retrievedChild.getLineNumber());
    }

    /**
     * Ensure that invoking {@code decide} does not alter any of the Model's
     * state flags (skipped/handled) or its content.
     */
    @Test
    public void testDecideDoesNotMutateModelState() {
        // Arrange
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.setTag("immutableTag");
        model.setLineNumber(7);
        model.addText("immutable body");
        model.markAsHandled();        // set handled flag
        model.markAsSkipped();        // set skipped flag

        // Capture state before calling decide
        String originalTag = model.getTag();
        int originalLine = model.getLineNumber();
        String originalBody = model.getBodyText();
        boolean wasHandled = model.isHandled();
        boolean wasSkipped = model.isSkipped();

        // Act
        FilterReply reply = filter.decide(model);

        // Assert
        assertEquals(FilterReply.DENY, reply);
        assertEquals(originalTag, model.getTag());
        assertEquals(originalLine, model.getLineNumber());
        assertEquals(originalBody, model.getBodyText());
        assertEquals(wasHandled, model.isHandled());
        assertEquals(wasSkipped, model.isSkipped());
    }

    /**
     * Re‑apply the filter multiple times to the same Model instance to confirm
     * consistent behaviour and absence of hidden side effects.
     */
    @Test
    public void testDecideIdempotentAcrossMultipleCalls() {
        // Arrange
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();
        model.setTag("repeatTag");
        model.setLineNumber(123);
        model.addText("repeat text");

        // Act & Assert
        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertEquals("Iteration " + i + " should return DENY", FilterReply.DENY, reply);
            // Verify model unchanged after each call
            assertEquals("repeatTag", model.getTag());
            assertEquals(123, model.getLineNumber());
            assertEquals("repeat text", model.getBodyText());
        }
    }

    /**
     * Verify that the filter works correctly with a Model that has been duplicated
     * using {@link Model#duplicate(Model)} – the duplicate should be treated
     * exactly the same as the original.
     */
    @Test
    public void testDecideWithDuplicatedModel() {
        // Arrange
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model original = new Model();
        original.setTag("orig");
        original.setLineNumber(1);
        original.addText("original body");
        Model duplicate = Model.duplicate(original);

        // Act
        FilterReply replyOriginal = filter.decide(original);
        FilterReply replyDuplicate = filter.decide(duplicate);

        // Assert
        assertEquals(FilterReply.DENY, replyOriginal);
        assertEquals(FilterReply.DENY, replyDuplicate);
        // Ensure both models retain their data
        assertEquals("orig", original.getTag());
        assertEquals("orig", duplicate.getTag());
        assertEquals(1, original.getLineNumber());
        assertEquals(1, duplicate.getLineNumber());
        assertEquals("original body", original.getBodyText());
        assertEquals("original body", duplicate.getBodyText());
    }
}
