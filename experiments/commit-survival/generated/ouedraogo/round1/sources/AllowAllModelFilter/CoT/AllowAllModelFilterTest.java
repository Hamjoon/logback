package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AllowAllModelFilterTest {

    // ------------------------------------------------------------------------
    // Public method extraction
    // ------------------------------------------------------------------------
    // Method: public FilterReply decide(Model model)

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    /**
     * Verify that {@link AllowAllModelFilter#decide(Model)} returns
     * {@link FilterReply#ACCEPT} when a {@code null} model is supplied.
     * The implementation does not dereference the argument, so no NPE should be thrown.
     */
    @Test
    public void testDecideReturnsAcceptForNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("Filter should always return ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that a freshly created {@link Model} instance is accepted.
     */
    @Test
    public void testDecideReturnsAcceptForNewModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that a model with various state changes is still accepted.
     * This also implicitly checks that the filter does not modify the model.
     */
    @Test
    public void testDecideReturnsAcceptForComplexModel() {
        // Build a model with several properties set
        Model parent = new Model();
        parent.setTag("parentTag");
        parent.setLineNumber(42);
        parent.addText("parent body");
        parent.markAsHandled();

        Model child = new Model();
        child.setTag("childTag");
        child.setLineNumber(99);
        child.addText("child body");
        child.markAsSkipped();

        parent.addSubModel(child);

        // Capture a snapshot of the model's observable state before filtering
        String beforeTag = parent.getTag();
        int beforeLine = parent.getLineNumber();
        String beforeBody = parent.getBodyText();
        boolean beforeHandled = parent.isHandled();
        boolean beforeSkipped = parent.isSkipped();
        int subModelCount = parent.getSubModels().size();

        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(parent);

        // Verify the filter result
        assertEquals(FilterReply.ACCEPT, reply);

        // Verify that the model's state has not been altered by the filter
        assertThat(parent.getTag(), is(beforeTag));
        assertThat(parent.getLineNumber(), is(beforeLine));
        assertThat(parent.getBodyText(), is(beforeBody));
        assertThat(parent.isHandled(), is(beforeHandled));
        assertThat(parent.isSkipped(), is(beforeSkipped));
        assertThat(parent.getSubModels(), hasSize(subModelCount));
    }

    // ------------------------------------------------------------------------
    // Edge‑case / robustness tests
    // ------------------------------------------------------------------------

    /**
     * The filter should consistently return ACCEPT on repeated invocations,
     * even when the same model instance is reused.
     */
    @Test
    public void testDecideIsStatelessAcrossMultipleCalls() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();
        model.setTag("reused");
        for (int i = 0; i < 5; i++) {
            assertEquals("Call #" + i + " should still return ACCEPT",
                    FilterReply.ACCEPT,
                    filter.decide(model));
        }
    }

    /**
     * Verify that the filter implements the {@link ModelFilter} interface.
     */
    @Test
    public void testImplementsModelFilter() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        assertTrue("AllowAllModelFilter must implement ModelFilter",
                filter instanceof ModelFilter);
    }
}
