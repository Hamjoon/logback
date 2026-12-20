package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AllowAllModelFilterTest {

    /**
     * Basic sanity test – a freshly created Model should be accepted.
     */
    @Test
    public void decide_returnsAccept_forNewModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();

        FilterReply reply = filter.decide(model);
        assertEquals("Filter should always return ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * The filter must return ACCEPT regardless of the state of the Model.
     * This test mutates the Model (tag, line number, text, sub‑model) and
     * verifies that the reply is still ACCEPT and that the Model remains
     * unchanged after the call.
     */
    @Test
    public void decide_returnsAccept_forPopulatedModel_andDoesNotMutateIt() {
        // Prepare a populated model
        Model parent = new Model();
        parent.setTag("parentTag");
        parent.setLineNumber(42);
        parent.addText("some body text");

        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(100);
        child.addText("child text");
        parent.addSubModel(child);

        // Capture state before calling the filter
        String originalTag = parent.getTag();
        int originalLine = parent.getLineNumber();
        String originalBody = parent.getBodyText();
        int originalSubCount = parent.getSubModels().size();
        Model originalFirstSub = parent.getSubModels().get(0);
        String originalChildTag = originalFirstSub.getTag();

        AllowAllModelFilter filter = new AllowAllModelFilter();

        // Call the method under test
        FilterReply reply = filter.decide(parent);

        // Verify the reply
        assertEquals(FilterReply.ACCEPT, reply);

        // Verify that the model's observable state has not changed
        assertEquals(originalTag, parent.getTag());
        assertEquals(originalLine, parent.getLineNumber());
        assertEquals(originalBody, parent.getBodyText());
        assertEquals(originalSubCount, parent.getSubModels().size());
        assertSame(originalFirstSub, parent.getSubModels().get(0));
        assertEquals(originalChildTag, parent.getSubModels().get(0).getTag());
    }

    /**
     * The filter should also accept a duplicated model. The duplicated instance
     * is a deep copy (according to the API contract of {@code Model.duplicate}),
     * but the filter must still return ACCEPT.
     */
    @Test
    public void decide_returnsAccept_forDuplicatedModel() {
        Model original = new Model();
        original.setTag("original");
        original.setLineNumber(1);
        original.addText("original text");

        Model copy = Model.duplicate(original);
        // sanity check that duplicate is not the same reference
        assertNotSame(original, copy);
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(copy);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * The implementation does not dereference the argument, therefore it must
     * also accept a {@code null} model without throwing an exception.
     */
    @Test
    public void decide_returnsAccept_whenModelIsNull() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * Repeated calls should consistently return ACCEPT. This also guards
     * against accidental stateful behaviour inside the filter.
     */
    @Test
    public void decide_isIdempotent_acrossMultipleInvocations() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertEquals("Invocation " + i + " should return ACCEPT", FilterReply.ACCEPT, reply);
        }
    }
}
