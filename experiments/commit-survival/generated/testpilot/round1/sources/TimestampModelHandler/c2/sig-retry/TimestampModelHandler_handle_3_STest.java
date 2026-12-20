package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class TimestampModelHandler_handle_3_STest {

    /**
     * A tiny concrete {@link ModelInterpretationContext} that records the model
     * added by the handler.  The real {@code ModelInterpretationContext} class
     * already defines a {@code protected void addModel(Object)} method – we
     * simply override it to capture the argument.
     */
    private static class CapturingModelInterpretationContext extends ModelInterpretationContext {
        private Object addedModel;

        public CapturingModelInterpretationContext(Context ctx) {
            super(ctx);
        }

        @Override
        protected void addModel(Object model) {
            this.addedModel = model;
        }

        public Object getAddedModel() {
            return addedModel;
        }
    }

    @Test
    public void testHandle() throws Exception {
        // ------------------------------------------------------------
        // 1. Build a realistic TimestampModel with a few attributes
        // ------------------------------------------------------------
        TimestampModel model = new TimestampModel();
        model.setName("myTimestamp");               // setName exists

        // The remaining properties are not exposed via setters in the
        // current Logback version, so we set them via reflection.
        setField(model, "pattern", "yyyy-MM-dd");
        setField(model, "timeZone", "UTC");
        setField(model, "locale", "en_US");
        // cacheSize is stored as a String in the XML model
        setField(model, "cacheSize", "10");

        // ------------------------------------------------------------
        // 2. Prepare a mock Context and a concrete ModelInterpretationContext
        // ------------------------------------------------------------
        Context ctx = Mockito.mock(Context.class);
        CapturingModelInterpretationContext mic = new CapturingModelInterpretationContext(ctx);

        // ------------------------------------------------------------
        // 3. Invoke the handler (it expects a Context in its ctor)
        // ------------------------------------------------------------
        TimestampModelHandler handler = new TimestampModelHandler(ctx);
        handler.handle(mic, model);

        // ------------------------------------------------------------
        // 4. Retrieve the object that the handler added to the context
        // ------------------------------------------------------------
        Object added = mic.getAddedModel();

        // ------------------------------------------------------------
        // 5. Verify that a TimestampAction was created and configured
        // ------------------------------------------------------------
        assertTrue("Handler should add a TimestampAction", added instanceof TimestampAction);
        TimestampAction action = (TimestampAction) added;

        // ---- verify that the Context was set on the action -----------------
        Field ctxField = TimestampAction.class.getDeclaredField("context");
        ctxField.setAccessible(true);
        Object ctxInAction = ctxField.get(action);
        assertSame("Context should be set on the TimestampAction", ctx, ctxInAction);

        // ---- verify the properties that were transferred from the model -----
        // name
        Field nameField = TimestampAction.class.getDeclaredField("name");
        nameField.setAccessible(true);
        assertEquals("myTimestamp", nameField.get(action));

        // pattern
        Field patternField = TimestampAction.class.getDeclaredField("pattern");
        patternField.setAccessible(true);
        assertEquals("yyyy-MM-dd", patternField.get(action));

        // timeZone
        Field tzField = TimestampAction.class.getDeclaredField("timeZone");
        tzField.setAccessible(true);
        assertEquals("UTC", tzField.get(action));

        // locale
        Field localeField = TimestampAction.class.getDeclaredField("locale");
        localeField.setAccessible(true);
        assertEquals("en_US", localeField.get(action));

        // cacheSize (int)
        Field cacheSizeField = TimestampAction.class.getDeclaredField("cacheSize");
        cacheSizeField.setAccessible(true);
        assertEquals(10, cacheSizeField.getInt(action));
    }

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
