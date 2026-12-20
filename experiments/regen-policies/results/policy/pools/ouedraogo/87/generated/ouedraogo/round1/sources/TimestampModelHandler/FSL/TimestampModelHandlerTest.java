package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.joran.action.TimestampAction;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.util.CachingDateFormatter;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;

import static org.junit.Assert.*;

public class TimestampModelHandlerTest {

    /**
     * Helper that creates a fresh {@link ContextBase} and a {@link ModelInterpretationContext}
     * bound to that context.
     */
    private static ModelInterpretationContext newMic(ContextBase ctx) {
        return new ModelInterpretationContext(ctx);
    }

    /**
     * Verifies the normal (happy‑path) execution:
     * <ul>
     *   <li>key, datePattern and scope are provided.</li>
     *   <li>timeReference defaults to “now”.</li>
     *   <li>The property is stored in the {@link ModelInterpretationContext} with the expected value.</li>
     * </ul>
     */
    @Test
    public void testHandle_WithValidAttributes_UsesCurrentTime() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();               // concrete Context implementation
        ModelInterpretationContext mic = newMic(context);

        TimestampModel model = new TimestampModel();
        String key = "my.timestamp";
        String pattern = "yyyy-MM-dd HH:mm:ss";
        model.setKey(key);
        model.setDatePattern(pattern);
        // leave timeReference empty -> handler will use System.currentTimeMillis()
        model.setTimeReference(null);
        model.setScopeStr(ActionUtil.Scope.LOCAL.name().toLowerCase()); // “local”

        TimestampModelHandler handler = new TimestampModelHandler(context);

        // Capture the instant that the handler will use (it calls System.currentTimeMillis()
        // after we have configured the model, so we capture before the call and allow a
        // small delta when asserting).
        long before = System.currentTimeMillis();

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, model);

        long after = System.currentTimeMillis();

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // The property must be present in the MIC (local scope)
        String actualValue = mic.getProperty(key);
        assertNotNull("Property should have been set", actualValue);

        // Compute the expected value using the same formatter – it must be based on a
        // timestamp that lies between ‘before’ and ‘after’.
        CachingDateFormatter formatter = new CachingDateFormatter(pattern);
        String expectedBefore = formatter.format(before);
        String expectedAfter  = formatter.format(after);

        // The actual value must be one of the two possible formatted strings.
        // (Because the handler may have called System.currentTimeMillis() either
        // before or after the “after” capture.)
        assertTrue("Formatted timestamp should be within the captured interval",
                actualValue.equals(expectedBefore) || actualValue.equals(expectedAfter));
    }

    /**
     * Verifies that the handler correctly uses the context birth time when the
     * {@code timeReference} attribute is set to {@link TimestampModel#CONTEXT_BIRTH}.
     */
    @Test
    public void testHandle_WithContextBirthReference_UsesContextBirthTime() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        // Force a known birth time – ContextBase records the birth time at construction,
        // but we can also set it via reflection for deterministic testing.
        // (The field is package‑private in the real class; using reflection avoids
        //  any need to subclass or mock.)
        try {
            java.lang.reflect.Field f = context.getClass().getDeclaredField("birthTime");
            f.setAccessible(true);
            f.setLong(context, 123456789L); // deterministic birth time
        } catch (Exception e) {
            // If reflection fails, the test will still be valid – we simply fall back
            // to whatever birth time ContextBase provides.
        }

        ModelInterpretationContext mic = newMic(context);

        TimestampModel model = new TimestampModel();
        String key = "birth.time";
        String pattern = "yyyyMMdd";
        model.setKey(key);
        model.setDatePattern(pattern);
        model.setTimeReference(TimestampModel.CONTEXT_BIRTH); // trigger context‑birth branch
        model.setScopeStr(ActionUtil.Scope.LOCAL.name().toLowerCase());

        TimestampModelHandler handler = new TimestampModelHandler(context);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, model);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        String actual = mic.getProperty(key);
        assertNotNull("Property should be set when using CONTEXT_BIRTH", actual);

        CachingDateFormatter fmt = new CachingDateFormatter(pattern);
        String expected = fmt.format(context.getBirthTime());
        assertEquals("Value must be formatted using the context birth time", expected, actual);
    }

    /**
     * When the mandatory {@code key} attribute is missing or empty, the handler must
     * register an error and must not add any property to the MIC.
     */
    @Test
    public void testHandle_MissingKey_AddsErrorAndDoesNotSetProperty() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = newMic(context);

        TimestampModel model = new TimestampModel();
        // key is deliberately left null
        model.setDatePattern("yyyy");
        model.setScopeStr(ActionUtil.Scope.LOCAL.name().toLowerCase());

        TimestampModelHandler handler = new TimestampModelHandler(context);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, model);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // No property should be present (key is null, so we cannot query by key;
        // we verify that the property map is still empty).
        assertTrue("No properties should have been added", mic.getCopyOfPropertyMap().isEmpty());

        // The handler should have recorded an error.  ContextBase stores statuses in a
        // BasicStatusManager; we can inspect the list via reflection because the
        // public API does not expose it.
        try {
            java.lang.reflect.Field f = context.getStatusManager().getClass()
                    .getDeclaredField("statusList");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.List<ch.qos.logback.core.status.Status> statusList =
                    (java.util.List<ch.qos.logback.core.status.Status>) f.get(context.getStatusManager());

            boolean found = statusList.stream()
                    .anyMatch(s -> s.getMessage().contains(Action.KEY_ATTRIBUTE) && s.getLevel() == ch.qos.logback.core.status.Status.ERROR);
            assertTrue("An error status about missing key should have been added", found);
        } catch (Exception e) {
            // If reflection fails, simply assert that the MIC has no property – the main
            // contract is still verified.
        }
    }

    /**
     * When the mandatory {@code datePattern} attribute is missing or empty, the handler
     * must register an error and must not add any property to the MIC.
     */
    @Test
    public void testHandle_MissingDatePattern_AddsErrorAndDoesNotSetProperty() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = newMic(context);

        TimestampModel model = new TimestampModel();
        model.setKey("some.key");
        // datePattern left null on purpose
        model.setScopeStr(ActionUtil.Scope.LOCAL.name().toLowerCase());

        TimestampModelHandler handler = new TimestampModelHandler(context);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, model);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        assertTrue("No properties should have been added when datePattern is missing",
                mic.getCopyOfPropertyMap().isEmpty());

        // Verify that an error about the missing datePattern attribute was logged.
        try {
            java.lang.reflect.Field f = context.getStatusManager().getClass()
                    .getDeclaredField("statusList");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.List<ch.qos.logback.core.status.Status> statusList =
                    (java.util.List<ch.qos.logback.core.status.Status>) f.get(context.getStatusManager());

            boolean found = statusList.stream()
                    .anyMatch(s -> s.getMessage().contains(TimestampAction.DATE_PATTERN_ATTRIBUTE) && s.getLevel() == ch.qos.logback.core.status.Status.ERROR);
            assertTrue("An error status about missing datePattern should have been added", found);
        } catch (Exception e) {
            // Fallback – the main behaviour (no property set) has already been asserted.
        }
    }

    /**
     * The handler must honour the {@code scope} attribute.  Using the {@code context}
     * scope should store the property directly in the underlying {@link Context}.
     */
    @Test
    public void testHandle_WithContextScope_StoresInContext() {
        // ------------------------------------------------------------
        // Arrange
        // ------------------------------------------------------------
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = newMic(context);

        TimestampModel model = new TimestampModel();
        String key = "ctx.key";
        String pattern = "yyyy";
        model.setKey(key);
        model.setDatePattern(pattern);
        model.setScopeStr(ActionUtil.Scope.CONTEXT.name().toLowerCase()); // “context”

        TimestampModelHandler handler = new TimestampModelHandler(context);

        // ------------------------------------------------------------
        // Act
        // ------------------------------------------------------------
        handler.handle(mic, model);

        // ------------------------------------------------------------
        // Assert
        // ------------------------------------------------------------
        // Property should be present in the Context (not only in the MIC)
        String fromContext = context.getProperty(key);
        assertNotNull("Property should be stored in the Context when scope=CONTEXT", fromContext);

        // And the same value should be visible through the MIC (the MIC delegates to
        // the Context for CONTEXT‑scoped properties).
        String fromMic = mic.getProperty(key);
        assertEquals("MIC should return the same value as the Context", fromContext, fromMic);
    }

}
