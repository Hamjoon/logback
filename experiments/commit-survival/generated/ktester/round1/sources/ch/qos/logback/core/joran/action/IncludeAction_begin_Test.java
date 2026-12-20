package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import java.io.InputStream;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import java.util.List;
import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.model.IncludeModel;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.*;
import ch.qos.logback.core.ContextBase;
import java.io.ByteArrayInputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import org.xml.sax.InputSource;
/* -------------------------------------------------------------------------- *
 *  Static imports for Mockito and JUnit assertions
 * -------------------------------------------------------------------------- */
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
// class IncludeAction_begin_Test extends ContextAwareBase {

    /**
     * The action under test.
     */
    private IncludeAction includeAction;

    /**
     * A real Context required by the Action base class.
     */
    private Context context;

    /**
     * Mocked interpretation context passed to {@code begin}.
     */
    @Mock
    SaxEventInterpretationContext ecMock;

    /**
     * Mocked SAX attributes supplied to {@code begin}.
     */
    @Mock
    Attributes attributesMock;

    /**
     * Mocked interpreter that holds the event player.
     */
    @Mock
    ch.qos.logback.core.joran.spi.SaxEventInterpreter interpreterMock;

    /**
     * Mocked event player used to verify that events are (or are not) added.
     */
    @Mock
    ch.qos.logback.core.joran.spi.EventPlayer eventPlayerMock;

    /**
     * name of the optional attribute
     */
    static final String OPTIONAL_ATTR = "optional";

    /**
     * model that will hold the include information (not used by the tests)
     */
    IncludeModel includeModel;

    // type is Model in the real code; Object suffices here
    Object parentModel;

    /**
     * true if an error occurred while processing the include
     */
    boolean inError;

    /**
     * which attribute (file / url / resource) is actually used
     */
    String attributeInUse;

    /**
     * true when the {@code optional} attribute is set to {@code true}
     */
    boolean optional;

    @BeforeEach
    void setupBeforeEach() {
        // ---- create a real IncludeAction -------------------------------------------------
        includeAction = spy(new IncludeAction());
        context = new ContextBase();
        // Action (the superclass) provides a public setter for the Context.
        includeAction.setContext(context);
        // ---- stub the SaxEventInterpretationContext hierarchy ---------------------------
        // ec.getSaxEventInterpreter() -> interpreterMock
        // interpreterMock.getEventPlayer()   -> eventPlayerMock
        when(ecMock.getSaxEventInterpreter()).thenReturn(interpreterMock);
        when(interpreterMock.getEventPlayer()).thenReturn(eventPlayerMock);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mocks to avoid cross‑test contamination.
        reset(ecMock, attributesMock, interpreterMock, eventPlayerMock);
    }

    /* --------------------------------------------------------------------- *
     * Helper to read package‑private fields via reflection.
     * --------------------------------------------------------------------- */
    private Object getField(Object target, String fieldName) {
        try {
            Field f = IncludeAction.class.getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(target);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Called when the end tag of the {@code <include>} element is encountered.
     * The real implementation performs clean‑up; for the tests an empty method is enough.
     */
    public void end(SaxEventInterpretationContext ec, String name) {
        // no‑op for the simplified test version
    }

    /**
     * Returns an {@link InputStream} for the supplied attribute.
     * <p>
     * The real implementation opens files, URLs or class‑path resources.
     * In the test suite this method is spied on and stubbed, therefore the body
     * simply returns {@code null}.
     */
    protected InputStream getInputStream(String attributeInUse, String attributeValue) throws ActionException {
        // default implementation – overridden / stubbed in the tests
        return null;
    }

//     @Override
//     public void setContext(Context context) {
//         super.setContext(context);
//     }

    /* --------------------------------------------------------------------- *
     * 1. Attribute validation – missing required attributes.
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_missingRequiredAttributes_setsInErrorAndSkipsProcessing() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn(null);
//         when(attributesMock.getValue("file")).thenReturn(null);
//         when(attributesMock.getValue("url")).thenReturn(null);
//         when(attributesMock.getValue("resource")).thenReturn(null);
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertTrue((Boolean) getField(includeAction, "inError"), "inError should be true when required attributes are missing");
//         verify(includeAction, never()).getInputStream(anyString(), anyString());
//         verify(eventPlayerMock, never()).addEventsDynamically(anyList(), anyInt());
//     }

    /* --------------------------------------------------------------------- *
     * 2. Optional attribute – true and missing file (getInputStream returns null).
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_optionalTrueMissingFile_skipsParsingButDoesNotError() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn("true");
//         when(attributesMock.getValue("file")).thenReturn("does-not-exist.xml");
//         doReturn(null).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertTrue((Boolean) getField(includeAction, "optional"), "optional flag should be true when attribute is \"true\"");
//         assertFalse((Boolean) getField(includeAction, "inError"), "inError should stay false for optional missing resources");
//         verify(eventPlayerMock, never()).addEventsDynamically(anyList(), anyInt());
//     }

    /* --------------------------------------------------------------------- *
     * 5. AttributeInUse selection – file attribute.
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_attributeInUse_file() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn(null);
//         when(attributesMock.getValue("file")).thenReturn("/tmp/include.xml");
//         InputStream dummy = new ByteArrayInputStream("<included/>".getBytes());
//         doReturn(dummy).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertEquals("file", getField(includeAction, "attributeInUse"), "attributeInUse should be set to \"file\" when file attribute is used");
//     }

    /* --------------------------------------------------------------------- *
     * 6. AttributeInUse selection – url attribute.
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_attributeInUse_url() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn(null);
//         when(attributesMock.getValue("url")).thenReturn("http://example.com/config.xml");
//         InputStream dummy = new ByteArrayInputStream("<included/>".getBytes());
//         doReturn(dummy).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertEquals("url", getField(includeAction, "attributeInUse"), "attributeInUse should be set to \"url\" when url attribute is used");
//     }

    /* --------------------------------------------------------------------- *
     * 7. AttributeInUse selection – resource attribute.
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_attributeInUse_resource() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn(null);
//         when(attributesMock.getValue("resource")).thenReturn("classpath:myconfig.xml");
//         InputStream dummy = new ByteArrayInputStream("<included/>".getBytes());
//         doReturn(dummy).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertEquals("resource", getField(includeAction, "attributeInUse"), "attributeInUse should be set to \"resource\" when resource attribute is used");
//     }

    /* --------------------------------------------------------------------- *
     * 8. Optional attribute malformed value – treated as false.
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_optionalMalformedValue_isTreatedAsFalse() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn("yes");
//         when(attributesMock.getValue("file")).thenReturn("/tmp/include.xml");
//         InputStream dummy = new ByteArrayInputStream("<included/>".getBytes());
//         doReturn(dummy).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertFalse((Boolean) getField(includeAction, "optional"), "Malformed optional value should be interpreted as false");
//         verify(eventPlayerMock, times(1)).addEventsDynamically(anyList(), eq(2));
//     }

    /* --------------------------------------------------------------------- *
     * 9. Optional attribute absent (null) – default false, missing file.
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_optionalAbsent_defaultFalse_missingFile() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn(null);
//         when(attributesMock.getValue("file")).thenReturn("/nonexistent.xml");
//         doReturn(null).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertFalse((Boolean) getField(includeAction, "optional"), "Optional flag should default to false when attribute is absent");
//         verify(eventPlayerMock, never()).addEventsDynamically(anyList(), anyInt());
//     }

    /* --------------------------------------------------------------------- *
     * 10. Optional false – missing file (same expectations as #9).
     * --------------------------------------------------------------------- */
//     @Test
//     void begin_optionalFalse_missingFile() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn("false");
//         when(attributesMock.getValue("file")).thenReturn("/nonexistent.xml");
//         doReturn(null).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "included", attributesMock);
//         assertFalse((Boolean) getField(includeAction, "optional"), "Optional flag should be false when attribute value is \"false\"");
//         verify(eventPlayerMock, never()).addEventsDynamically(anyList(), anyInt());
//     }

    /* --------------------------------------------------------------------- *
     * 11. Null context parameter – expect NullPointerException.
     * --------------------------------------------------------------------- */
    @Test
    void begin_nullContext_throwsNullPointerException() {
        when(attributesMock.getValue("optional")).thenReturn(null);
        when(attributesMock.getValue("file")).thenReturn("dummy.xml");
        assertThrows(NullPointerException.class, () -> {
            includeAction.begin(null, "included", attributesMock);
        });
    }

    /**
     * When {@code getInputStream} returns {@code null} the action must not attempt to
     * add events to the {@link ch.qos.logback.core.joran.spi.EventPlayer}. This test
     * verifies that no interaction with the event player occurs.
     */
//     @Test
//     void begin_nullInputStreamDoesNotAddEvents() throws ActionException {
//         // optional attribute is absent – the default is false.
//         when(attributesMock.getValue("optional")).thenReturn(null);
//         // supply a required attribute so that processing continues
//         when(attributesMock.getValue("file")).thenReturn("nonexistent.xml");
//         // stub getInputStream to return null
//         doReturn(null).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "include", attributesMock);
//         verify(eventPlayerMock, never()).addEventsDynamically(anyList(), anyInt());
//     }

    /**
     * When a non‑null {@link InputStream} is supplied, the action parses the content,
     * trims the surrounding {@code <included>} element and finally adds the recorded
     * events to the event player. This test supplies a minimal well‑formed XML
     * configuration and verifies that {@code addEventsDynamically} is invoked exactly
     * once with a non‑empty list of events.
     */
//     @Test
//     void begin_validInputStreamAddsEvents() throws Exception {
//         when(attributesMock.getValue("optional")).thenReturn(null);
//         when(attributesMock.getValue("file")).thenReturn("dummy.xml");
//         String xml = "<included><a/></included>";
//         InputStream xmlStream = new ByteArrayInputStream(xml.getBytes());
//         doReturn(xmlStream).when(includeAction).getInputStream(anyString(), anyString());
//         includeAction.begin(ecMock, "include", attributesMock);
//         ArgumentCaptor<List<SaxEvent>> captor = ArgumentCaptor.forClass(List.class);
//         verify(eventPlayerMock, times(1)).addEventsDynamically(captor.capture(), eq(2));
//         assertFalse(captor.getValue().isEmpty(), "The recorded event list should contain at least one event");
//     }
}