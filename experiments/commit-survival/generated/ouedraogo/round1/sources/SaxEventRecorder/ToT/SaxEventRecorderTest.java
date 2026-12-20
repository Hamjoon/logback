package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.status.Status;
import org.junit.Test;
import org.xml.sax.Locator;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class SaxEventRecorderTest {

    /**
     * Minimal {@link Context} implementation that records messages added via
     * {@link ContextAwareImpl}.  Only the methods required for the tests are
     * implemented; everything else returns a harmless default.
     */
    private static class TestContext implements Context {

        private final List<String> errorMessages = new ArrayList<>();
        private final List<String> warnMessages = new ArrayList<>();
        private final List<String> infoMessages = new ArrayList<>();
        private final TestStatusManager statusManager = new TestStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the unit‑tests.
        // They are implemented with simple stubs so that the class can be
        // instantiated without throwing {@link NullPointerException}.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(ch.qos.logback.core.spi.LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}

        // Helper methods used by assertions
        void addErrorMessage(String msg) { errorMessages.add(msg); }
        void addWarnMessage(String msg) { warnMessages.add(msg); }
        void addInfoMessage(String msg) { infoMessages.add(msg); }

        List<String> getErrorMessages() { return errorMessages; }
        List<String> getWarnMessages() { return warnMessages; }
        List<String> getInfoMessages() { return infoMessages; }
    }

    /**
     * Very small {@link StatusManager} that just records the {@link Status}
     * objects added to it.  This allows the test to verify that the recorder
     * forwards errors/warnings to the context.
     */
    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();

        @Override public void add(Status status) { statuses.add(status); }
        // The rest of the API is not needed for the current tests.
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return statuses; }
        @Override public void remove(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable t) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable t) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable t) {}
        @Override public void addError(String msg, Throwable t, int i) {}
        @Override public void addError(String msg, Throwable t, int i, boolean b) {}
        @Override public void addInfo(String msg, int i) {}
        @Override public void addInfo(String msg, int i, boolean b) {}
        @Override public void addWarn(String msg, int i) {}
        @Override public void addWarn(String msg, int i, boolean b) {}
    }

    /**
     * Simple {@link Locator} implementation that returns constant line/column
     * numbers – sufficient for the recorder to store a non‑null locator.
     */
    private static class TestLocator implements Locator {
        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return 42; }
        @Override public int getColumnNumber() { return 13; }
        @Override public int getCharacterOffset() { return -1; }
    }

    // -----------------------------------------------------------------
    // Helper: builds a recorder that uses the TestContext and a fresh
    // ElementPath so that each test starts with a clean state.
    // -----------------------------------------------------------------
    private SaxEventRecorder newRecorder() {
        return new SaxEventRecorder(new TestContext());
    }

    // -----------------------------------------------------------------
    // 1. Happy‑path parsing of a tiny XML document.
    // -----------------------------------------------------------------
    @Test
    public void testRecordEventsParsesSimpleXml() throws Exception {
        SaxEventRecorder recorder = newRecorder();

        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Exactly five events expected (root start, child start, body, child end, root end)",
                5, events.size());

        // Verify the sequence of event types (StartEvent, StartEvent, BodyEvent, EndEvent, EndEvent)
        assertTrue("First event should be a StartEvent", events.get(0) instanceof StartEvent);
        assertTrue("Second event should be a StartEvent", events.get(1) instanceof StartEvent);
        assertTrue("Third event should be a BodyEvent", events.get(2) instanceof BodyEvent);
        assertTrue("Fourth event should be an EndEvent", events.get(3) instanceof EndEvent);
        assertTrue("Fifth event should be an EndEvent", events.get(4) instanceof EndEvent);

        // Verify tag names via the duplicated ElementPath stored inside each StartEvent
        StartEvent rootStart = (StartEvent) events.get(0);
        assertEquals("root", rootStart.getTagName());

        StartEvent childStart = (StartEvent) events.get(1);
        assertEquals("child", childStart.getTagName());

        BodyEvent body = (BodyEvent) events.get(2);
        assertEquals("text", body.getBody());

        EndEvent childEnd = (EndEvent) events.get(3);
        assertEquals("child", childEnd.getTagName());

        EndEvent rootEnd = (EndEvent) events.get(4);
        assertEquals("root", rootEnd.getTagName());
    }

    // -----------------------------------------------------------------
    // 2. IOException while reading the InputStream should be wrapped in
    //    a JoranException.
    // -----------------------------------------------------------------
    @Test
    public void testRecordEventsIOException() {
        SaxEventRecorder recorder = newRecorder();

        InputStream badStream = new InputStream() {
            @Override public int read() throws IOException {
                throw new IOException("simulated I/O failure");
            }
        };

        try {
            recorder.recordEvents(badStream);
            fail("Expected JoranException due to underlying IOException");
        } catch (JoranException je) {
            assertTrue(je.getMessage().contains("I/O error occurred while parsing xml file"));
            assertTrue(je.getCause() instanceof IOException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -----------------------------------------------------------------
    // 3. Malformed XML triggers a SAXException which is turned into a
    //    JoranException with a specific message.
    // -----------------------------------------------------------------
    @Test
    public void testRecordEventsMalformedXml() {
        SaxEventRecorder recorder = newRecorder();

        // Missing closing tag for <child>
        String malformed = "<root><child>oops</root>";
        InputStream is = new ByteArrayInputStream(malformed.getBytes());

        try {
            recorder.recordEvents(is);
            fail("Expected JoranException because of malformed XML");
        } catch (JoranException je) {
            assertTrue(je.getMessage().contains("Problem parsing XML document"));
            assertTrue(je.getCause() instanceof SAXException);
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    // -----------------------------------------------------------------
    // 4. characters() merges consecutive body text and ignores pure‑space
    //    fragments when they are not part of an existing BodyEvent.
    // -----------------------------------------------------------------
    @Test
    public void testCharactersMergesAndIgnoresSpaces() {
        SaxEventRecorder recorder = newRecorder();

        // Simulate a start element so that the recorder has a context for the body.
        recorder.startElement("", "elem", "elem", new org.xml.sax.helpers.AttributesImpl());

        // First body fragment – non‑space.
        recorder.characters("Hello".toCharArray(), 0, 5);
        // Second fragment – pure spaces – should be ignored.
        recorder.characters("   ".toCharArray(), 0, 3);
        // Third fragment – more text – should be appended to the first BodyEvent.
        recorder.characters("World".toCharArray(), 0, 5);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals("Only two events expected: the StartEvent and a single merged BodyEvent", 2, events.size());

        assertTrue(events.get(1) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("HelloWorld", body.getBody());
    }

    // -----------------------------------------------------------------
    // 5. getTagName() falls back to qName when localName is empty.
    // -----------------------------------------------------------------
    @Test
    public void testGetTagNameFallback() {
        SaxEventRecorder recorder = newRecorder();

        // localName empty, qName provided
        String tag = recorder.getTagName("", "fallbackTag");
        assertEquals("fallbackTag", tag);

        // both supplied – localName wins
        tag = recorder.getTagName("local", "qname");
        assertEquals("local", tag);
    }

    // -----------------------------------------------------------------
    // 6. isSpaceOnly() correctly identifies whitespace‑only strings.
    // -----------------------------------------------------------------
    @Test
    public void testIsSpaceOnly() {
        SaxEventRecorder recorder = newRecorder();

        assertTrue(recorder.isSpaceOnly("   "));
        assertTrue(recorder.isSpaceOnly("\n\t "));
        assertFalse(recorder.isSpaceOnly(" a "));
        assertFalse(recorder.isSpaceOnly(""));
    }

    // -----------------------------------------------------------------
    // 7. startElement / endElement correctly push and pop from the
    //    ElementPath and store a proper locator.
    // -----------------------------------------------------------------
    @Test
    public void testStartAndEndElementElementPathUpdates() {
        SaxEventRecorder recorder = newRecorder();

        // Attach a deterministic locator so we can assert it is stored.
        TestLocator locator = new TestLocator();
        recorder.setDocumentLocator(locator);

        // Simulate <a><b/></a>
        recorder.startElement("", "a", "a", new org.xml.sax.helpers.AttributesImpl());
        assertEquals(1, recorder.elementPath.size());
        assertEquals("a", recorder.elementPath.peekLast());

        recorder.startElement("", "b", "b", new org.xml.sax.helpers.AttributesImpl());
        assertEquals(2, recorder.elementPath.size());
        assertEquals("b", recorder.elementPath.peekLast());

        recorder.endElement("", "b", "b");
        assertEquals(1, recorder.elementPath.size());
        assertEquals("a", recorder.elementPath.peekLast());

        recorder.endElement("", "a", "a");
        assertEquals(0, recorder.elementPath.size());

        // Verify that the locator stored inside the generated events is the same instance.
        List<SaxEvent> events = recorder.getSaxEventList();
        for (SaxEvent ev : events) {
            assertSame("All events should carry the same locator", locator, ev.getLocator());
        }
    }

    // -----------------------------------------------------------------
    // 8. error(), warning() and fatalError() forward messages to the
    //    Context's StatusManager (indirectly via ContextAwareImpl).  The
    //    TestStatusManager records them, allowing verification.
    // -----------------------------------------------------------------
    @Test
    public void testErrorWarningAndFatalErrorForwarding() throws Exception {
        TestContext ctx = new TestContext();
        SaxEventRecorder recorder = new SaxEventRecorder(ctx);

        // Create a dummy SAXParseException
        SAXParseException spe = new SAXParseException("boom", null, null, 10, 20);

        // Call the three methods
        recorder.error(spe);
        recorder.fatalError(spe);
        recorder.warning(spe);

        // The TestStatusManager should have received three Status objects.
        List<Status> statuses = ctx.getStatusManager().getCopyOfStatusList();
        assertEquals(3, statuses.size());

        // Verify that the messages contain the expected prefixes.
        assertTrue(statuses.get(0).getMessage().contains(CoreConstants.XML_PARSING + " - Parsing error"));
        assertTrue(statuses.get(1).getMessage().contains(CoreConstants.XML_PARSING + " - Parsing fatal error"));
        assertTrue(statuses.get(2).getMessage().contains(CoreConstants.XML_PARSING + " - Parsing warning"));
    }
}
