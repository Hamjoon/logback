// src/main/java/ch/qos/logback/core/util/FileSize.java
package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

class FileSize {

    /**
     * 1 KB = 1024 bytes
     */
    public static final long KB_COEFFICIENT = 1024L;

    /**
     * 1 MB = 1024 KB
     */
    public static final long MB_COEFFICIENT = KB_COEFFICIENT * 1024L;

    /**
     * 1 GB = 1024 MB
     */
    public static final long GB_COEFFICIENT = MB_COEFFICIENT * 1024L;

    /**
     * Size stored in bytes
     */
    private final long size;

    /**
     * Returns the size in bytes.
     */
    public long getSize() {
        return size;
    }

    /**
     * Parses a string representation of a file size.
     *
     * <pre>
     *   [whitespace] [sign] number [whitespace] [unit] [optional 's'] [whitespace]
     * </pre>
     *
     * {@code unit} may be {@code kb}, {@code mb} or {@code gb} (case‑insensitive).
     * If omitted, the number is interpreted as bytes.
     *
     * @param s the string to parse
     * @return a {@code FileSize} representing the parsed value
     * @throws IllegalArgumentException if the string does not match the expected format
     */
//     public static FileSize valueOf(String s) {
//         if (s == null) {
//             throw new IllegalArgumentException("String value [null] is not in the expected format.");
//         }
//         String trimmed = s.trim();
//         Pattern pattern = Pattern.compile("^([+-]?\\d+)(?:\\s*([kKmMgG][bB])s?)?$");
//         Matcher matcher = pattern.matcher(trimmed);
//         if (!matcher.matches()) {
//             throw new IllegalArgumentException(String.format("String value [%s] is not in the expected format.", s));
//         }
//         long number;
//         try {
//             number = Long.parseLong(matcher.group(1));
//         } catch (NumberFormatException e) {
//             throw new IllegalArgumentException(String.format("Numeric value [%s] is not a valid long.", matcher.group(1)), e);
//         }
//         String unit = matcher.group(2);
//         if (unit == null) {
//             // bytes
//             return new FileSize(number);
//         }
//         switch(unit.toUpperCase()) {
//             case "KB":
//                 return new FileSize(number * KB_COEFFICIENT);
//             case "MB":
//                 return new FileSize(number * MB_COEFFICIENT);
//             case "GB":
//                 return new FileSize(number * GB_COEFFICIENT);
//             default:
//                 // Should never happen because of the regex, but keep it defensive.
//                 throw new IllegalArgumentException(String.format("Unrecognised unit [%s] in value [%s].", unit, s));
//         }
//     }

    @Override
    public String toString() {
        return Long.toString(size);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof FileSize))
            return false;
        FileSize fileSize = (FileSize) o;
        return size == fileSize.size;
    }

//     @Override
//     public int hashCode() {
//         return Objects.hash(size);
//     }

//     @Test
//     public void getSize_returnsConfiguredValue() {
//         // Arrange
//         long expected = 123L;
//         FileSize fileSize = new FileSize(expected);
//         // Act
//         long actual = fileSize.getSize();
//         // Assert
//         assertEquals(expected, actual);
//     }
}