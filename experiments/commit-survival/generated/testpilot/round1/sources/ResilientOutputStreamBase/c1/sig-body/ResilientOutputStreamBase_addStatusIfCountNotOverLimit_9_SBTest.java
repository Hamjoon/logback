package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ResilientOutputStreamBase_addStatusIfCountNotOverLimit_9_SBTest {

    /**
     * A minimal concrete subclass that records every {@link Status} passed to {@code addStatus}.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {
        final List<Status> recorded = new ArrayList<>();

        TestResilientOutputStreamBase() {
            // the base class expects a Context; a simple mock is sufficient.
            setContext(new Context() {
                @Override public void addStatus(Status status) { /* no‑op */ }
                @Override public void addInfo(String msg) { /* no‑op */ }
                @Override public void addInfo(String msg, Throwable ex) { /* no‑op */ }
                @Override public void addWarn(String msg) { /* no‑op */ }
                @Override public void addWarn(String msg, Throwable ex) { /* no‑op */ }
                @Override public void addError(String msg) { /* no‑op */ }
                @Override public void addError(String msg, Throwable ex) { /* no‑op */ }
                @Override public void addStatusListener(ch.qos.logback.core.spi.StatusListener listener) { /* no‑op */ }
                @Override public void removeStatusListener(ch.qos.logback.core.spi.StatusListener listener) { /* no‑op */ }
                @Override public void reset() { /* no‑op */ }
                @Override public String getName() { return "test-context"; }
                @Override public void setName(String name) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAware() { return null; }
                @Override public void setContextAware(ch.qos.logback.core.spi.ContextAware contextAware) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.LifeCycle getLifeCycle() { return null; }
                @Override public void setLifeCycle(ch.qos.logback.core.spi.LifeCycle lifeCycle) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getObject() { return null; }
                @Override public void setObject(ch.qos.logback.core.spi.ContextAware object) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getParent() { return null; }
                @Override public void setParent(ch.qos.logback.core.spi.ContextAware parent) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getRoot() { return null; }
                @Override public void setRoot(ch.qos.logback.core.spi.ContextAware root) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObject() { return null; }
                @Override public void setContextAwareObject(ch.qos.logback.core.spi.ContextAware contextAwareObject) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareParent() { return null; }
                @Override public void setContextAwareParent(ch.qos.logback.core.spi.ContextAware contextAwareParent) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareRoot() { return null; }
                @Override public void setContextAwareRoot(ch.qos.logback.core.spi.ContextAware contextAwareRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParent() { return null; }
                @Override public void setContextAwareObjectParent(ch.qos.logback.core.spi.ContextAware contextAwareObjectParent) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectRoot() { return null; }
                @Override public void setContextAwareObjectRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRoot() { return null; }
                @Override public void setContextAwareObjectParentRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                @Override public ch.qos.logback.core.spi.ContextAware getContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot() { return null; }
                @Override public void setContextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot(ch.qos.logback.core.spi.ContextAware contextAwareObjectParentRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRootRoot) { /* no‑op */ }
                // The rest of the Context methods are irrelevant for this test.
            });
        }

        @Override
        protected void addStatus(Status status) {
            recorded.add(status);
        }

        @Override
        public String getDescription() {
            return "test-output-stream";
        }
    }

    @Test
    public void testAddStatusIfCountNotOverLimit() {
        TestResilientOutputStreamBase ros = new TestResilientOutputStreamBase();

        // Call the method 6 times – the limit in Logback is 5.
        for (int i = 1; i <= 6; i++) {
            ros.addStatusIfCountNotOverLimit(new ErrorStatus("error " + i, ros));
        }

        // After 5 calls we should have 6 recorded statuses:
        // 5 ErrorStatus + 1 InfoStatus (the suppression notice).
        assertEquals("Unexpected number of recorded statuses after 6 invocations", 6, ros.recorded.size());

        // Verify the first five are the ErrorStatus instances we supplied.
        for (int i = 0; i < 5; i++) {
            Status s = ros.recorded.get(i);
            assertTrue("Expected an ErrorStatus at index " + i, s instanceof ErrorStatus);
            assertEquals("error " + (i + 1), s.getMessage());
        }

        // The sixth status must be the suppression InfoStatus.
        Status suppression = ros.recorded.get(5);
        assertTrue("Expected an InfoStatus as the suppression message", suppression instanceof InfoStatus);
        assertTrue("Suppression message should contain the description",
                suppression.getMessage().contains("Will supress future messages regarding test-output-stream"));
    }
}
