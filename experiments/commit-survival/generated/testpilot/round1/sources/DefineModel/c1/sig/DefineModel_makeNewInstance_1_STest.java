package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link DefineModel#makeNewInstance()}.
 * The method is {@code protected}, but because this test resides in the same
 * package it can be accessed directly.
 */
public class DefineModel_makeNewInstance_1_STest {

    @Test
    public void testMakeNewInstance() {
        // Arrange: create a baseline instance
        DefineModel original = new DefineModel();

        // Act: invoke the protected method
        DefineModel newInstance = original.makeNewInstance();

        // Assert: a new, non‑null instance of the same type is returned
        assertNotNull("makeNewInstance() must not return null", newInstance);
        assertNotSame("makeNewInstance() must return a different object", original, newInstance);
        assertThat("Returned object should be an instance of DefineModel",
                newInstance, Matchers.instanceOf(DefineModel.class));

        // Optional sanity check: the new instance should have default state.
        // Since DefineModel does not expose its internal fields, we simply verify
        // that calling toString() does not throw and yields a non‑null string.
        assertNotNull("toString() of the new instance should not be null",
                newInstance.toString());
    }
}
