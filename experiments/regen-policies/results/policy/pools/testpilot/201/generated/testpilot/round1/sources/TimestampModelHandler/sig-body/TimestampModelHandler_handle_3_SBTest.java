package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.ModelInterpretationContext;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimestampModelHandler_handle_3_SBTest {

    /**
     * Verify that {@link TimestampModelHandler#handle(ModelInterpretationContext, Model)} correctly
     * reads the attributes from a {@link TimestampModel}, uses the context birth time as the
     * reference when requested, formats the date according to the supplied pattern and stores
     * the resulting value in the context under the given key.
     */
    @Test
    public void testHandle() throws Exception {
        // ---------- arrange ----------
        // a deterministic birth time
        final long birthTime = 1_600_000_000_000L; // 2020‑09‑13T12:26:40Z

        // a Context that stores properties and returns the deterministic birth time
        Context context = new FixedContext(birthTime);

        // the handler under test
        TimestampModelHandler handler = new TimestampModelHandler();
        // ModelHandlerBase (the superclass) provides a public setter for the context
        handler.setContext(context);

        // a mock ModelInterpretationContext that returns our context when asked
        ModelInterpretationContext mic = Mockito.mock(ModelInterpretationContext.class);
        Mockito.when(mic.getContext()).thenReturn(context);

        // the model that drives the handler
        TimestampModel model = new TimestampModel();
        model.setKey("myKey");
        model.setDatePattern("yyyy-MM-dd");
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH); // trigger the "context birth" branch
        model.setScopeStr("context"); // ActionUtil.stringToScope("context") => Scope.CONTEXT

        // ---------- act ----------
        handler.handle(mic, model);

        // ---------- assert ----------
        // expected formatted value using the deterministic birth time
        String expectedValue = new CachingDateFormatter("yyyy-MM-dd").format(birthTime);
        assertEquals("The property value stored in the context is not as expected",
                expectedValue, context.getProperty("myKey"));

        // ensure that the handler did not go into error state
        Field inErrorField = TimestampModelHandler.class.getSuperclass()
                .getDeclaredField("inError");
        inErrorField.setAccessible(true);
        boolean inError = (boolean) inErrorField.get(handler);
        assertFalse("Handler should not be in error state", inError);
    }

    /**
     * Simple {@link Context} implementation that returns a fixed birth time and stores
     * properties in the underlying {@link ch.qos.logback.core.ContextBase} map.
     */
    private static class FixedContext extends ch.qos.logback.core.ContextBase {
        private final long birth;

        FixedContext(long birth) {
            this.birth = birth;
        }

        @Override
        public long getBirthTime() {
            return birth;
        }
    }
}
