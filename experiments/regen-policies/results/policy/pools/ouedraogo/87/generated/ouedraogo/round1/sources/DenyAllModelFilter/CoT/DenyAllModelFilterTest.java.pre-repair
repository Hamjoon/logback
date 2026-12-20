package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DenyAllModelFilterTest {

    // ----------------------------------------------------------------------
    // Public methods of DenyAllModelFilter (extracted)
    // ----------------------------------------------------------------------
    // 1. FilterReply decide(Model model)

    /**
     * Verify that {@link DenyAllModelFilter#decide(Model)} returns {@link FilterReply#DENY}
     * when the supplied model is {@code null}. The implementation does not dereference
     * the argument, therefore a {@code null} value must be handled gracefully.
     */
    @Test
    public void testDecideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertSame("The filter must always return FilterReply.DENY", FilterReply.DENY, reply);
    }

    /**
     * Verify that a freshly created {@link Model} instance is always denied.
     */
    @Test
    public void testDecideReturnsDenyForFreshModel() {
        Model model = new Model();
        DenyAllModelFilter filter = new DenyAllModelFilter();

        FilterReply reply = filter.decide(model);
        assertSame("The filter must always return DENY", FilterReply.DENY, reply);
    }

    /**
     * Verify that the filter does **not** modify the state of the model.
     * The {@code Model} class has many mutable properties; we check a few
     * representative ones before and after the call.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        Model model = new Model();
        model.setTag("testTag");
        model.setLineNumber(42);
        model.markAsHandled();          // change handled state
        model.addText("some text");     // modify body text

        // capture the state before filtering
        String tagBefore = model.getTag();
        int lineBefore = model.getLineNumber();
        boolean handledBefore = model.isHandled();
        String bodyBefore = model.getBodyText();

        DenyAllModelFilter filter = new DenyAllModelFilter();
        filter.decide(model); // invoke filter

        // verify that none of the captured properties have changed
        assertEquals(tagBefore, model.getTag());
        assertEquals(lineBefore, model.getLineNumber());
        assertEquals(handledBefore, model.isHandled());
        assertEquals(bodyBefore, model.getBodyText());
    }

    /**
     * Verify that a model populated with a hierarchy of sub‑models is still denied.
     */
    @Test
    public void testDecideReturnsDenyForComplexModel() {
        // parent model
        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(1);
        parent.addText("parent body");

        // child model
        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(2);
        child.addText("child body");

        // build hierarchy
        parent.addSubModel(child);

        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(parent);
        assertSame("Even complex models must be denied", FilterReply.DENY, reply);
    }

    /**
     * Verify that the filter implements {@link ModelFilter} and that the
     * {@code decide} method returns the exact enum constant (reference equality).
     */
    @Test
    public void testImplementsModelFilterAndEnumIdentity() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        assertTrue("DenyAllModelFilter should implement ModelFilter", filter instanceof ModelFilter);

        Model dummy = new Model();
        FilterReply reply = filter.decide(dummy);
        // Enum constants are singletons; identity check is appropriate.
        assertThat(reply, is(FilterReply.DENY));
        assertSame(FilterReply.DENY, reply);
    }
}
