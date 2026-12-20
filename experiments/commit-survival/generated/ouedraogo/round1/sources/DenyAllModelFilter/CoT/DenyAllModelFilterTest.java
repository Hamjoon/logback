package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.FilterReply;
import org.junit.Test;

import static org.junit.Assert.*;

public class DenyAllModelFilterTest {

    /**
     * Verify that the public API of DenyAllModelFilter consists of the
     * decide(Model) method only.
     */
    @Test
    public void testPublicMethodSignatures() throws NoSuchMethodException {
        // The class should have exactly one public method declared (decide)
        assertEquals(1, DenyAllModelFilter.class.getDeclaredMethods().length);
        // Verify the signature of decide(...)
        assertNotNull(DenyAllModelFilter.class.getMethod("decide", Model.class));
    }

    /**
     * The filter must always return FilterReply.DENY, even when the supplied
     * model is {@code null}.
     */
    @Test
    public void testDecideReturnsDenyForNullModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        FilterReply reply = filter.decide(null);
        assertSame("The filter must return FilterReply.DENY for a null model", FilterReply.DENY, reply);
    }

    /**
     * The filter must always return FilterReply.DENY for a regular, non‑null
     * Model instance, regardless of the model’s internal state.
     */
    @Test
    public void testDecideReturnsDenyForRegularModel() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        Model model = new Model();               // default model
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some text");

        // Call decide and verify reply
        FilterReply reply = filter.decide(model);
        assertSame("The filter must return FilterReply.DENY for a regular model", FilterReply.DENY, reply);
    }

    /**
     * The decide method must **not** mutate the supplied model.
     * This test records a snapshot of observable state before and after
     * invoking decide and asserts that they are equal.
     */
    @Test
    public void testDecideDoesNotAlterModelState() {
        DenyAllModelFilter filter = new DenyAllModelFilter();

        Model model = new Model();
        model.setTag("immutableTag");
        model.setLineNumber(100);
        model.addText("immutable text");

        // Capture state before
        String beforeTag = model.getTag();
        int beforeLine = model.getLineNumber();
        String beforeBody = model.getBodyText();
        boolean beforeSkipped = model.isSkipped();
        boolean beforeHandled = model.isHandled();

        // Invoke filter
        filter.decide(model);

        // Capture state after
        assertEquals("Tag must remain unchanged after decide()", beforeTag, model.getTag());
        assertEquals("Line number must remain unchanged after decide()", beforeLine, model.getLineNumber());
        assertEquals("Body text must remain unchanged after decide()", beforeBody, model.getBodyText());
        assertEquals("Skipped flag must remain unchanged after decide()", beforeSkipped, model.isSkipped());
        assertEquals("Handled flag must remain unchanged after decide()", beforeHandled, model.isHandled());
    }

    /**
     * Repeated invocations of decide should consistently return DENY and must
     * not cause side‑effects.
     */
    @Test
    public void testMultipleCallsConsistent() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        Model model = new Model();

        for (int i = 0; i < 5; i++) {
            FilterReply reply = filter.decide(model);
            assertSame("Each call must return the same FilterReply.DENY instance", FilterReply.DENY, reply);
        }
    }

    /**
     * Verify that DenyAllModelFilter implements the ModelFilter interface.
     */
    @Test
    public void testImplementsModelFilter() {
        DenyAllModelFilter filter = new DenyAllModelFilter();
        assertTrue("DenyAllModelFilter should be assignable to ModelFilter",
                filter instanceof ModelFilter);
    }
}
