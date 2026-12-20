package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AllowAllModelFilterTest {

    /**
     * Verify that the public API of AllowAllModelFilter consists of a single
     * method {@code decide(Model)} returning {@link FilterReply}.
     */
    @Test
    public void testPublicMethodSignature() throws NoSuchMethodException {
        // The class should implement ModelFilter and expose only the decide method.
        java.lang.reflect.Method m = AllowAllModelFilter.class.getMethod("decide", Model.class);
        assertEquals("decide", m.getName());
        assertEquals(FilterReply.class, m.getReturnType());
        assertArrayEquals(new Class[]{Model.class}, m.getParameterTypes());
    }

    /**
     * Basic functionality: the filter must always return {@link FilterReply#ACCEPT}
     * irrespective of the supplied Model instance.
     */
    @Test
    public void testDecideReturnsAcceptForSimpleModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model(); // default (empty) model
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * Edge case: passing {@code null} as the model argument.
     * The implementation does not dereference the argument, therefore it must
     * still return {@link FilterReply#ACCEPT} and must not throw NPE.
     */
    @Test
    public void testDecideReturnsAcceptForNullModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * Verify that the filter returns ACCEPT even when the model is in a
     * “skipped”, “handled”, or otherwise mutated state.
     */
    @Test
    public void testDecideIgnoresModelState() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        Model model = new Model();
        model.setTag("test-tag");
        model.setLineNumber(42);
        model.addText("some body text");
        model.markAsSkipped();
        model.markAsHandled();

        // Add a sub‑model to increase complexity
        Model sub = new Model();
        sub.setTag("sub");
        model.addSubModel(sub);

        // The filter must still accept the model.
        FilterReply reply = filter.decide(model);
        assertEquals(FilterReply.ACCEPT, reply);
    }

    /**
     * Repeated invocations should consistently return ACCEPT.
     */
    @Test
    public void testDecideIsIdempotent() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            assertEquals(FilterReply.ACCEPT, filter.decide(model));
        }
    }

    /**
     * Ensure that the filter implements the ModelFilter interface.
     */
    @Test
    public void testImplementsModelFilter() {
        AllowAllModelFilter filter = new AllowAllModelFilter();
        assertTrue(filter instanceof ModelFilter);
    }

    /**
     * Verify that different Model instances (including duplicated ones) do not affect the result.
     */
    @Test
    public void testDecideWithDuplicatedModel() {
        AllowAllModelFilter filter = new AllowAllModelFilter();

        Model original = new Model();
        original.setTag("original");
        original.addText("original text");

        Model duplicate = Model.duplicate(original);
        assertNotSame(original, duplicate);
        assertEquals(FilterReply.ACCEPT, filter.decide(duplicate));
    }
}
