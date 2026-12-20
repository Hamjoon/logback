package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.spi.ContextAware;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link StringToObjectConverter#convertArg(ContextAware, String, Class)}.
 * The test verifies conversion of common types (String, Integer, Boolean) and
 * ensures that the method returns the expected object instances.
 */
public class StringToObjectConverter_convertArg_2_STest {

    @Test
    public void testConvertArg() {
        // Arrange: a mock ContextAware (the implementation does not use it for these types)
        ContextAware ca = Mockito.mock(ContextAware.class);

        // Act & Assert: conversion to String should return the original value
        Object stringResult = StringToObjectConverter.convertArg(ca, "hello world", String.class);
        assertEquals("hello world", stringResult);

        // Act & Assert: conversion to Integer should parse the numeric string
        Object intResult = StringToObjectConverter.convertArg(ca, "123", Integer.class);
        assertEquals(Integer.valueOf(123), intResult);

        // Act & Assert: conversion to Boolean should recognise true/false (case‑insensitive)
        Object trueResult = StringToObjectConverter.convertArg(ca, "true", Boolean.class);
        assertEquals(Boolean.TRUE, trueResult);

        Object falseResult = StringToObjectConverter.convertArg(ca, "FALSE", Boolean.class);
        assertEquals(Boolean.FALSE, falseResult);
    }
}
