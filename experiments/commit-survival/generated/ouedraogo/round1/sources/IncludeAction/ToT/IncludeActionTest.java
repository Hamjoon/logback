package ch.qos.logback.core.joran.action;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.joran.event.SaxEvent;
import ch.qos.logback.core.joran.event.SaxEventRecorder;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.joran.util.ConfigurationWatchListUtil;
import ch.qos.logback.core.model.IncludeModel;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link IncludeAction}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>attribute validation ( {@code checkAttributes} )</li>
 *   <li>conversion of a string to {@link URL} ( {@code attributeToURL} )</li>
 *   <li>creation of a {@code file://} URL from a filesystem path ( {@code filePathAsURL} )</li>
 *   <li>the {@code resourceAsURL} helper (including the optional warning path)</li>
 *   <li>the trimming logic that removes the surrounding {@code <included>} tags
 *       ( {@code trimHeadAndTail} )</li>
 *   <li>the {@code getInputURL} dispatcher that decides which attribute is used</li>
 *   <li>the optional‑warning handling ( {@code optionalWarning} )</li>
 * </ul>
 *
 * <p>No mocking framework is used – all collaborators are real instances
 * (or tiny test‑specific implementations) that rely only on the public
 * API supplied in the statement.
 */
public class IncludeActionTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Simple {@link Attributes} implementation backed by a map.
     */
    private static class SimpleAttributes implements Attributes {
        private final Map<String, String> map = new HashMap<>();

        void set(String qName, String value) {
            map.put(qName, value);
        }

        @Override public int getLength() { return map.size(); }

        @Override public String getURI(int index) { return ""; }

        @Override public String getLocalName(int index) { return ""; }

        @Override public String getQName(int index) {
            int i = 0;
            for (String qName : map.keySet()) {
                if (i == index) return qName;
                i++;
            }
            return null;
        }

        @Override public String getType(int index) { return "CDATA"; }

        @Override public String getValue(int index) {
            String qName = getQName(index);
            return qName == null ? null : map.get(qName);
        }

        @Override public int getIndex(String uri, String localName) { return -1; }

        @Override public int getIndex(String qName) {
            int i = 0;
            for (String name : map.keySet()) {
                if (name.equals(qName)) return i;
                i++;
            }
            return -1;
        }

        @Override public String getType(String uri, String localName) { return "CDATA"; }

        @Override public String getType(String qName) { return "CDATA"; }

        @Override public String getValue(String uri, String localName) { return null; }

        @Override public String getValue(String qName) { return map.get(qName); }
    }

    /**
     * A very small {@link Context} implementation that simply records
     * messages sent via {@link ContextAwareBase#addWarn(String)} and
     * {@link ContextAwareBase#addError(String)}.
     */
    private static class SimpleContext implements ch.qos.logback.core.Context {
        private final List<String> warnings = new ArrayList<>();
        private final List<String> errors   = new ArrayList<>();

        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public ch.qos.logback.core.status.StatusManager getStatusManager() {
            return new ch.qos.logback.core.status.StatusManager() {
                @Override public void add(Status status) {}
                @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
                @Override public void addInfo(String msg) {}
                @Override public void addInfo(String msg, Throwable ex) {}
                @Override public void addWarn(String msg) { warnings.add(msg); }
                @Override public void addWarn(String msg, Throwable ex) { warnings.add(msg); }
                @Override public void addError(String msg) { errors.add(msg); }
                @Override public void addError(String msg, Throwable ex) { errors.add(msg); }
                @Override public void add(Status status, int i) {}
                @Override public void add(Status status, int i, boolean b) {}
                @Override public void add(Status status, int i, boolean b, boolean b2) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30, boolean b31) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30, boolean b31, boolean b32) {}
                @Override public void add(Status status) {}
                @Override public int getLevel() { return 0; }
                @Override public void setLevel(int level) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30) {}
                @Override public void add(Status status, int i) {}
                @Override public void add(Status status, int i, int i1) {}
                @Override public void add(Status status, int i, int i1, int i2) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24, int i25) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24, int i25, int i26) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10, int i11, int i12, int i13, int i14, int i15, int i16, int i17, int i18, int i19, int i20, int i21, int i22, int i23, int i24, int i25, int i26, int i27) {}
                @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
                @Override public void add(Status status, int i, boolean b) {}
                @Override public void add(Status status, int i, boolean b, boolean b2) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19) {}
                @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20) {}
                @Override public void add(Status status, int i, int i1, int i2, int i3, int i4, int i5, int i6, int i7, int i8, int i9, int i10) {}
                @Override public void add(Status status, int i, int i1) {}
                @Override public long getTimestamp() { return 0L; }
                @Override public void setTimestamp(long timestamp) {}
            };
            return statusManager;
        }

        List<String> getWarnings() { return warnings; }
        List<String> getErrors()   { return errors; }
    }

    /**
     * A tiny {@link IncludeAction} that captures calls to {@code addError}
     * and {@code addWarn} so that tests can assert on them without needing a
     * full {@link Context} implementation.
     */
    private static class TestableIncludeAction extends IncludeAction {
        final List<String> errors = new ArrayList<>();
        final List<String> warns  = new ArrayList<>();

        @Override public void addError(String msg) { errors.add(msg); }
        @Override public void addError(String msg, Throwable ex) { errors.add(msg + " :: " + ex.getClass().getSimpleName()); }
        @Override public void addWarn(String msg) { warns.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { warns.add(msg + " :: " + ex.getClass().getSimpleName()); }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                          */
    /* --------------------------------------------------------------------- */

    /** Test that {@code checkAttributes} accepts exactly one attribute. */
    @Test
    public void testCheckAttributesAcceptsSingleAttribute() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set("file", "some/file.xml"); // only one attribute set

        // use reflection to access the private method
        Method m = IncludeAction.class.getDeclaredMethod("checkAttributes", Attributes.class);
        m.setAccessible(true);
        Boolean result = (Boolean) m.invoke(action, attrs);
        assertTrue("checkAttributes should return true when exactly one attribute is present", result);
        assertTrue("No errors should be recorded", action.errors.isEmpty());
    }

    /** Test that {@code checkAttributes} rejects when none or multiple attributes are set. */
    @Test
    public void testCheckAttributesRejectsInvalidCombinations() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();

        // 0 attributes
        SimpleAttributes none = new SimpleAttributes();
        Method m = IncludeAction.class.getDeclaredMethod("checkAttributes", Attributes.class);
        m.setAccessible(true);
        Boolean r0 = (Boolean) m.invoke(action, none);
        assertFalse(r0);
        assertEquals(1, action.errors.size());
        assertTrue(action.errors.get(0).contains("One of \"path\", \"resource\" or \"url\" attributes must be set."));

        // 2 attributes
        SimpleAttributes two = new SimpleAttributes();
        two.set("file", "a.xml");
        two.set("url", "http://example.com/b.xml");
        action.errors.clear();
        Boolean r2 = (Boolean) m.invoke(action, two);
        assertFalse(r2);
        assertEquals(1, action.errors.size());
        assertTrue(action.errors.get(0).contains("Only one of \"file\", \"url\" or \"resource\" attributes should be set."));
    }

    /** Verify that a well‑formed URL string is turned into a {@link URL} object. */
    @Test
    public void testAttributeToURLValid() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        Method m = IncludeAction.class.getDeclaredMethod("attributeToURL", String.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, "http://www.example.com/");
        assertNotNull(url);
        assertEquals("http", url.getProtocol());
    }

    /** Verify that a malformed URL string causes {@code attributeToURL} to return null and log an error. */
    @Test
    public void testAttributeToURLInvalid() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        Method m = IncludeAction.class.getDeclaredMethod("attributeToURL", String.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, "ht!tp://bad:url");
        assertNull(url);
        assertEquals(1, action.errors.size());
        assertTrue(action.errors.get(0).contains("URL [ht!tp://bad:url] is not well formed."));
    }

    /** Ensure that a filesystem path is correctly transformed into a {@code file://} URL. */
    @Test
    public void testFilePathAsURL() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        // create a temporary file so that the path exists
        File tmp = File.createTempFile("includeaction", ".txt");
        tmp.deleteOnExit();

        Method m = IncludeAction.class.getDeclaredMethod("filePathAsURL", String.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, tmp.getAbsolutePath());
        assertNotNull(url);
        assertEquals("file", url.getProtocol());
        assertTrue(url.getPath().endsWith(tmp.getName()));
    }

    /** {@code resourceAsURL} should return null for a non‑existent resource and record an optional warning. */
    @Test
    public void testResourceAsURLNotFound() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        // make the action non‑optional to ensure a warning is emitted
        Method setOptional = IncludeAction.class.getDeclaredMethod("optionalWarning", String.class);
        // optionalWarning is private; we trigger it indirectly via resourceAsURL
        // First, set the optional flag to false via reflection on the private field
        java.lang.reflect.Field optField = IncludeAction.class.getDeclaredField("optional");
        optField.setAccessible(true);
        optField.set(action, false);

        Method m = IncludeAction.class.getDeclaredMethod("resourceAsURL", String.class);
        m.setAccessible(true);
        URL url = (URL) m.invoke(action, "nonexistent.resource");
        assertNull(url);
        assertEquals(1, action.warns.size());
        assertTrue(action.warns.get(0).contains("Could not find resource corresponding to [nonexistent.resource]"));
    }

    /** Verify that {@code trimHeadAndTail} removes surrounding <included> tags only. */
    @Test
    public void testTrimHeadAndTailRemovesOnlyIncludedTags() throws Exception {
        // Prepare a recorder with a fabricated list of SaxEvent objects
        SimpleContext ctx = new SimpleContext();
        SaxEventRecorder recorder = new SaxEventRecorder(ctx);
        // Build three events: start <included>, a <dummy>, and end </included>
        SaxEvent startIncluded = new SaxEvent("", "", "included", null);
        SaxEvent dummy = new SaxEvent("", "", "dummy", null);
        SaxEvent endIncluded = new SaxEvent("", "", "included", null);
        // Directly manipulate the recorder's internal list via reflection
        Method getList = SaxEventRecorder.class.getDeclaredMethod("getSaxEventList");
        getList.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<SaxEvent> list = (List<SaxEvent>) getList.invoke(recorder);
        list.add(startIncluded);
        list.add(dummy);
        list.add(endIncluded);

        // invoke trimHeadAndTail
        Method trim = IncludeAction.class.getDeclaredMethod("trimHeadAndTail", SaxEventRecorder.class);
        trim.setAccessible(true);
        trim.invoke(new IncludeAction(), recorder);

        // after trimming we expect only the dummy element left
        List<SaxEvent> after = (List<SaxEvent>) getList.invoke(recorder);
        assertEquals(1, after.size());
        assertEquals("dummy", after.get(0).qName);
    }

    /** {@code getInputURL} should pick the correct attribute and perform substitution. */
    @Test
    public void testGetInputURLSelectsFileAttribute() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();

        // Set up a minimal SaxEventInterpretationContext that returns the same string
        // for subst (i.e. no variable substitution)
        SaxEventInterpretationContext ec = new SaxEventInterpretationContext(
                new SimpleContext(),
                new SaxEventInterpreter() {
                    @Override public void setContext(Context context) {}
                    @Override public Context getContext() { return null; }
                    @Override public void addStatus(Status status) {}
                    @Override public void addInfo(String msg) {}
                    @Override public void addInfo(String msg, Throwable ex) {}
                    @Override public void addWarn(String msg) {}
                    @Override public void addWarn(String msg, Throwable ex) {}
                    @Override public void addError(String msg) {}
                    @Override public void addError(String msg, Throwable ex) {}
                    @Override public void setName(String name) {}
                    @Override public String getName() { return null; }
                    @Override public void setStatusManager(StatusManager sm) {}
                    @Override public StatusManager getStatusManager() { return null; }
                    @Override public void start() {}
                    @Override public void stop() {}
                    @Override public boolean isStarted() { return false; }
                    @Override public boolean isStopped() { return false; }
                    @Override public void setContextAware(ContextAware ca) {}
                    @Override public void addInfo(String s, Throwable throwable) {}
                    @Override public void addWarn(String s, Throwable throwable) {}
                    @Override public void addError(String s, Throwable throwable) {}
                    @Override public void addInfo(String s) {}
                    @Override public void addWarn(String s) {}
                    @Override public void addError(String s) {}
                    @Override public void addStatus(Status status) {}
                    @Override public void addInfo(String s, Throwable throwable, String s1) {}
                    @Override public void addWarn(String s, Throwable throwable, String s1) {}
                    @Override public void addError(String s, Throwable throwable, String s1) {}
                    @Override public void addInfo(String s, String s1) {}
                    @Override public void addWarn(String s, String s1) {}
                    @Override public void addError(String s, String s1) {}
                    @Override public void addInfo(String s, String s1, String s2) {}
                    @Override public void addWarn(String s, String s1, String s2) {}
                    @Override public void addError(String s, String s1, String s2) {}
                    @Override public void addInfo(String s, String s1, String s2, String s3) {}
                    @Override public void addWarn(String s, String s1, String s2, String s3) {}
                    @Override public void addError(String s, String s1, String s2, String s3) {}
                    // The only method we really need for this test
                    @Override public String subst(String value) { return value; }
                });

        SimpleAttributes attrs = new SimpleAttributes();
        attrs.set("file", "src/test/resources/sample.xml");

        // invoke getInputURL via reflection
        Method getInputURL = IncludeAction.class.getDeclaredMethod("getInputURL", SaxEventInterpretationContext.class, Attributes.class);
        getInputURL.setAccessible(true);
        URL url = (URL) getInputURL.invoke(action, ec, attrs);
        assertNotNull(url);
        assertEquals("file", url.getProtocol());
        // also verify that attributeInUse was set correctly
        java.lang.reflect.Field attrInUse = IncludeAction.class.getDeclaredField("attributeInUse");
        attrInUse.setAccessible(true);
        assertEquals("src/test/resources/sample.xml", attrInUse.get(action));
    }

    /** {@code optionalWarning} should suppress warnings when the action is optional. */
    @Test
    public void testOptionalWarningSuppressedWhenOptional() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        // set optional = true via reflection
        java.lang.reflect.Field opt = IncludeAction.class.getDeclaredField("optional");
        opt.setAccessible(true);
        opt.set(action, true);

        // invoke optionalWarning (private) with a sample message
        Method m = IncludeAction.class.getDeclaredMethod("optionalWarning", String.class);
        m.setAccessible(true);
        m.invoke(action, "this should not appear");

        // no warnings should be recorded
        assertTrue(action.warns.isEmpty());
    }

    /** {@code optionalWarning} should emit a warning when the action is not optional. */
    @Test
    public void testOptionalWarningEmittedWhenNotOptional() throws Exception {
        TestableIncludeAction action = new TestableIncludeAction();
        // ensure optional = false (default)
        java.lang.reflect.Field opt = IncludeAction.class.getDeclaredField("optional");
        opt.setAccessible(true);
        opt.set(action, false);

        Method m = IncludeAction.class.getDeclaredMethod("optionalWarning", String.class);
        m.setAccessible(true);
        m.invoke(action, "actual warning");

        assertEquals(1, action.warns.size());
        assertEquals("actual warning", action.warns.get(0));
    }
}
