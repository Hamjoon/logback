package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import org.junit.Test;
import org.xml.sax.helpers.AttributesImpl;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link IncludeAction}.
 *
 * The test class follows the required steps:
 *
 * 1. **Public method extraction** – the class has two public methods:
 *    <pre>
 *    void begin(SaxEventInterpretationContext ec, String name,
 *               Attributes attributes) throws ActionException
 *
 *    void end(SaxEventInterpretationContext ec, String name)
 *               throws ActionException
 *    </pre>
 *
 * 2. **Basic test cases** – simple success paths for the two public methods.
 *
 * 3. **Edge‑case identification** – malformed URLs, missing/duplicate attributes,
 *    optional flag handling, failure to open a URL, etc.
 *
 * 4. **Edge‑case test cases** – each identified scenario is exercised via
 *    reflection (for private helpers) or by configuring the public API
 *    appropriately.
 *
 * 5. **Full test file** – all tests are merged into this single file.
 *
 * The tests avoid any external mocking frameworks; instead we employ tiny
 * concrete stubs (e.g. {@link DummyContext}, {@link TestableIncludeAction}) that
 * extend the classes under test and expose internal state such as warning/error
 * messages.
 */
public class IncludeActionTest {

    /* -------------------------------------------------------------
     *  Helper / stub implementations
     * ------------------------------------------------------------- */

    /** Minimal {@link Context} implementation that records warnings and errors. */
    static class DummyContext implements Context {
        final List<String> warnings = new ArrayList<>();
        final List<String> errors   = new ArrayList<>();

        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) { warnings.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg); }
        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg); }
        @Override public void setName(String name) {}
        @Override public String getName() { return "dummy"; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStopped() { return false; }
        @Override public boolean isStarted() { return true; }
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public void removeObject(String key) {}
        @Override public void reset() {}
        @Override public void addListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
        @Override public void removeListener(ch.qos.logback.core.spi.LifeCycleListener listener) {}
    }

    /** Stub for {@link SaxEventInterpretationContext} that does not need a real interpreter. */
    static class DummyInterpretationContext extends SaxEventInterpretationContext {
        DummyInterpretationContext(Context context) {
            super(context, null); // null interpreter – safe because we never use it in the tests
        }

        @Override public String subst(String value) {
            // No property substitution – return the value unchanged
            return value;
        }
    }

    /**
     * Subclass of {@link IncludeAction} that captures calls to the
     * {@code addWarn}/{@code addError} methods of {@link ContextAwareBase}.
     */
    static class TestableIncludeAction extends IncludeAction {
        final List<String> warned   = new ArrayList<>();
        final List<String> errored   = new ArrayList<>();

        @Override
        public void addWarn(String msg) {
            warned.add(msg);
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
            warned.add(msg);
        }

        @Override
        public void addError(String msg) {
            errored.add(msg);
        }

        @Override
        public void addError(String msg, Throwable ex) {
            errored.add(msg);
        }

        /** expose the private {@code optional} flag for testing */
        boolean isOptional() {
            return this.optional;
        }

        /** expose the private {@code attributeInUse} field for testing */
        String getAttributeInUse() {
            return this.attributeInUse;
        }

        /** expose the private {@code inError} flag for testing */
        boolean isInError() {
            return this.inError;
        }
    }

    /* -------------------------------------------------------------
     *  1.  Public method signatures (extracted)
     * -------------------------------------------------------------
     *
     * The class under test defines the following public methods:
     *
     *   void begin(SaxEventInterpretationContext ec,
     *              String name,
     *              Attributes attributes) throws ActionException
     *
     *   void end(SaxEventInterpretationContext ec,
     *            String name) throws ActionException
     *
     * The remaining methods are private helpers.
     */

    /* -------------------------------------------------------------
     *  2.  Basic test cases for the public API
     * ------------------------------------------------------------- */

    @Test
    public void basicBeginAndEndWithoutAttributes_setsInErrorAndDoesNotThrow() throws Exception {
        DummyContext ctx = new DummyContext();
        TestableIncludeAction action = new TestableIncludeAction();
        action.setContext(ctx);

        DummyInterpretationContext ic = new DummyInterpretationContext(ctx);
        AttributesImpl attrs = new AttributesImpl(); // empty – no attributes

        // begin should detect missing required attributes and set inError=true
        action.begin(ic, "include", attrs);
        assertTrue("inError flag must be true when attributes are missing", action.isInError());

        // end must simply return without throwing, even when inError is true
        action.end(ic, "include");
        // no exception → test passes
    }

    @Test
    public void basicBeginWithValidFileAttribute_parsesSuccessfully() throws Exception {
        DummyContext ctx = new DummyContext();
        TestableIncludeAction action = new TestableIncludeAction();
        action.setContext(ctx);

        DummyInterpretationContext ic = new DummyInterpretationContext(ctx);
        AttributesImpl attrs = new AttributesImpl();
        // use a temporary file that definitely exists
        File tmp = File.createTempFile("include-action-test", ".txt");
        tmp.deleteOnExit();
        attrs.addAttribute("", "", "file", "CDATA", tmp.getAbsolutePath());

        // The file exists, so getInputStream will succeed (it will open a FileInputStream)
        // but we do not want to actually parse the file – we only verify that no error is recorded.
        action.begin(ic, "include", attrs);
        assertFalse("inError must be false for a valid file attribute", action.isInError());
        assertTrue("No error messages should have been recorded", action.errored.isEmpty());
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case identification
     * -------------------------------------------------------------
     *
     * The following edge / error conditions are relevant:
     *
     *   • No attribute supplied – should trigger an error and set inError.
     *   • More than one of {file,url,resource} supplied – error.
     *   • Malformed URL – attributeToURL must return null and log an error.
     *   • Optional attribute set to true – optionalWarning must NOT log a warning.
     *   • Optional attribute false – optionalWarning must log a warning.
     *   • getInputURL with a file path – must return a proper file: URL.
     *   • getInputURL with a malformed URL – must return null.
     *   • openURL on a non‑existent URL – must return null (handled as optional warning).
     */

    /* -------------------------------------------------------------
     *  4.  Edge‑case test cases (private helpers accessed via reflection)
     * ------------------------------------------------------------- */

    @Test
    public void checkAttributesRejectsMissingAll() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        AttributesImpl attrs = new AttributesImpl(); // nothing set

        // use reflection because the method is private
        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("checkAttributes", Attributes.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(action, attrs);
        assertFalse("checkAttributes should return false when no attribute is supplied", result);
        assertTrue("An error message must have been recorded", action.errored.size() == 1);
    }

    @Test
    public void checkAttributesRejectsMultipleAttributes() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "file", "CDATA", "someFile");
        attrs.addAttribute("", "", "url", "CDATA", "http://example.com");

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("checkAttributes", Attributes.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(action, attrs);
        assertFalse("checkAttributes should return false when more than one attribute is supplied", result);
        assertTrue("An error message must have been recorded", action.errored.size() == 1);
    }

    @Test
    public void checkAttributesAcceptsSingleUrl() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "url", "CDATA", "http://example.com");

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("checkAttributes", Attributes.class);
        m.setAccessible(true);
        boolean result = (boolean) m.invoke(action, attrs);
        assertTrue("checkAttributes should accept a single url attribute", result);
        assertTrue("No error should be recorded", action.errored.isEmpty());
    }

    @Test
    public void attributeToURLReturnsNullOnMalformedUrl_andLogsError() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("attributeToURL", String.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, "ht!tp://bad:url");
        assertNull("Malformed URL must result in null", url);
        assertEquals(1, action.errored.size());
        assertTrue(action.errored.get(0).contains("not well formed"));
    }

    @Test
    public void attributeToURLReturnsUrlOnWellFormedString() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("attributeToURL", String.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, "http://www.example.com/");
        assertNotNull("Well‑formed URL should be returned", url);
        assertEquals("http", url.getProtocol());
        assertTrue(action.errored.isEmpty());
    }

    @Test
    public void optionalWarningDoesNotLogWhenOptionalTrue() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        // simulate optional=true (as if optional="true" attribute was supplied)
        java.lang.reflect.Field fOptional = IncludeAction.class.getDeclaredField("optional");
        fOptional.setAccessible(true);
        fOptional.set(action, true);

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("optionalWarning", String.class);
        m.setAccessible(true);
        m.invoke(action, "this warning must be suppressed");
        assertTrue("No warning should be recorded when optional=true", action.warned.isEmpty());
    }

    @Test
    public void optionalWarningLogsWhenOptionalFalse() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        // ensure optional=false (default)
        java.lang.reflect.Field fOptional = IncludeAction.class.getDeclaredField("optional");
        fOptional.setAccessible(true);
        fOptional.set(action, false);

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("optionalWarning", String.class);
        m.setAccessible(true);
        m.invoke(action, "this warning must appear");
        assertEquals(1, action.warned.size());
        assertTrue(action.warned.get(0).contains("this warning must appear"));
    }

    @Test
    public void getInputURLResolvesFileAttributeToFileUrl() throws Exception {
        DummyContext ctx = new DummyContext();
        TestableIncludeAction action = new TestableIncludeAction();
        action.setContext(ctx);
        DummyInterpretationContext ic = new DummyInterpretationContext(ctx);

        // create a temporary file
        File tmp = File.createTempFile("inc-action", ".txt");
        tmp.deleteOnExit();

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "file", "CDATA", tmp.getAbsolutePath());

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("getInputURL",
                SaxEventInterpretationContext.class, Attributes.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, ic, attrs);
        assertNotNull("URL should not be null for a valid file attribute", url);
        assertEquals("file", url.getProtocol());
        // verify that the internal attributeInUse field was set to the substituted value
        assertEquals(tmp.getAbsolutePath(), action.getAttributeInUse());
    }

    @Test
    public void getInputURLReturnsNullForMalformedUrlAttribute() throws Exception {
        DummyContext ctx = new DummyContext();
        TestableIncludeAction action = new TestableIncludeAction();
        action.setContext(ctx);
        DummyInterpretationContext ic = new DummyInterpretationContext(ctx);

        AttributesImpl attrs = new AttributesImpl();
        attrs.addAttribute("", "", "url", "CDATA", "ht!tp://bad:url");

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("getInputURL",
                SaxEventInterpretationContext.class, Attributes.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, ic, attrs);
        assertNull("Malformed URL attribute must lead to null URL", url);
        // attributeToURL should have logged an error
        assertEquals(1, action.errored.size());
    }

    @Test
    public void openURLReturnsNullWhenStreamCannotBeOpened() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        // Use a file URL that points to a non‑existent file
        File nonExistent = new File("this_file_does_not_exist_12345.tmp");
        URL url = nonExistent.toURI().toURL();

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("openURL", URL.class);
        m.setAccessible(true);
        InputStream in = (InputStream) m.invoke(action, url);
        assertNull("openURL must return null when the underlying stream cannot be opened", in);
        // Because optional is false by default, a warning should have been added
        assertEquals(1, action.warned.size());
        assertTrue(action.warned.get(0).contains("Failed to open"));
    }

    @Test
    public void trimHeadAndTailRemovesIncludedTags() throws Exception {
        // Build a recorder with a fabricated list of SaxEvent objects
        DummyContext ctx = new DummyContext();
        SaxEventRecorder recorder = new SaxEventRecorder(ctx);
        // Use reflection to inject a prepared list
        java.lang.reflect.Field fList = SaxEventRecorder.class.getDeclaredField("saxEventList");
        fList.setAccessible(true);
        List<SaxEvent> list = new java.util.ArrayList<>();

        // first event = <included>
        SaxEvent first = new SaxEvent();
        java.lang.reflect.Field fQname1 = SaxEvent.class.getDeclaredField("qName");
        fQname1.setAccessible(true);
        fQname1.set(first, JoranConstants.INCLUDED_TAG);
        list.add(first);

        // middle event = something else
        SaxEvent middle = new SaxEvent();
        java.lang.reflect.Field fQname2 = SaxEvent.class.getDeclaredField("qName");
        fQname2.setAccessible(true);
        fQname2.set(middle, "someTag");
        list.add(middle);

        // last event = </included>
        SaxEvent last = new SaxEvent();
        java.lang.reflect.Field fQname3 = SaxEvent.class.getDeclaredField("qName");
        fQname3.setAccessible(true);
        fQname3.set(last, JoranConstants.INCLUDED_TAG);
        list.add(last);

        fList.set(recorder, list);

        TestableIncludeAction action = new TestableIncludeAction();

        java.lang.reflect.Method m = IncludeAction.class.getDeclaredMethod("trimHeadAndTail", SaxEventRecorder.class);
        m.setAccessible(true);
        m.invoke(action, recorder);

        // After trimming we expect only the middle element to remain
        @SuppressWarnings("unchecked")
        List<SaxEvent> after = (List<SaxEvent>) fList.get(recorder);
        assertEquals(1, after.size());
        assertEquals("someTag", after.get(0).qName);
    }

    /* -------------------------------------------------------------
     *  5.  Full test file ends here
     * ------------------------------------------------------------- */
}
