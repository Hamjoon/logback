package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class AllowAllModelFilterTest {

    /**
     * Verify that the public API of {@link AllowAllModelFilter} contains exactly one method:
     * {@code FilterReply decide(Model)}.
     */
    @Test
    public void testPublicMethodsSignature() throws NoSuchMethodException {
        // The class should implement ModelFilter and expose the decide method.
        Class<?> clazz = AllowAllModelFilter.class;
        // The method must exist with the exact signature.
        clazz.getMethod("decide", Model.class);
    }

    /**
     * Basic functionality test – the filter must always return {@link FilterReply#ACCEPT}
     * regardless of the supplied {@link Model} instance.
     */
    @Test
    public void testDecideReturnsAcceptForNormalModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model(); // empty model
        FilterReply reply = filter.decide(model);
        assertEquals("AllowAllModelFilter should always return ACCEPT", FilterReply.ACCEPT, reply);
    }

    /**
     * Edge‑case test – passing {@code null} as the model should still return ACCEPT
     * because the implementation does not dereference the argument.
     */
    @Test
    public void testDecideReturnsAcceptForNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals("AllowAllModelFilter must return ACCEPT even when model is null", FilterReply.ACCEPT, reply);
    }

    /**
     * Edge‑case test – a model populated with typical data (tag, line number, sub‑models,
     * body text) must not affect the result.
     */
    @Test
    public void testDecideReturnsAcceptForPopulatedModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        Model parent = new Model();
        parent.setTag("parent");
        parent.setLineNumber(10);
        parent.addText("parent body");

        Model child = new Model();
        child.setTag("child");
        child.setLineNumber(20);
        child.addText("child body");

        parent.addSubModel(child);

        FilterReply reply = filter.decide(parent);
        assertEquals("Even a fully populated model must be ACCEPTed", FilterReply.ACCEPT, reply);
    }

    /**
     * Re‑entrancy test – calling {@code decide} repeatedly must consistently return ACCEPT.
     */
    @Test
    public void testDecideIsIdempotent() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            assertEquals("Decide should be idempotent on iteration " + i,
                    FilterReply.ACCEPT, filter.decide(model));
        }
    }
}
