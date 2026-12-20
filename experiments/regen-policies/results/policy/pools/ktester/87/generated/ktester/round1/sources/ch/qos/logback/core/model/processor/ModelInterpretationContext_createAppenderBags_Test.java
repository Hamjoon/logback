package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.JoranConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.spi.AppenderAttachable;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class ModelInterpretationContext_createAppenderBags_Test {

    @Mock
    private Context // mocked dependency
    mockContext;

    // class under test
    private ModelInterpretationContext mic;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of ModelInterpretationContext expects a Context.
        mic = new ModelInterpretationContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        mic = null;
    }

    /* --------------------------------------------------------------------- */
    private void setObjectMap(Object map) throws Exception {
        Field f = ModelInterpretationContext.class.getDeclaredField("objectMap");
        f.setAccessible(true);
        f.set(mic, map);
    }

    @Test
    void createAppenderBagsAddsEmptyMapsToObjectMap() {
        // -------------------------------------------------
        // given – pre‑condition: the object map does not yet contain the bags
        // -------------------------------------------------
        Map<String, Object> before = mic.getObjectMap();
        assertFalse(before.containsKey(JoranConstants.APPENDER_BAG), "APPENDER_BAG should not be present before invoke");
        assertFalse(before.containsKey(JoranConstants.APPENDER_REF_BAG), "APPENDER_REF_BAG should not be present before invoke");
        // -------------------------------------------------
        // when – invoke the method under test
        // -------------------------------------------------
        mic.createAppenderBags();
        // -------------------------------------------------
        // then – verify that both bags are present, are maps and are empty
        // -------------------------------------------------
        Map<String, Object> after = mic.getObjectMap();
        assertTrue(after.containsKey(JoranConstants.APPENDER_BAG), "APPENDER_BAG must be added to objectMap");
        assertTrue(after.containsKey(JoranConstants.APPENDER_REF_BAG), "APPENDER_REF_BAG must be added to objectMap");
        Object appenderBag = after.get(JoranConstants.APPENDER_BAG);
        Object appenderRefBag = after.get(JoranConstants.APPENDER_REF_BAG);
        assertNotNull(appenderBag, "APPENDER_BAG value must not be null");
        assertNotNull(appenderRefBag, "APPENDER_REF_BAG value must not be null");
        assertTrue(appenderBag instanceof Map, "APPENDER_BAG must be a Map");
        assertTrue(appenderRefBag instanceof Map, "APPENDER_REF_BAG must be a Map");
        @SuppressWarnings("unchecked")
        Map<String, ?> bagMap = (Map<String, ?>) appenderBag;
        @SuppressWarnings("unchecked")
        Map<String, ?> refBagMap = (Map<String, ?>) appenderRefBag;
        assertTrue(bagMap.isEmpty(), "APPENDER_BAG map should be empty after creation");
        assertTrue(refBagMap.isEmpty(), "APPENDER_REF_BAG map should be empty after creation");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createAppenderBagsIsIdempotent() {
        mic.createAppenderBags();
        Map<String, Object> first = mic.getObjectMap();
        Map<String, ?> firstBag = (Map<String, ?>) first.get(JoranConstants.APPENDER_BAG);
        Map<String, ?> firstRefBag = (Map<String, ?>) first.get(JoranConstants.APPENDER_REF_BAG);
        // second invocation
        mic.createAppenderBags();
        Map<String, Object> second = mic.getObjectMap();
        Map<String, ?> secondBag = (Map<String, ?>) second.get(JoranConstants.APPENDER_BAG);
        Map<String, ?> secondRefBag = (Map<String, ?>) second.get(JoranConstants.APPENDER_REF_BAG);
        // The map instances must be different (fresh) but still empty
        assertNotSame(firstBag, secondBag, "APPENDER_BAG map should be recreated");
        assertNotSame(firstRefBag, secondRefBag, "APPENDER_REF_BAG map should be recreated");
        assertTrue(secondBag.isEmpty());
        assertTrue(secondRefBag.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createAppenderBagsOverwritesExistingBags() throws Exception {
        // Prepare a non‑empty objectMap
        Map<String, Object> customMap = new HashMap<>();
        Map<String, String> oldBag = new HashMap<>();
        oldBag.put("oldKey", "oldValue");
        Map<String, String> oldRefBag = new HashMap<>();
        oldRefBag.put("oldRef", "oldRefValue");
        customMap.put(JoranConstants.APPENDER_BAG, oldBag);
        customMap.put(JoranConstants.APPENDER_REF_BAG, oldRefBag);
        setObjectMap(customMap);
        // invoke
        mic.createAppenderBags();
        Map<String, Object> after = mic.getObjectMap();
        @SuppressWarnings("unchecked")
        Map<String, ?> newBag = (Map<String, ?>) after.get(JoranConstants.APPENDER_BAG);
        @SuppressWarnings("unchecked")
        Map<String, ?> newRefBag = (Map<String, ?>) after.get(JoranConstants.APPENDER_REF_BAG);
        // old entries must be gone
        assertFalse(newBag.containsKey("oldKey"));
        assertFalse(newRefBag.containsKey("oldRef"));
        assertTrue(newBag.isEmpty());
        assertTrue(newRefBag.isEmpty());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createAppenderBagsPreservesUnrelatedEntries() throws Exception {
        Map<String, Object> customMap = new HashMap<>();
        customMap.put("customKey", "customValue");
        setObjectMap(customMap);
        mic.createAppenderBags();
        Map<String, Object> after = mic.getObjectMap();
        assertEquals("customValue", after.get("customKey"));
        assertTrue(after.containsKey(JoranConstants.APPENDER_BAG));
        assertTrue(after.containsKey(JoranConstants.APPENDER_REF_BAG));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createAppenderBagsProducesMutableMaps() {
        mic.createAppenderBags();
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBag = (Map<String, Appender<?>>) mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        @SuppressWarnings("unchecked")
        Map<String, AppenderAttachable<?>> refBag = (Map<String, AppenderAttachable<?>>) mic.getObjectMap().get(JoranConstants.APPENDER_REF_BAG);
        // Mock objects
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = mock(Appender.class);
        @SuppressWarnings("unchecked")
        AppenderAttachable<Object> mockAttachable = mock(AppenderAttachable.class);
        appenderBag.put("myAppender", mockAppender);
        refBag.put("myAttachable", mockAttachable);
        assertSame(mockAppender, appenderBag.get("myAppender"));
        assertSame(mockAttachable, refBag.get("myAttachable"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createAppenderBagsGenericTypesEnforcedAtRuntime() {
        mic.createAppenderBags();
        @SuppressWarnings("unchecked")
        Map<String, Appender<?>> appenderBag = (Map<String, Appender<?>>) mic.getObjectMap().get(JoranConstants.APPENDER_BAG);
        @SuppressWarnings("unchecked")
        Map<String, AppenderAttachable<?>> refBag = (Map<String, AppenderAttachable<?>>) mic.getObjectMap().get(JoranConstants.APPENDER_REF_BAG);
        // Insert a wrong type (String) – this compiles because the map is raw at runtime,
        // but retrieving it as Appender will cause a ClassCastException.
        @SuppressWarnings("unchecked")
        Map rawBag = (Map) appenderBag;
        rawBag.put("badKey", "notAnAppender");
        assertThrows(ClassCastException.class, () -> {
            // The cast is safe, the get will trigger the ClassCastException
            Appender<?> a = appenderBag.get("badKey");
            // Force usage to trigger the exception (the line above already throws)
            assertNotNull(a);
        });
        // Same check for the ref‑bag
        @SuppressWarnings("unchecked")
        Map rawRefBag = (Map) refBag;
        // integer instead of AppenderAttachable
        rawRefBag.put("badRef", 12345);
        assertThrows(ClassCastException.class, () -> {
            AppenderAttachable<?> aa = refBag.get("badRef");
            assertNotNull(aa);
        });
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createAppenderBagsThrowsNPEWhenObjectMapIsNull() throws Exception {
        setObjectMap(null);
        assertThrows(NullPointerException.class, () -> mic.createAppenderBags());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void createAppenderBagsThrowsUOEWhenObjectMapIsImmutable() throws Exception {
        Map<String, Object> immutable = Collections.unmodifiableMap(new HashMap<>());
        setObjectMap(immutable);
        assertThrows(UnsupportedOperationException.class, () -> mic.createAppenderBags());
    }
}
