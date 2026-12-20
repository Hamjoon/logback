package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

class AppenderModel_makeNewInstance_Test {

    /**
     * Simple subclass that makes the protected method publicly accessible for testing.
     */
    private static class TestableAppenderModel extends AppenderModel {

        @Override
        public AppenderModel makeNewInstance() {
            // Delegate to the original protected implementation
            return super.makeNewInstance();
        }
    }

    @Test
    void makeNewInstance_returnsNewAppenderModelInstance() {
        // given
        TestableAppenderModel original = new TestableAppenderModel();
        // when
        AppenderModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(AppenderModel.class, newInstance, "Returned object should be an instance of AppenderModel");
        // The new instance must be a different object from the original one
        assertNotSame(original, newInstance, "makeNewInstance() should create a distinct object");
    }

    /**
     * Verify that {@code makeNewInstance()} returns a non‑null instance of {@link AppenderModel}.
     */
    @Test
    void makeNewInstance_returnsNonNullAppenderModelInstance() {
        // given
        TestableAppenderModel original = new TestableAppenderModel();
        // when
        AppenderModel newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertInstanceOf(AppenderModel.class, newInstance, "Returned object should be an instance of AppenderModel");
    }

    /**
     * Verify that each call to {@code makeNewInstance()} yields a distinct object
     * (i.e., reference inequality).
     */
    @Test
    void makeNewInstance_returnsDifferentObjectOnEachCall() {
        // given
        TestableAppenderModel original = new TestableAppenderModel();
        // when
        AppenderModel firstInstance = original.makeNewInstance();
        AppenderModel secondInstance = original.makeNewInstance();
        // then
        assertNotNull(firstInstance, "First instance should not be null");
        assertNotNull(secondInstance, "Second instance should not be null");
        assertNotSame(firstInstance, secondInstance, "Two successive calls must return distinct instances");
    }
}
