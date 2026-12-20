package ch.qos.logback.core.model.processor;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.spi.StatusManager;
import ch.qos.logback.core.spi.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.model.processor.DependencyDefinition;
import ch.qos.logback.core.joran.GenericXMLConfigurator;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * Unit tests for {@link ImportModelHandler}.
 *
 * The tests use only the public API that is listed in the problem statement.
 * A very small stub implementation of {@link Context} and {@link StatusManager}
 * is provided so that the handler can be instantiated without pulling in the
 * whole Logback implementation.
 */
public class ImportModelHandlerTest {

    /**
     * Minimal {@link Context} implementation required for the tests.
     */
    private static class StubContext implements Context {

        private final StatusManager statusManager = new StubStatusManager();

        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { /* no‑op */ }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { /* no‑op */ }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) { /* no‑op */ }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) { /* no‑op */ }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { /* no‑op */ }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { /* no‑op */ }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { /* no‑op */ }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { /* no‑op */ }
    }

    /**
     * Minimal {@link StatusManager} implementation that simply stores
     * {@link Status} objects in a list.
     */
    private static class StubStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        // The remaining methods of StatusManager are not needed for the tests
        // and are therefore left with empty bodies / default returns.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, int j) {}
        @Override public void add(Status status, int i, String s) {}
        @Override public void add(Status status, int i, String s, String s2) {}
        @Override public void add(Status status, int i, String s, String s2, String s3) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, String s, String s2) {}
        @Override public void add(Status status, String s, String s2, String s3) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s4_2, String s5_2) {}
        @Override public void add(Status status, String s, String s2) {}
        @Override public void add(Status status, String s, String s2, String s3) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t, String s2) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24) {}
        @Override public void add(Status status, String s, String s2) {}
        @Override public void add(Status status, String s, String s2, String s3) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t, String s2) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, String s, String s2) {}
        @Override public void add(Status status, String s, String s2, String s3) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t, String s2) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t) {}
        @Override public void add(Status status, String s, Throwable t, String s2) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, Throwable t, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, String s, String s2) {}
        @Override public void add(Status status, String s, String s2, String s3) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, String s, String s2) {}
        @Override public void add(Status status, String s, String s2, String s3) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, String s) {}
        @Override public void add(Status status) {}
        @Override public void add(Status status, Throwable t) {}
    }

    /**
     * Subclass that records the last warning message emitted via {@code addWarn}.
     */
    private static class TestableImportModelHandler extends ImportModelHandler {
        private String lastWarn;

        TestableImportModelHandler(Context ctx) {
            super(ctx);
        }

        @Override
        public void addWarn(String msg) {
            this.lastWarn = msg;
        }

        String getLastWarn() {
            return lastWarn;
        }
    }

    /** Helper to create a fresh ModelInterpretationContext for each test. */
    private ModelInterpretationContext newMic() {
        return new ModelInterpretationContext(new StubContext());
    }

    @Test
    public void testMakeInstanceAndSupportedModelClass() {
        Context ctx = new StubContext();
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);
        ModelHandlerBase handlerBase = ImportModelHandler.makeInstance(ctx, mic);
        assertThat(handlerBase, instanceOf(ImportModelHandler.class));
        ImportModelHandler handler = (ImportModelHandler) handlerBase;
        assertEquals(ImportModel.class, handler.getSupportedModelClass());
    }

    @Test
    public void testExtractStemValid() {
        ImportModelHandler handler = new ImportModelHandler(new StubContext());
        assertEquals("MyClass", handler.extractStem("com.example.MyClass"));
        assertEquals("X", handler.extractStem("X.Y.X"));
    }

    @Test
    public void testExtractStemEdgeCases() {
        ImportModelHandler handler = new ImportModelHandler(new StubContext());

        // null input
        assertNull(handler.extractStem(null));

        // no dot present
        assertNull(handler.extractStem("NoDotClass"));

        // trailing dot
        assertNull(handler.extractStem("com.example."));
    }

    @Test
    public void testHandleEmptyClassNameProducesWarning() throws Exception {
        TestableImportModelHandler handler = new TestableImportModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName("   "); // spaces only

        handler.handle(mic, model);

        assertThat(handler.getLastWarn(), equalTo("Empty className not allowed"));
        // No import should have been added
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleInvalidFormatProducesWarning() throws Exception {
        TestableImportModelHandler handler = new TestableImportModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName("InvalidClassNameWithoutDot");

        handler.handle(mic, model);

        assertThat(handler.getLastWarn(),
                equalTo("[InvalidClassNameWithoutDot] could not be imported due to incorrect format"));
        assertTrue(mic.getImportMapCopy().isEmpty());
    }

    @Test
    public void testHandleValidImportAddsToContext() throws Exception {
        TestableImportModelHandler handler = new TestableImportModelHandler(new StubContext());
        ModelInterpretationContext mic = newMic();

        ImportModel model = new ImportModel();
        model.setClassName("org.example.ValidClass");

        handler.handle(mic, model);

        // No warning expected
        assertNull(handler.getLastWarn());

        // The import map should contain the stem -> fully qualified name mapping
        Map<String, String> imports = mic.getImportMapCopy();
        assertThat(imports.keySet(), hasItem("ValidClass"));
        assertEquals("org.example.ValidClass", mic.getImport("ValidClass"));
    }
}
