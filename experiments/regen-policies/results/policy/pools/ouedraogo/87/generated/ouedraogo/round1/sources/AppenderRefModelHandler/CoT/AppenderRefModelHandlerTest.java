package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Appender;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.FilterAttachable;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link AppenderRefModelHandler}.
 *
 * The test cases cover:
 * <ul>
 *   <li>Construction and static factory method.</li>
 *   <li>Successful handling when a proper {@link AppenderAttachable} is on the stack
 *       and the referenced appender exists.</li>
 *   <li>Error handling when the object on the stack is not {@code AppenderAttachable}.</li>
 *   <li>Error handling when the referenced appender cannot be found.</li>
 *   <li>Verification of the package‑private {@code attachRefencedAppenders} method via
 *       reflection.</li>
 * </ul>
 *
 * All helper classes are defined inside the test file – they are tiny concrete
 * implementations of the Logback interfaces required for the tests.  No mocking
 * framework is used, complying with the requirement to construct real objects.
 */
public class AppenderRefModelHandlerTest {

    /** Minimal {@link Appender} implementation used in the tests. */
    private static class SimpleAppender extends ContextAwareBase implements Appender<Object>, FilterAttachable<Object> {

        private final String name;

        SimpleAppender(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            // name is immutable for this simple implementation
        }

        @Override
        public void doAppend(Object event) {
            // no‑op – we only need the object to exist
        }

        // LifeCycle methods (no‑op implementations)
        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        // FilterAttachable – no filters are used in the tests
        @Override
        public void addFilter(ch.qos.logback.core.filter.Filter<Object> newFilter) {
        }

        @Override
        public void clearAllFilters() {
        }

        @Override
        public java.util.List<ch.qos.logback.core.filter.Filter<Object>> getCopyOfFiltersList() {
            return java.util.Collections.emptyList();
        }
    }

    private Context context;
    private ModelInterpretationContext mic;
    private AppenderRefModelHandler handler;

    @Before
    public void setUp() {
        // ContextBase is the standard concrete Context implementation in Logback.
        context = new ContextBase();
        mic = new ModelInterpretationContext(context);
        // Ensure the internal map for the APPENDER_BAG exists.
        mic.createAppenderBags(); // creates the map and puts it under JoranConstants.APPENDER_BAG
        handler = new AppenderRefModelHandler(context);
    }

    /**
     * Helper to retrieve the {@link StatusManager} from the test context.
     */
    private List<Status> getStatusList() {
        StatusManager sm = context.getStatusManager();
        // ContextBase returns a BasicStatusManager that implements getCopyOfStatusList()
        // The method is not part of the public API, but for testing we can safely cast.
        try {
            java.lang.reflect.Method m = sm.getClass().getMethod("getCopyOfStatusList");
            @SuppressWarnings("unchecked")
            List<Status> list = (List<Status>) m.invoke(sm);
            return list;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testConstructorAndFactoryMethod() {
        // direct constructor
        AppenderRefModelHandler h1 = new AppenderRefModelHandler(context);
        assertNotNull(h1);

        // static factory method
        ModelHandlerBase h2 = AppenderRefModelHandler.makeInstance(context, mic);
        assertNotNull(h2);
        assertTrue(h2 instanceof AppenderRefModelHandler);
    }

    @Test
    public void testHandleSuccessfulAttachment() throws Exception {
        // 1️⃣  Create and register an appender named "myAppender"
        SimpleAppender appender = new SimpleAppender("myAppender");
        @SuppressWarnings("unchecked")
        Map<String, Appender> appenderBag = (Map<String, Appender>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        appenderBag.put(appender.getName(), appender);

        // 2️⃣  Put a proper AppenderAttachable on the object stack
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        mic.pushObject(attachable);

        // 3️⃣  Build the model that references the appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        // 4️⃣  Invoke the handler
        handler.handle(mic, model);

        // 5️⃣  Verify that the appender has been attached
        Appender<?> attached = attachable.getAppender("myAppender");
        assertNotNull("Appender should be attached to the AppenderAttachable", attached);
        assertEquals("Attached appender must be the same instance", appender, attached);

        // 6️⃣  Verify that an informational status message was recorded
        List<Status> statuses = getStatusList();
        boolean foundInfo = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Attaching appender named [myAppender]"));
        assertTrue("An info status about attaching the appender should be present", foundInfo);
    }

    @Test
    public void testHandleWhenTopOfStackIsNotAppenderAttachable() throws Exception {
        // Push a plain Object instead of an AppenderAttachable
        mic.pushObject(new Object());

        // Model referencing any name (won’t matter because we never get that far)
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        // Call handle – it should set inError flag and record an error status
        handler.handle(mic, model);

        // Verify the private flag 'inError' became true
        java.lang.reflect.Field f = AppenderRefModelHandler.class.getDeclaredField("inError");
        f.setAccessible(true);
        boolean inError = (boolean) f.get(handler);
        assertTrue("Handler should be in error state when top object is not AppenderAttachable", inError);

        // Verify that an error status was added
        List<Status> statuses = getStatusList();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Could not find an AppenderAttachable"));
        assertTrue("An error status about missing AppenderAttachable should be present", foundError);
    }

    @Test
    public void testHandleWhenAppenderCannotBeFound() throws Exception {
        // Put a valid AppenderAttachable on the stack
        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        mic.pushObject(attachable);

        // Ensure the APPENDER_BAG exists but does NOT contain the referenced name
        @SuppressWarnings("unchecked")
        Map<String, Appender> appenderBag = (Map<String, Appender>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        appenderBag.clear(); // explicit – no appender registered

        // Model that references a non‑existent appender
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("missingAppender");

        // Invoke handler
        handler.handle(mic, model);

        // The attachable must still have no appender attached
        assertNull("No appender should be attached when name cannot be resolved",
                attachable.getAppender("missingAppender"));

        // Verify that an error status about failing to find the appender is present
        List<Status> statuses = getStatusList();
        boolean foundError = statuses.stream()
                .anyMatch(s -> s.getMessage().contains("Failed to find appender named [missingAppender]"));
        assertTrue("An error status about missing appender should be recorded", foundError);
    }

    @Test
    public void testAttachRefencedAppendersDirectlyViaReflection() throws Exception {
        // Prepare the environment exactly as the public handle() does
        SimpleAppender appender = new SimpleAppender("directTest");
        @SuppressWarnings("unchecked")
        Map<String, Appender> appenderBag = (Map<String, Appender>) mic.getObjectMap()
                .get(JoranConstants.APPENDER_BAG);
        appenderBag.put(appender.getName(), appender);

        AppenderAttachableImpl<Object> attachable = new AppenderAttachableImpl<>();
        mic.pushObject(attachable);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("directTest");

        // Use reflection to invoke the package‑private method
        java.lang.reflect.Method m = AppenderRefModelHandler.class
                .getDeclaredMethod("attachRefencedAppenders",
                        ModelInterpretationContext.class,
                        AppenderRefModel.class,
                        AppenderAttachable.class);
        m.setAccessible(true);
        m.invoke(handler, mic, model, attachable);

        // Verify the appender is attached
        Appender<?> attached = attachable.getAppender("directTest");
        assertNotNull("Appender should be attached via direct method invocation", attached);
        assertEquals(appender, attached);
    }

    /**
     * Verify that {@code getSupportedModelClass()} returns the exact class object
     * expected by the handler.
     */
    @Test
    public void testGetSupportedModelClass() throws Exception {
        java.lang.reflect.Method m = AppenderRefModelHandler.class
                .getDeclaredMethod("getSupportedModelClass");
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        Class<? extends Model> clazz = (Class<? extends Model>) m.invoke(handler);
        assertEquals("Supported model class must be AppenderRefModel",
                AppenderRefModel.class, clazz);
    }
}
