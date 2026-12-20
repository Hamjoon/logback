package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DenyAllModelFilter;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import ch.qos.logback.core.model.processor.ModelFilter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit‑4 test suite for {@link DenyAllModelFilter}.
 *
 * <p>The filter is deliberately simple – it must always return
 * {@link FilterReply#DENY} irrespective of the supplied {@link Model}
 * (including {@code null}).  The test cases therefore cover:</p>
 *
 * <ul>
 *   <li>Normal usage with a freshly created {@code Model}.</li>
 *   <li>Invocation with {@code null} to confirm no {@code NullPointerException}
 *       is thrown and the correct reply is still returned.</li>
 *   <li>Assurance that the filter does not mutate the {@code Model}
 *       (state‑preserving behavior).</li>
 *   <li>Repeated invocations to guarantee idempotence.</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied
 * source or the listed dependency signatures are used – no mocking or
 * external APIs.</p>
 */
public class DenyAllModelFilterTest {

    /**
     * The filter under test – a new instance for each test method to avoid
     * accidental state sharing (even though the filter itself is stateless).
     */
    private ModelFilter createFilter() {
        return new DenyAllModelFilter();
    }

    /**
     * Verify that {@code decide} returns {@link FilterReply#DENY}
     * for a regular, non‑null {@link Model}.
     */
    @Test
    public void testDecideAlwaysDeny_WithNonNullModel() {
        ModelFilter filter = createFilter();
        Model model = new Model(); // default, empty model

        // optionally set some state to ensure it is ignored
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");

        FilterReply reply = filter.decide(model);
        assertSame("Filter must return the DENY constant", FilterReply.DENY, reply);
    }

    /**
     * Verify that {@code decide} also returns {@link FilterReply#DENY}
     * when the supplied model is {@code null}.  The implementation does not
     * dereference the argument, so this should succeed without exception.
     */
    @Test
    public void testDecideAlwaysDeny_WithNullModel() {
        ModelFilter filter = createFilter();

        FilterReply reply = filter.decide(null);
        assertSame("Filter must return DENY even for null model", FilterReply.DENY, reply);
    }

    /**
     * Ensure that calling {@code decide} does not modify the provided
     * {@link Model}.  The filter is expected to be side‑effect free.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        ModelFilter filter = createFilter();

        Model model = new Model();
        model.setTag("originalTag");
        model.setLineNumber(7);
        model.addText("original text");
        model.addSubModel(new Model()); // add a child model

        // Capture a snapshot of the model's observable state before filtering
        String originalTag = model.getTag();
        int originalLine = model.getLineNumber();
        String originalBody = model.getBodyText();
        int originalSubCount = model.getSubModels().size();

        // Invoke the filter
        FilterReply reply = filter.decide(model);
        assertSame(FilterReply.DENY, reply);

        // Verify that none of the observable properties changed
        assertEquals("Tag must remain unchanged", originalTag, model.getTag());
        assertEquals("Line number must remain unchanged", originalLine, model.getLineNumber());
        assertEquals("Body text must remain unchanged", originalBody, model.getBodyText());
        assertEquals("Number of sub‑models must remain unchanged",
                originalSubCount, model.getSubModels().size());
    }

    /**
     * Repeated calls to {@code decide} must consistently return the same
     * {@link FilterReply#DENY} instance – confirming idempotence.
     */
    @Test
    public void testDecideIdempotentMultipleCalls() {
        ModelFilter filter = createFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertSame("Each call must return the same DENY constant", FilterReply.DENY, reply);
        }
    }

    /**
     * Demonstrates that the filter works with a complex model containing
     * nested sub‑models and various attributes.  The purpose is to exercise
     * the code path with a richer object graph while still expecting DENY.
     */
    @Test
    public void testDecideWithComplexModelStructure() {
        ModelFilter filter = createFilter();

        Model root = new Model();
        root.setTag("root");
        root.setLineNumber(1);
        root.addText("root body");

        // Build a hierarchy of sub‑models
        for (int i = 0; i < 3; i++) {
            Model child = new Model();
            child.setTag("child-" + i);
            child.setLineNumber(i + 2);
            child.addText("child body " + i);
            root.addSubModel(child);
        }

        // The filter should still deny the whole structure
        FilterReply reply = filter.decide(root);
        assertSame("Complex model must also be denied", FilterReply.DENY, reply);
    }
}
