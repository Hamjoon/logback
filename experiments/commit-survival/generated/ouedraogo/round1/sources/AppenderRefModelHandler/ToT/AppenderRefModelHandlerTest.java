package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.model.Model;


import ch.qos.logback.core.Appender;
import ch.qos.logback.core.joran.JoranConstants;
import ch.qos.logback.core.model.AppenderRefModel;
import ch.qos.logback.core.spi.AppenderAttachable;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.*;

import static org.junit.Assert.*;

public class AppenderRefModelHandlerTest {

    /** --------------------------------------------------------------------
     *  Helper classes / methods
     *  ----------------------------------------------------------------- */

    /** Minimal AppenderAttachable implementation that records added appenders. */
    private static class SimpleAppenderAttachable<E> implements AppenderAttachable<E> {

        private final List<Appender<E>> attached = new ArrayList<>();

        @Override
        public void addAppender(Appender<E> newAppender) {
            attached.add(newAppender);
        }

        @Override
        public Iterator<Appender<E>> iteratorForAppenders() {
            return attached.iterator();
        }

        @Override
        public Appender<E> getAppender(String name) {
            for (Appender<E> a : attached) {
                if (name.equals(a.getName())) {
                    return a;
                }
            }
            return null;
        }

        @Override
        public boolean isAttached(Appender<E> appender) {
            return attached.contains(appender);
        }

        @Override
        public void detachAndStopAllAppenders() {
            attached.clear();
        }

        @Override
        public boolean detachAppender(Appender<E> appender) {
            return attached.remove(appender);
        }

        @Override
        public boolean detachAppender(String name) {
            Iterator<Appender<E>> it = attached.iterator();
            while (it.hasNext()) {
                Appender<E> a = it.next();
                if (name.equals(a.getName())) {
                    it.remove();
                    return true;
                }
            }
            return false;
        }
    }

    /** Very small StatusManager implementation that just records messages. */
    private static class RecordingStatusManager implements StatusManager {
        private final List<String> errors = new ArrayList<>();
        private final List<String> infos = new ArrayList<>();

        @Override
        public void add(Status status) {
            // The concrete Status classes are not part of the allowed API,
            // so we simply inspect the class name to decide what to record.
            String cn = status.getClass().getSimpleName().toLowerCase();
            if (cn.contains("error")) {
                errors.add(status.getMessage());
            } else {
                infos.add(status.getMessage());
            }
        }

        // The remaining methods of StatusManager are not required for the tests.
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void addInfo(String msg) { infos.add(msg); }
        @Override public void addInfo(String msg, Throwable ex) { infos.add(msg); }
        @Override public void addWarn(String msg) { infos.add(msg); }
        @Override public void addWarn(String msg, Throwable ex) { infos.add(msg); }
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
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3) {}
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
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30, boolean b31) {}
        @Override public void add(Status status, int i, boolean b) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, int i, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
        @Override public void add(Status status, int i, boolean b, boolean b2) {}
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
        @Override public void add(Status status, int i, boolean b, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void add(Status status) {}
        @Override public void clear() {}
        @Override public int getCount() { return 0; }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public void remove(Status status) {}
    }

    /** Creates a dummy Appender instance using a JDK proxy. */
    private static Appender<Object> createDummyAppender(final String name) {
        InvocationHandler handler = new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                String m = method.getName();
                if ("getName".equals(m)) {
                    return name;
                }
                if ("setName".equals(m) && args != null && args.length == 1) {
                    // ignore – name is immutable for the dummy
                    return null;
                }
                // All other methods are no‑ops or return null/false as appropriate.
                Class<?> returnType = method.getReturnType();
                if (returnType.equals(void.class)) {
                    return null;
                }
                if (returnType.equals(boolean.class)) {
                    return false;
                }
                if (returnType.isPrimitive()) {
                    return 0;
                }
                return null;
            }
        };
        @SuppressWarnings("unchecked")
        Appender<Object> proxy = (Appender<Object>) Proxy.newProxyInstance(
                Appender.class.getClassLoader(),
                new Class[]{Appender.class},
                handler);
        return proxy;
    }

    /** --------------------------------------------------------------------
     *  Test cases (one per method, covering normal and error paths)
     *  ----------------------------------------------------------------- */

    @Test
    public void testConstructorAndContextHandling() {
        // Context is not required for the logic we test; null is acceptable.
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        assertNotNull(handler);
        // The handler should initially not be in error state.
        assertFalse(handler.inError);
    }

    @Test
    public void testMakeInstanceFactoryMethod() {
        AppenderRefModelHandler handler = (AppenderRefModelHandler) AppenderRefModelHandler.makeInstance(null, null);
        assertNotNull(handler);
        assertTrue(handler instanceof AppenderRefModelHandler);
    }

    @Test
    public void testGetSupportedModelClass() {
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        Class<? extends Model> supported = handler.getSupportedModelClass();
        assertEquals(AppenderRefModel.class, supported);
    }

    @Test
    public void testHandleWhenTopObjectIsNotAppenderAttachable() throws Exception {
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.pushObject(new Object()); // push something that is NOT an AppenderAttachable

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("any");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        handler.handle(mic, model);

        // The handler should have recorded an error and set its internal flag.
        assertTrue("Handler should be in error state", handler.inError);
    }

    @Test
    public void testHandleSuccessfulAttachment() throws Exception {
        // Prepare the interpretation context with an appender bag containing a dummy appender.
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        Map<String, Object> objectMap = mic.getObjectMap();

        // Create dummy appender and place it in the APPENDER_BAG map.
        Appender<Object> dummyAppender = createDummyAppender("myAppender");
        Map<String, Appender> appenderBag = new HashMap<>();
        appenderBag.put("myAppender", dummyAppender);
        objectMap.put(JoranConstants.APPENDER_BAG, appenderBag);

        // Push an AppenderAttachable onto the object stack.
        SimpleAppenderAttachable<Object> attachable = new SimpleAppenderAttachable<>();
        mic.pushObject(attachable);

        // Build the model referencing the dummy appender.
        AppenderRefModel model = new AppenderRefModel();
        model.setRef("myAppender");

        // Execute the handler.
        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        handler.handle(mic, model);

        // Verify that the appender was attached.
        assertTrue("Appender should have been attached",
                attachable.isAttached(dummyAppender));
        // No error flag should be set.
        assertFalse(handler.inError);
    }

    @Test
    public void testAttachRefencedAppendersWhenAppenderMissing() throws Exception {
        // Context with an empty appender bag.
        ModelInterpretationContext mic = new ModelInterpretationContext(null);
        mic.getObjectMap().put(JoranConstants.APPENDER_BAG, new HashMap<String, Appender>());

        SimpleAppenderAttachable<Object> attachable = new SimpleAppenderAttachable<>();
        mic.pushObject(attachable);

        AppenderRefModel model = new AppenderRefModel();
        model.setRef("nonexistent");

        AppenderRefModelHandler handler = new AppenderRefModelHandler(null);
        // Directly invoke the package‑private method to focus on the missing‑appender branch.
        handler.attachRefencedAppenders(mic, model, attachable);

        // No appender should have been attached.
        assertTrue("No appender should be attached when name is missing",
                attachable.iteratorForAppenders().hasNext() == false);
        // The handler's inError flag remains untouched (the method only logs an error).
        assertFalse(handler.inError);
    }
}
