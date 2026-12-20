package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AllowAllModelFilterTest {

    /**
     * Verify that the public API of AllowAllModelFilter consists of the expected method.
     */
    @Test
    public void testPublicMethodsSignature() throws NoSuchMethodException {
        // The class should implement ModelFilter and expose one public method: decide(Model)
        java.lang.reflect.Method decideMethod = AllowAllModelFilter.class.getMethod("decide", Model.class);
        assertNotNull(decideMethod);
        assertEquals(FilterReply.class, decideMethod.getReturnType());
    }

    /**
     * Basic functionality test: decide should always return FilterReply.ACCEPT
     * for a normal, non‑null Model instance.
     */
    @Test
    public void testDecideReturnsAcceptForNonNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();               // simple, empty model
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * Edge‑case test: the implementation does not guard against a null argument,
     * therefore it should still return ACCEPT without throwing a NullPointerException.
     */
    @Test
    public void testDecideReturnsAcceptForNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * Ensure that calling decide does not mutate the supplied Model.
     * The filter is meant to be a pure “allow‑all” predicate.
     */
    @Test
    public void testModelUnchangedAfterDecide() {
        // Build a model with a variety of state
        Model subModel = new Model();
        subModel.setTag("sub");
        subModel.setLineNumber(7);
        subModel.addText("sub body");

        Model model = new Model();
        model.setTag("root");
        model.setLineNumber(42);
        model.addText("root body");
        model.addSubModel(subModel);

        // Capture the state before invoking the filter
        String originalTag = model.getTag();
        int originalLine = model.getLineNumber();
        String originalBody = model.getBodyText();
        int originalSubCount = model.getSubModels().size();
        Model originalFirstSub = model.getSubModels().get(0);
        String originalFirstSubTag = originalFirstSub.getTag();

        // Invoke the filter
        AllowAllModelFilter filter = new AllowAllModelFilter();
        filter.decide(model);

        // Verify that none of the observable properties have changed
        assertEquals("Tag should remain unchanged", originalTag, model.getTag());
        assertEquals("Line number should remain unchanged", originalLine, model.getLineNumber());
        assertEquals("Body text should remain unchanged", originalBody, model.getBodyText());
        assertEquals("Number of sub‑models should remain unchanged", originalSubCount, model.getSubModels().size());
        assertEquals("Sub‑model tag should remain unchanged", originalFirstSubTag,
                model.getSubModels().get(0).getTag());
    }

    /**
     * Additional edge case: a model that is already marked as skipped.
     * The filter must still return ACCEPT and must not alter the skipped flag.
     */
    @Test
    public void testDecideWithSkippedModel() {
        Model model = new Model();
        model.markAsSkipped();          // set skipped flag
        assertTrue("Model should be marked as skipped before filter", model.isSkipped());

        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);
        assertTrue("Filter must not change the skipped flag", model.isSkipped());
    }

    /**
     * Verify that the filter behaves identically for a duplicated model instance.
     */
    @Test
    public void testDecideWithDuplicatedModel() {
        Model original = new Model();
        original.setTag("dup");
        original.setLineNumber(123);
        original.addText("duplicate test");

        Model duplicate = Model.duplicate(original);
        assertNotNull(duplicate);
        assertEquals(original.getTag(), duplicate.getTag());
        assertEquals(original.getLineNumber(), duplicate.getLineNumber());
        assertEquals(original.getBodyText(), duplicate.getBodyText());

        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(duplicate);
        assertEquals(FilterReply.ACCEPT, reply);
    }
}
