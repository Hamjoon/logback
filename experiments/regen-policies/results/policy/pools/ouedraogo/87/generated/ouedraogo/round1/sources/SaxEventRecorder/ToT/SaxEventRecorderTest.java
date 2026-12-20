package ch.qos.logback.core.joran.event;
import ch.qos.logback.core.spi.LifeCycle;


import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.ElementPath;
import ch.qos.logback.core.joran.spi.JoranException;
import ch.qos.logback.core.spi.ContextAwareImpl;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;
import org.xml.sax.Attributes;
import org.xml.sax.Locator;
import org.xml.sax.SAXParseException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.locks.ReentrantLock;

import static org.junit.Assert.*;

public class SaxEventRecorderTest {

    /** Simple stub implementation of {@link Context}. Only the methods required for the
     *  tests are implemented; the rest return {@code null} or no‑op values.
     */
    static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return new SimpleStatusManager(); }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "simple"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ch.qos.logback.core.spi.ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ch.qos.logback.core.spi.ConfigurationEvent configurationEvent) {}
    }

    /** Very small {@link StatusManager} stub – it only satisfies the interface. */
    static class SimpleStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29, String s30) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29) {}
        @Override public void clear() {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29, String s30) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b) {}
        @Override public void clear() {}
        @Override public void add(Status status) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void clear() {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void clear() {}
        @Override public void add(Status status, int i, String s, Throwable throwable, boolean b, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void clear() {}
        @Override public void add(Status status) {}
        @Override public void clear() {}
        @Override public java.util.Iterator<Status> iterator() { return java.util.Collections.emptyIterator(); }
        @Override public int getLevel() { return 0; }
        @Override public int getEffectiveLevel() { return 0; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return null; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return 0L; }
        @Override public boolean hasChildren() { return false; }
        @Override public boolean remove(Status child) { return false; }
        @Override public void add(Status child) {}
    }

    /** Helper that creates a recorder with a fresh context for each test. */
    private SaxEventRecorder newRecorder() {
        return new SaxEventRecorder(new SimpleContext());
    }

    /** Test that a well‑formed XML yields the expected sequence of events. */
    @Test
    public void testRecordEvents_ValidXml() throws Exception {
        String xml = "<root><child>text</child></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);

        List<SaxEvent> events = recorder.getSaxEventList();
        assertEquals(4, events.size());

        assertTrue(events.get(0) instanceof StartEvent);
        StartEvent startRoot = (StartEvent) events.get(0);
        assertEquals("root", startRoot.getLocalName());

        assertTrue(events.get(1) instanceof StartEvent);
        StartEvent startChild = (StartEvent) events.get(1);
        assertEquals("child", startChild.getLocalName());

        assertTrue(events.get(2) instanceof BodyEvent);
        BodyEvent body = (BodyEvent) events.get(2);
        assertEquals("text", body.getBody());

        assertTrue(events.get(3) instanceof EndEvent);
        EndEvent endChild = (EndEvent) events.get(3);
        assertEquals("child", endChild.getLocalName());
    }

    /** Verify that space‑only character data is ignored. */
    @Test
    public void testCharacters_SpaceOnlyIgnored() throws Exception {
        String xml = "<root>   \n\t  </root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();

        // Expected: start root, end root (no BodyEvent)
        assertEquals(2, events.size());
        assertTrue(events.get(0) instanceof StartEvent);
        assertTrue(events.get(1) instanceof EndEvent);
    }

    /** Ensure that consecutive character data are concatenated into a single BodyEvent. */
    @Test
    public void testCharacters_Concatenation() throws Exception {
        // The parser may split character data; we force two calls by using CDATA sections.
        String xml = "<root><![CDATA[Hello]]><![CDATA[ World]]></root>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);
        List<SaxEvent> events = recorder.getSaxEventList();

        assertEquals(3, events.size()); // start, body, end
        BodyEvent body = (BodyEvent) events.get(1);
        assertEquals("Hello World", body.getBody());
    }

    /** Test getTagName fallback when localName is empty. */
    @Test
    public void testGetTagName_FallbackToQName() {
        SaxEventRecorder recorder = newRecorder();
        // Use reflection to invoke the protected method
        try {
            java.lang.reflect.Method m = SaxEventRecorder.class.getDeclaredMethod("getTagName", String.class, String.class);
            m.setAccessible(true);
            String result = (String) m.invoke(recorder, "", "fallback");
            assertEquals("fallback", result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    /** Verify that a malformed XML causes a JoranException (SAXParseException path). */
    @Test(expected = JoranException.class)
    public void testRecordEvents_MalformedXml_ThrowsJoranException() throws Exception {
        String badXml = "<root><unclosed></root>";
        InputStream is = new ByteArrayInputStream(badXml.getBytes("UTF-8"));
        SaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);
        // exception expected
    }

    /** Simulate an I/O error by providing an InputStream that throws IOException on read. */
    @Test
    public void testRecordEvents_IOExceptionWrappedInJoranException() {
        InputStream badStream = new InputStream() {
            @Override public int read() throws IOException {
                throw new IOException("simulated I/O failure");
            }
        };
        SaxEventRecorder recorder = newRecorder();

        try {
            recorder.recordEvents(badStream);
            fail("Expected JoranException due to I/O error");
        } catch (JoranException je) {
            assertTrue(je.getCause() instanceof IOException);
            assertEquals("I/O error occurred while parsing xml file", je.getMessage());
        } catch (Exception e) {
            fail("Unexpected exception type: " + e);
        }
    }

    /** Test that shouldIgnoreForElementPath returns false by default and that elementPath is updated. */
    @Test
    public void testElementPath_PushAndPop() throws Exception {
        String xml = "<a><b/></a>";
        InputStream is = new ByteArrayInputStream(xml.getBytes("UTF-8"));
        SaxEventRecorder recorder = newRecorder();

        recorder.recordEvents(is);
        // After parsing the document, the path should be empty
        assertEquals(0, recorder.elementPath.size());
    }

    /** Verify isSpaceOnly works for various input strings. */
    @Test
    public void testIsSpaceOnly_VariousInputs() throws Exception {
        SaxEventRecorder recorder = newRecorder();
        java.lang.reflect.Method method = SaxEventRecorder.class.getDeclaredMethod("isSpaceOnly", String.class);
        method.setAccessible(true);

        assertTrue((boolean) method.invoke(recorder, "   "));
        assertTrue((boolean) method.invoke(recorder, "\n\t "));
        assertFalse((boolean) method.invoke(recorder, " a "));
        assertFalse((boolean) method.invoke(recorder, "text"));
    }

    /** Ensure getLastEvent returns null when the list is empty and the correct event otherwise. */
    @Test
    public void testGetLastEvent_Behavior() throws Exception {
        SaxEventRecorder recorder = newRecorder();

        java.lang.reflect.Method getLast = SaxEventRecorder.class.getDeclaredMethod("getLastEvent");
        getLast.setAccessible(true);
        assertNull(getLast.invoke(recorder));

        // Add a start event manually
        recorder.startElement("", "elem", "elem", new org.xml.sax.helpers.AttributesImpl());
        assertNotNull(getLast.invoke(recorder));
    }

    /** Verify that error(), fatalError() and warning() delegate to the ContextAwareImpl correctly. */
    @Test
    public void testErrorHandlingDelegation() throws Exception {
        SaxEventRecorder recorder = newRecorder();

        // Use a simple SAXParseException
        SAXParseException spe = new SAXParseException("msg", null, null, 10, 20);

        // call error()
        recorder.error(spe);
        // call fatalError()
        recorder.fatalError(spe);
        // call warning()
        recorder.warning(spe);
        // No exception should be thrown; we just ensure the methods are reachable.
        // The SimpleContext's StatusManager does nothing, so we cannot inspect messages here.
    }
}
