package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.AllowAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.processor.ModelFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive unit tests for {@link AllowAllModelFilter}.
 *
 * The filter is deliberately simple – it always returns {@link FilterReply#ACCEPT}
 * irrespective of the supplied {@link Model}. The tests therefore focus on
 *
 * 1. Verifying the return value for a variety of model instances (including {@code null}).
 * 2. Ensuring the filter does not mutate the model passed to it.
 * 3. Demonstrating that the filter is stateless (multiple invocations behave identically).
 */
public class AllowAllModelFilterTest {

    /**
     * Helper method to create a populated {@link Model} instance.
     */
    private Model createPopulatedModel() {
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        // add a sub‑model to increase complexity
        Model sub = new Model();
        sub.setTag("subTag");
        sub.setLineNumber(7);
        sub.addText("sub text");
        model.addSubModel(sub);
        return model;
    }

    @Test
    public void testDecideReturnsAcceptForNullModel() {
        ModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertSame("Filter should return ACCEPT for null model", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideReturnsAcceptForSimpleModel() {
        Model simple = new Model(); // empty model
        ModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(simple);
        assertSame("Filter should return ACCEPT for a simple model", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideReturnsAcceptForPopulatedModel() {
        Model model = createPopulatedModel();
        ModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(model);
        assertSame("Filter should return ACCEPT for a populated model", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideDoesNotMutateModel() {
        Model original = createPopulatedModel();

        // Capture the state before invoking the filter
        String originalTag = original.getTag();
        int originalLine = original.getLineNumber();
        String originalBody = original.getBodyText();
        boolean originalSkipped = original.isSkipped();
        boolean originalHandled = original.isHandled();
        int subCountBefore = original.getSubModels().size();

        ModelFilter filter = new AllowAllModelFilter();
        filter.decide(original); // invoke filter

        // Verify that none of the observable properties have changed
        assertEquals("Tag must remain unchanged", originalTag, original.getTag());
        assertEquals("Line number must remain unchanged", originalLine, original.getLineNumber());
        assertEquals("Body text must remain unchanged", originalBody, original.getBodyText());
        assertEquals("Skipped flag must remain unchanged", originalSkipped, original.isSkipped());
        assertEquals("Handled flag must remain unchanged", originalHandled, original.isHandled());
        assertEquals("Sub‑model count must remain unchanged", subCountBefore, original.getSubModels().size());
    }

    @Test
    public void testDecideIsStatelessAcrossMultipleCalls() {
        Model model = createPopulatedModel();
        ModelFilter filter = new AllowAllModelFilter();

        // Call decide several times and collect the results
        FilterReply first = filter.decide(model);
        FilterReply second = filter.decide(model);
        FilterReply third = filter.decide(null); // also test with null interleaved

        // All replies must be ACCEPT and must be the same enum instance
        assertSame("First call should return ACCEPT", FilterReply.ACCEPT, first);
        assertSame("Second call should return ACCEPT", FilterReply.ACCEPT, second);
        assertSame("Third call (null model) should return ACCEPT", FilterReply.ACCEPT, third);
    }

    @Test
    public void testDecideWithDuplicatedModel() {
        Model original = createPopulatedModel();
        Model duplicate = Model.duplicate(original);
        ModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(duplicate);
        assertSame("Filter should return ACCEPT for a duplicated model", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideWithModelHavingMarkedAsSkipped() {
        Model model = new Model();
        model.markAsSkipped(); // change internal state
        ModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(model);
        assertSame("Filter should still return ACCEPT even if model is marked as skipped", FilterReply.ACCEPT, reply);
        // Ensure the filter did not unintentionally clear the skipped flag
        assertTrue("Model should remain marked as skipped after filter invocation", model.isSkipped());
    }

    @Test
    public void testDecideWithModelHavingHandledFlag() {
        Model model = new Model();
        model.markAsHandled();
        ModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(model);
        assertSame("Filter should return ACCEPT regardless of handled flag", FilterReply.ACCEPT, reply);
        assertTrue("Handled flag must stay true after filter", model.isHandled());
    }

    @Test
    public void testDecideWithModelHavingNoBodyText() {
        Model model = new Model(); // body text is null / empty by default
        ModelFilter filter = new AllowAllModelFilter();

        FilterReply reply = filter.decide(model);
        assertSame("Filter should return ACCEPT for model with no body text", FilterReply.ACCEPT, reply);
    }

    @Test
    public void testDecideWithModelHavingMultipleSubModels() {
        Model parent = new Model();
        for (int i = 0; i < 5; i++) {
            Model child = new Model();
            child.setTag("child-" + i);
            child.setLineNumber(i);
            child.addText("text-" + i);
            parent.addSubModel(child);
        }

        ModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(parent);
        assertSame("Filter should return ACCEPT for model with many sub‑models", FilterReply.ACCEPT, reply);
        assertThat("Parent should contain exactly 5 sub‑models", parent.getSubModels().size(), Matchers.is(5));
    }
}
