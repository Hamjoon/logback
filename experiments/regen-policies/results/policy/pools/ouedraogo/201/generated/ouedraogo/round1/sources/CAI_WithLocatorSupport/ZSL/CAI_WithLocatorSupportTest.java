package ch.qos.logback.core.joran.spi;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.status.StatusManager;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.event.BodyEvent;
import ch.qos.logback.core.joran.event.EndEvent;
import ch.qos.logback.core.joran.event.StartEvent;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.xml.sax.Locator;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class CAI_WithLocatorSupportTest {

    /** Simple {@link Context} implementation – only the methods used by the
     *  code under test are needed. */
    private static class SimpleContext implements Context {
        @Override public StatusManager getStatusManager() { return null; }
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Minimal {@link Locator} stub that returns fixed line/column numbers. */
    private static class FixedLocator implements Locator {
        private final int line;
        private final int column;

        FixedLocator(int line, int column) {
            this.line = line;
            this.column = column;
        }

        @Override public String getPublicId() { return null; }
        @Override public String getSystemId() { return null; }
        @Override public int getLineNumber() { return line; }
        @Override public int getColumnNumber() { return column; }
    }

    private Context testContext;
    private SaxEventInterpreter mockInterpreter;
    private CAI_WithLocatorSupport cai;

    @Before
    public void setUp() throws Exception {
        testContext = new SimpleContext();

        // Create a Mockito mock of SaxEventInterpreter – a concrete class, so it is allowed.
        mockInterpreter = Mockito.mock(SaxEventInterpreter.class);

        // The mock must behave like a real SaxEventInterpreter regarding the
        // package‑private 'locator' field.  We set that field via reflection.
        // The field is package‑private (default) – reflection works fine.
        // Initially we set it to null; individual tests will change it.
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(mockInterpreter, null);

        // Instantiate the class under test.  The constructor is package‑private,
        // but the test class lives in the same package, so we can access it.
        cai = new CAI_WithLocatorSupport(testContext, mockInterpreter);
    }

    /**
     * Verify that {@code getOrigin()} returns a string containing the fully
     * qualified interpreter class name together with the line and column
     * numbers supplied by the {@link Locator}.
     */
    @Test
    public void testGetOrigin_WithLocator() throws Exception {
        // Arrange – give the interpreter a locator with known line/column.
        FixedLocator locator = new FixedLocator(10, 20);
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(mockInterpreter, locator);

        // Act – invoke the protected getOrigin() via reflection.
        Method getOriginMethod = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);
        Object originObj = getOriginMethod.invoke(cai);
        assertNotNull("origin must not be null", originObj);
        String origin = originObj.toString();

        // Assert – the string must contain the class name and the exact line/column.
        String expectedPrefix = SaxEventInterpreter.class.getName() + "@";
        assertTrue("origin should start with interpreter class name",
                origin.startsWith(expectedPrefix));
        assertTrue("origin should contain line number",
                origin.contains("10"));
        assertTrue("origin should contain column number",
                origin.contains("20"));
    }

    /**
     * Verify that when no {@link Locator} is attached to the interpreter,
     * {@code getOrigin()} falls back to the “NA:NA” placeholder.
     */
    @Test
    public void testGetOrigin_WithoutLocator() throws Exception {
        // Ensure the locator field is null (it is by default from setUp()).
        Field locatorField = SaxEventInterpreter.class.getDeclaredField("locator");
        locatorField.setAccessible(true);
        locatorField.set(mockInterpreter, null);

        // Invoke getOrigin().
        Method getOriginMethod = CAI_WithLocatorSupport.class.getDeclaredMethod("getOrigin");
        getOriginMethod.setAccessible(true);
        Object originObj = getOriginMethod.invoke(cai);
        assertNotNull("origin must not be null", originObj);
        String origin = originObj.toString();

        // Expected format “…@NA:NA”.
        String expectedSuffix = "@NA:NA";
        assertTrue("origin should end with NA:NA when locator is absent",
                origin.endsWith(expectedSuffix));
    }

    /**
     * The {@code CAI_WithLocatorSupport} class inherits all {@link ContextAwareImpl}
     * error‑reporting methods.  This test ensures that calling {@code addError}
     * does not throw and that the message is recorded (the stub {@link Context}
     * does not store statuses, so we only verify that no exception propagates).
     */
    @Test
    public void testAddErrorDoesNotThrow() {
        // The method is inherited; we just call it to make sure the call path works.
        // No exception should be thrown even though the underlying Context is a stub.
        cai.addError("sample error message");
        // Also test the overload that accepts a Throwable.
        cai.addError("error with throwable", new RuntimeException("boom"));
    }

    /**
     * Verify that {@code getTagName} correctly prefers the local name and falls
     * back to the qualified name when the local name is empty or null.
     */
    @Test
    public void testGetTagName() throws Exception {
        Method getTagNameMethod = SaxEventInterpreter.class.getDeclaredMethod(
                "getTagName", String.class, String.class);
        getTagNameMethod.setAccessible(true);
        SaxEventInterpreter interpreter = Mockito.mock(SaxEventInterpreter.class);

        // Case 1: non‑empty local name.
        String tag1 = (String) getTagNameMethod.invoke(interpreter, "local", "qName");
        assertEquals("local", tag1);

        // Case 2: null local name – should fall back to qName.
        String tag2 = (String) getTagNameMethod.invoke(interpreter, null, "fallback");
        assertEquals("fallback", tag2);

        // Case 3: empty local name – also falls back.
        String tag3 = (String) getTagNameMethod.invoke(interpreter, "", "fallback2");
        assertEquals("fallback2", tag3);
    }
}
