package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.StatusListenerModel;
import ch.qos.logback.core.status.StatusListener;
import ch.qos.logback.core.util.OptionHelper;
import ch.qos.logback.core.joran.action.BaseModelAction;
import ch.qos.logback.core.joran.action.Action;
import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.ContextAware;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.joran.spi.SaxEventInterpreter;
import ch.qos.logback.core.model.ComponentModel;
import ch.qos.logback.core.util.IncompatibleClassException;
import ch.qos.logback.core.util.DynamicClassLoadingException;
import ch.qos.logback.core.spi.ScanException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.xml.sax.Attributes;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link StatusListenerAction}.
 * The tests focus on the two protected methods that contain the only
 * logic in the class: {@code validPreconditions} and {@code buildCurrentModel}.
 *
 * Because the methods are protected we expose them through a small concrete
 * subclass defined inside the test class.  This also allows us to capture the
 * error message produced by {@code addError} without having to set up a full
 * Logback {@code Context}.
 */
public class StatusListenerActionTest {

    /** Simple stub implementation of {@link Context}. */
    private static class DummyContext implements Context {
        @Override public String getName() { return "dummy"; }
        @Override public void setName(String name) {}
        @Override public StatusManager getStatusManager() { return new DummyStatusManager(); }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void setObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public boolean isStopped() { return false; }
    }

    /** Minimal {@link StatusManager} implementation – it simply discards statuses. */
    private static class DummyStatusManager implements StatusManager {
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public int getCount() { return 0; }
        @Override public int getCountByLevel(int level) { return 0; }
        @Override public void add(Status status) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, int i, long l, long l1) {}
        @Override public void add(Status status, int i, long l, long l1, String s) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29, String s30) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29, String s30, String s31) {}
        @Override public void add(Status status, int i, long l, long l1, String s, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26, String s27, String s28, String s29, String s30, String s31, String s32) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, int i, long l, long l1) {}
        @Override public void add(Status status, long timestamp) {}
        @Override public void add(Status status, long timestamp, long i) {}
        @Override public void add(Status status, long timestamp, long i, long l) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25) {}
        @Override public void add(Status status, long timestamp, long i, long l, String s, String s1, String s2, String s3, String s4, String s5, String s6, String s7, String s8, String s9, String s10, String s11, String s12, String s13, String s14, String s15, String s16, String s17, String s18, String s19, String s20, String s21, String s22, String s23, String s24, String s25, String s26) {}
    }

    /** Minimal {@link SaxEventInterpreter} implementation – nothing to do. */
    private static class DummyInterpreter implements SaxEventInterpreter { }

    /** Concrete subclass exposing the protected methods and capturing error messages. */
    private static class TestableStatusListenerAction extends StatusListenerAction {
        String capturedError = null;

        @Override
        public void addError(String msg) {
            // Capture the error instead of delegating to ContextAwareBase
            this.capturedError = msg;
        }

        /** Public wrapper for the protected {@code validPreconditions}. */
        public boolean callValidPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.validPreconditions(ctx, name, attrs);
        }

        /** Public wrapper for the protected {@code buildCurrentModel}. */
        public Model callBuildCurrentModel(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
            return super.buildCurrentModel(ctx, name, attrs);
        }
    }

    /** Helper to create a dummy interpretation context – never null. */
    private SaxEventInterpretationContext createDummyContext() {
        return new SaxEventInterpretationContext(new DummyContext(), new DummyInterpreter());
    }

    @Test
    public void validPreconditions_ShouldReturnFalseAndReportError_WhenClassAttributeMissing() {
        // Arrange
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(null); // missing

        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = createDummyContext();
        String elementName = "statusListener";

        // Act
        boolean result = action.callValidPreconditions(ctx, elementName, attrs);

        // Assert
        assertFalse("Preconditions should fail when class attribute is missing", result);
        assertNotNull("Error message should be captured", action.capturedError);
        assertThat(action.capturedError, Matchers.allOf(
                Matchers.containsString("Missing class name for statusListener"),
                Matchers.containsString(elementName)
        ));
    }

    @Test
    public void validPreconditions_ShouldReturnTrue_WhenClassAttributePresent() {
        // Arrange
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn("com.example.MyStatusListener");

        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = createDummyContext();
        String elementName = "statusListener";

        // Act
        boolean result = action.callValidPreconditions(ctx, elementName, attrs);

        // Assert
        assertTrue("Preconditions should succeed when class attribute is provided", result);
        assertNull("No error should be recorded", action.capturedError);
    }

    @Test
    public void buildCurrentModel_ShouldCreateStatusListenerModel_WithCorrectClassName() throws Exception {
        // Arrange
        String expectedClassName = "com.example.MyListener";
        Attributes attrs = Mockito.mock(Attributes.class);
        Mockito.when(attrs.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(expectedClassName);

        TestableStatusListenerAction action = new TestableStatusListenerAction();
        SaxEventInterpretationContext ctx = createDummyContext();
        String elementName = "statusListener";

        // Act
        Model model = action.callBuildCurrentModel(ctx, elementName, attrs);

        // Assert basic type
        assertNotNull("Model should not be null", model);
        assertTrue("Model should be an instance of StatusListenerModel",
                model instanceof StatusListenerModel);

        // Try to retrieve the class name via reflection (the getter may not be public)
        String actualClassName = null;
        try {
            Method getter = model.getClass().getMethod("getClassName");
            actualClassName = (String) getter.invoke(model);
        } catch (NoSuchMethodException ignored) {
            // Fallback to field access
            try {
                Field f = null;
                Class<?> cur = model.getClass();
                while (cur != null && f == null) {
                    try {
                        f = cur.getDeclaredField("className");
                    } catch (NoSuchFieldException e) {
                        cur = cur.getSuperclass();
                    }
                }
                if (f != null) {
                    f.setAccessible(true);
                    actualClassName = (String) f.get(model);
                }
            } catch (Exception e) {
                // If we cannot read the value, fail the test
                fail("Unable to read className from StatusListenerModel");
            }
        }

        assertEquals("The class name stored in the model must match the attribute value",
                expectedClassName, actualClassName);
    }
}
