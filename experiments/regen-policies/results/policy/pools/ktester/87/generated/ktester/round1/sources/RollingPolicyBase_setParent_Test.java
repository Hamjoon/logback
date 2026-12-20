package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.File;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_setParent_Test {

    /**
     * Minimal concrete implementation of {@link RollingPolicyBase}.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            // no‑op for testing
        }

        @Override
        public void stop() {
            // no‑op for testing
        }

        @Override
        public String getActiveFileName() {
            // not needed for the tests
            return null;
        }

        @Override
        public void rollover() throws RolloverFailure {
            // no‑op – the test does not need any rolling behaviour
        }
    }

    /**
     * Simple subclass of {@link FileAppender} used to verify that subclasses are accepted.
     */
    private static class MyFileAppender extends FileAppender<Object> {
        // No additional behaviour needed for the test.
    }

    /**
     * Helper to read the private {@code parent} field via reflection.
     */
    private static FileAppender<?> getParentField(RollingPolicyBase policy) throws Exception {
        Field f = RollingPolicyBase.class.getDeclaredField("parent");
        f.setAccessible(true);
        return (FileAppender<?>) f.get(policy);
    }

    /**
     * Helper to read the private {@code compressionMode} field via reflection.
     */
    private static CompressionMode getCompressionModeField(RollingPolicyBase policy) throws Exception {
        Field f = RollingPolicyBase.class.getDeclaredField("compressionMode");
        f.setAccessible(true);
        return (CompressionMode) f.get(policy);
    }

    private static Stream<Arguments> parentAssignmentProvider() {
        return Stream.of(Arguments.of("non‑null appender", mock(FileAppender.class), false), Arguments.of("null appender", null, true));
    }

    @Test
    void setParent_assignsAppenderAndAffectsRelatedMethods(@Mock FileAppender<?> mockAppender) {
        // GIVEN: a mocked FileAppender that returns a known file path and prudent flag
        when(mockAppender.getFile()).thenReturn("logs/app.log");
        when(mockAppender.isPrudent()).thenReturn(true);
        TestRollingPolicy policy = new TestRollingPolicy();
        // WHEN: the parent appender is set
        policy.setParent(mockAppender);
        // THEN: the policy should expose information derived from the parent
        assertEquals("logs/app.log", policy.getParentsRawFileProperty(), "The raw file property should reflect the parent's file path");
        assertTrue(policy.isParentPrudent(), "The policy should report the parent as prudent when the appender is prudent");
    }

    @Test
    void setParent_nonNullStoresReference(@Mock FileAppender<?> mockAppender) throws Exception {
        // GIVEN a mocked non‑null appender
        TestRollingPolicy policy = new TestRollingPolicy();
        // WHEN setParent is invoked
        policy.setParent(mockAppender);
        // THEN the private parent field holds the same instance
        assertSame(mockAppender, getParentField(policy), "parent field should reference the provided non‑null appender");
    }

    @Test
    void setParent_nullClearsReference() throws Exception {
        // GIVEN a policy that already has a parent
        TestRollingPolicy policy = new TestRollingPolicy();
        FileAppender<?> first = mock(FileAppender.class);
        policy.setParent(first);
        assertNotNull(getParentField(policy), "pre‑condition: parent must be set");
        // WHEN setParent(null) is called
        policy.setParent(null);
        // THEN the parent field becomes null
        assertNull(getParentField(policy), "parent field should be cleared (null) after setParent(null)");
    }

    @Test
    void setParent_overwritesPreviousReference(@Mock FileAppender<?> first, @Mock FileAppender<?> second) throws Exception {
        // GIVEN a policy with an initial parent
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setParent(first);
        assertSame(first, getParentField(policy), "pre‑condition: first parent must be stored");
        // WHEN a second appender is set
        policy.setParent(second);
        // THEN the field now points to the second instance
        assertSame(second, getParentField(policy), "parent field should be overwritten by the second appender");
    }

    @Test
    void setParent_genericStringAppender() throws Exception {
        // FileAppender<String> is a legal instantiation; due to type erasure it behaves like any other.
        @SuppressWarnings("unchecked")
        FileAppender<String> stringAppender = mock(FileAppender.class);
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setParent(stringAppender);
        assertSame(stringAppender, getParentField(policy), "parent field should accept a FileAppender<String> instance");
    }

    @Test
    void setParent_subclassInstance() throws Exception {
        MyFileAppender subAppender = new MyFileAppender();
        TestRollingPolicy policy = new TestRollingPolicy();
        policy.setParent(subAppender);
        assertSame(subAppender, getParentField(policy), "parent field should accept a subclass of FileAppender");
    }

    @Test
    void setParent_idempotentSameInstance(@Mock FileAppender<?> mockAppender) throws Exception {
        TestRollingPolicy policy = new TestRollingPolicy();
        // First assignment
        policy.setParent(mockAppender);
        FileAppender<?> afterFirst = getParentField(policy);
        // Second assignment with the *same* instance
        policy.setParent(mockAppender);
        FileAppender<?> afterSecond = getParentField(policy);
        assertSame(afterFirst, afterSecond, "Repeated setParent with the identical instance must leave the reference unchanged");
    }

    @Test
    void setParent_consecutiveNullsLeaveFieldNull() throws Exception {
        TestRollingPolicy policy = new TestRollingPolicy();
        // First null assignment
        policy.setParent(null);
        assertNull(getParentField(policy), "parent should be null after first null assignment");
        // Second null assignment
        policy.setParent(null);
        assertNull(getParentField(policy), "parent should remain null after second null assignment");
    }

    @Test
    void setParent_doesNotAlterCompressionMode(@Mock FileAppender<?> mockAppender) throws Exception {
        TestRollingPolicy policy = new TestRollingPolicy();
        // Capture the initial compression mode (default is NONE)
        CompressionMode before = getCompressionModeField(policy);
        assertEquals(CompressionMode.NONE, before, "pre‑condition: compressionMode should start as NONE");
        // Invoke setParent – this method should not touch compressionMode
        policy.setParent(mockAppender);
        CompressionMode after = getCompressionModeField(policy);
        assertSame(before, after, "compressionMode must remain unchanged after calling setParent");
    }

    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("parentAssignmentProvider")
    void setParent_parameterizedBehaviour(String description, FileAppender<?> appender, boolean expectNull) throws Exception {
        // GIVEN a fresh policy
        TestRollingPolicy policy = new TestRollingPolicy();
        // WHEN setParent is called with the supplied argument
        policy.setParent(appender);
        // THEN the internal parent field matches expectation
        FileAppender<?> actual = getParentField(policy);
        if (expectNull) {
            assertNull(actual, "parent field should be null for " + description);
        } else {
            assertSame(appender, actual, "parent field should store the provided instance for " + description);
        }
    }
}
