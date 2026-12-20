package ch.qos.logback.core.joran.event;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.xml.sax.Attributes;
import java.lang.reflect.Field;
import org.xml.sax.Locator;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.Context;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_startElement_Test {

//     @Mock
    Context // Context is only needed for construction
    mockContext;

//     @Mock
    ElementPath // The ElementPath that will be injected
    mockElementPath;

//     @Mock
    ElementPath // The value returned by ElementPath.duplicate()
    duplicatedPath;

//     @Mock
    Attributes // Attributes passed to startElement
    mockAttributes;

    // used for the locator‑related test
//     @Mock
    Locator mockLocator;

    /**
     * Helper to create a {@link SaxEventRecorder} that is a spy so we can stub the
     * protected {@code shouldIgnoreForElementPath} method.
     */
//     private SaxEventRecorder createRecorder(boolean ignore) {
//         // stub duplicate() to return the mocked duplicatedPath
//         when(path.duplicate()).thenReturn(duplicatedPath);
//         SaxEventRecorder recorder = new SaxEventRecorder(mockContext, path);
//         SaxEventRecorder spyRecorder = spy(recorder);
//         doReturn(ignore).when(spyRecorder).shouldIgnoreForElementPath(anyString());
//         // No further stubbing – we rely on the real implementation for everything else.
//         return spyRecorder;
//     }

    /**
     * Convenience overload that creates a recorder with a fresh real
     * {@link ElementPath}.
     *
     * @param ignore whether the element should be ignored
     * @return a spied recorder using a real {@link ElementPath}
     */
//     private SaxEventRecorder createRecorderWithRealPath(boolean ignore) {
//         return createRecorder(new ElementPath(), ignore);
//     }

    /**
     * Retrieves the last recorded {@link SaxEvent} cast to {@link StartEvent}.
     *
     * @param recorder the recorder under test
     * @return the last {@link StartEvent}
     */
    private StartEvent getLastStartEvent(SaxEventRecorder recorder) {
        SaxEvent last = recorder.getLastEvent();
        assertNotNull(last, "Recorder should have produced at least one event");
        assertTrue(last instanceof StartEvent, "Last event must be a StartEvent");
        return (StartEvent) last;
    }

    /**
     * Reflection helper – obtains the {@code elementPath} field from {@link SaxEvent}.
     */
    private ElementPath getElementPathViaReflection(SaxEvent event) {
        try {
            Field f = SaxEvent.class.getDeclaredField("elementPath");
            f.setAccessible(true);
            return (ElementPath) f.get(event);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reflection helper – obtains the {@code tagName} field from {@link StartEvent}.
     */
    private String getTagNameViaReflection(StartEvent ev) {
        try {
            Field f = StartEvent.class.getDeclaredField("tagName");
            f.setAccessible(true);
            return (String) f.get(ev);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Reflection helper – obtains the {@code qName} field from {@link StartEvent}.
     */
    private String getQNameViaReflection(StartEvent ev) {
        try {
            Field f = StartEvent.class.getDeclaredField("qName");
            f.setAccessible(true);
            return (String) f.get(ev);
        } catch (Exception e) {
            // If the field does not exist we simply return null – the test that
            // relies on it will fail, making the missing API evident.
            return null;
        }
    }

//     @Test
//     void startElement_notIgnored_pushesTagAndRecordsEvent() {
//         // given
//         SaxEventRecorder recorder = createRecorder(false);
//         String namespaceURI = "http://example.com/ns";
//         String localName = "local";
//         // non‑empty qName – getTagName will return this
//         String qName = "qName";
//         // when
//         recorder.startElement(namespaceURI, localName, qName, mockAttributes);
//         // then
//         // tag name derived from getTagName – for a non‑empty qName it is qName
//         verify(mockElementPath, times(1)).push(eq(qName));
//         verify(mockElementPath, times(1)).duplicate();
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(1, events.size(), "Exactly one event must be recorded");
//         SaxEvent event = events.get(0);
//         assertTrue(event instanceof StartEvent, "Recorded event must be a StartEvent");
//         // Verify that the StartEvent was constructed with the duplicated ElementPath.
//         StartEvent startEvent = (StartEvent) event;
//         assertSame(duplicatedPath, getElementPathViaReflection(startEvent), "The StartEvent must contain the duplicated ElementPath");
//     }

//     @Test
//     void startElement_ignoredDoesNotPushTagButStillRecordsEvent() {
//         // given
//         SaxEventRecorder recorder = createRecorder(true);
//         String namespaceURI = "";
//         String localName = "localOnly";
//         // empty qName – getTagName will return localName
//         String qName = "";
//         // when
//         recorder.startElement(namespaceURI, localName, qName, mockAttributes);
//         // then
//         // Because shouldIgnoreForElementPath returned true, push must NOT be called.
//         verify(mockElementPath, never()).push(anyString());
//         verify(mockElementPath, times(1)).duplicate();
//         List<SaxEvent> events = recorder.getSaxEventList();
//         assertEquals(1, events.size(), "Exactly one event must be recorded even when ignored");
//         SaxEvent event = events.get(0);
//         assertTrue(event instanceof StartEvent, "Recorded event must be a StartEvent");
//         StartEvent startEvent = (StartEvent) event;
//         assertSame(duplicatedPath, getElementPathViaReflection(startEvent), "The StartEvent must contain the duplicated ElementPath");
//     }

//     @Test
//     void startElement_tagResolvedFromQName_whenLocalNameEmpty() {
//         // given
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         String namespaceURI = "";
//         String localName = "";
//         String qName = "appender";
//         // when
//         recorder.startElement(namespaceURI, localName, qName, mockAttributes);
//         // then
//         StartEvent ev = getLastStartEvent(recorder);
//         // assuming StartEvent exposes tag name via reflection
//         assertEquals(qName, getTagNameViaReflection(ev));
//         assertTrue(recorder.elementPath.toString().contains("appender"));
//         assertTrue(getElementPathViaReflection(ev).toString().contains("appender"));
//     }

//     @Test
//     void startElement_multiplePushes_pathContainsAllElements() {
//         // given – a recorder with a real ElementPath, never ignoring
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         // first element (configuration)
//         recorder.startElement("http://example.com/ns", "configuration", "configuration", mockAttributes);
//         // second element (appender)
//         recorder.startElement("http://example.com/ns", "appender", "appender", mockAttributes);
//         // then
//         assertEquals(2, recorder.getSaxEventList().size());
//         // the internal ElementPath must contain both tags in order
//         String pathString = recorder.elementPath.toString();
//         assertTrue(pathString.contains("configuration"));
//         assertTrue(pathString.contains("appender"));
//         // the last StartEvent must hold a duplicated path that also contains both
//         StartEvent last = getLastStartEvent(recorder);
//         String duplicatedPathString = getElementPathViaReflection(last).toString();
//         assertTrue(duplicatedPathString.contains("configuration"));
//         assertTrue(duplicatedPathString.contains("appender"));
//     }

//     @Test
//     void startElement_locatorIsCapturedInEvent() {
//         // given
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         // set the locator before the call
//         recorder.setDocumentLocator(mockLocator);
//         // when
//         recorder.startElement("", "root", "root", mockAttributes);
//         // then
//         StartEvent ev = getLastStartEvent(recorder);
//         assertSame(mockLocator, ev.getLocator(), "The locator stored in the event must be the one set on the recorder");
//     }

//     @Test
//     void startElement_attributesObjectIsPreserved() {
//         // given
//         Attributes attrsWithValues = mock(Attributes.class);
//         when(attrsWithValues.getLength()).thenReturn(1);
//         when(attrsWithValues.getLocalName(0)).thenReturn("name");
//         when(attrsWithValues.getValue(0)).thenReturn("MyAppender");
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         // when
//         recorder.startElement("http://example.com/ns", "appender", "appender", attrsWithValues);
//         // then
//         StartEvent ev = getLastStartEvent(recorder);
//         assertSame(attrsWithValues, ev.getAttributes(), "The exact Attributes instance must be stored in the event");
//     }

//     @Test
//     void startElement_qNameIgnoredWhenLocalNameNonEmpty() {
//         // given
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         String namespaceURI = "";
//         String localName = "logger";
//         String qName = "ignoredTag";
//         // when
//         recorder.startElement(namespaceURI, localName, qName, mockAttributes);
//         // then
//         StartEvent ev = getLastStartEvent(recorder);
//         // tag derived from localName
//         assertEquals(localName, getTagNameViaReflection(ev));
//         // qName must still be present in the event for diagnostic purposes
//         assertEquals(qName, getQNameViaReflection(ev));
//         // path must contain the localName-derived tag
//         assertTrue(recorder.elementPath.toString().contains("logger"));
//     }

//     @Test
//     void startElement_ignoreTrueWithPreExistingPath_pathUnchangedButEventRecorded() {
//         // given – pre‑populate the path with "configuration"
//         ElementPath prePopulated = new ElementPath();
//         prePopulated.push("configuration");
//         // ignore = true
//         SaxEventRecorder recorder = createRecorder(prePopulated, true);
//         // when – element that should be ignored
//         recorder.startElement("http://example.com/ns", "ignoreMe", "ignoreMe", mockAttributes);
//         // then
//         // path must stay unchanged
//         assertEquals("[configuration]", prePopulated.toString());
//         // event must contain the duplicated (unchanged) path
//         StartEvent ev = getLastStartEvent(recorder);
//         assertEquals("[configuration]", getElementPathViaReflection(ev).toString());
//     }

//     @Test
//     void startElement_nullTagName_throwsNullPointerException() {
//         // given
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         // both localName and qName are null → getTagName returns null
//         String namespaceURI = "http://example.com/ns";
//         // when / then
//         assertThrows(NullPointerException.class, () -> recorder.startElement(namespaceURI, null, null, mockAttributes));
//     }

//     @Test
//     void startElement_nullAttributes_throwsNullPointerException() {
//         // given
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         // Attributes argument is null
//         assertThrows(NullPointerException.class, () -> recorder.startElement("", "root", "root", null));
//     }

//     @Test
//     void startElement_overriddenGetTagNameThrowsRuntimeException() {
//         // given – anonymous subclass that throws from getTagName
//         SaxEventRecorder faultyRecorder = new SaxEventRecorder(mockContext, new ElementPath()) {
// 
//             @Override
//             String getTagName(String localName, String qName) {
//                 throw new RuntimeException("forced failure");
//             }
//         };
//         SaxEventRecorder spy = spy(faultyRecorder);
//         doReturn(false).when(spy).shouldIgnoreForElementPath(anyString());
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> spy.startElement("", "any", "any", mockAttributes));
//         assertEquals("forced failure", ex.getMessage());
//     }

//     @Test
//     void startElement_overriddenShouldIgnoreThrowsRuntimeException() {
//         // given – subclass that throws from shouldIgnoreForElementPath
//         SaxEventRecorder faultyRecorder = new SaxEventRecorder(mockContext, new ElementPath()) {
// 
//             @Override
//             protected boolean shouldIgnoreForElementPath(String tagName) {
//                 throw new RuntimeException("ignore check failure");
//             }
//         };
//         // No need to spy; the overridden method will be used directly
//         // when / then
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> faultyRecorder.startElement("", "ignoreMe", "ignoreMe", mockAttributes));
//         assertEquals("ignore check failure", ex.getMessage());
//     }

//     @Test
//     void startElement_elementPathIsNull_throwsIllegalStateException() throws Exception {
//         // given
//         SaxEventRecorder recorder = createRecorderWithRealPath(false);
//         // Use reflection to nullify the internal elementPath
//         Field epField = SaxEventRecorder.class.getDeclaredField("elementPath");
//         epField.setAccessible(true);
//         epField.set(recorder, null);
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> recorder.startElement("", "root", "root", mockAttributes));
//         // The exact message is not part of the contract; we only assert the type
//         assertNotNull(ex.getMessage());
//     }
}