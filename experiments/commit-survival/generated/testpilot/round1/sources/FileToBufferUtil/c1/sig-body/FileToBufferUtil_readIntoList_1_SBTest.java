package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.FileToBufferUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

public class FileToBufferUtil_readIntoList_1_SBTest {

    @Test
    public void testReadIntoList() throws Exception {
        // Prepare test data
        List<String> expectedLines = Arrays.asList("line1", "line2");

        // ---------- Regular file ----------
        Path regularPath = Files.createTempFile("regular", ".txt");
        Files.write(regularPath, expectedLines, StandardOpenOption.WRITE);
        List<String> regularResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(regularPath.toFile(), regularResult);
        assertThat("Regular file content should be read correctly", regularResult,
                Matchers.contains("line1", "line2"));
        Files.deleteIfExists(regularPath);

        // ---------- GZipped file ----------
        Path gzPath = Files.createTempFile("gzipped", ".txt.gz");
        try (OutputStream fos = Files.newOutputStream(gzPath);
             GZIPOutputStream gos = new GZIPOutputStream(fos);
             Writer writer = new OutputStreamWriter(gos, "UTF-8")) {
            for (String line : expectedLines) {
                writer.write(line);
                writer.write(System.lineSeparator());
            }
        }
        List<String> gzResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(gzPath.toFile(), gzResult);
        assertThat("GZipped file content should be read correctly", gzResult,
                Matchers.contains("line1", "line2"));
        Files.deleteIfExists(gzPath);

        // ---------- ZIP file ----------
        Path zipPath = Files.createTempFile("zipped", ".txt.zip");
        try (OutputStream fos = Files.newOutputStream(zipPath);
             ZipOutputStream zos = new ZipOutputStream(fos);
             Writer writer = new OutputStreamWriter(zos, "UTF-8")) {
            ZipEntry entry = new ZipEntry("inner.txt");
            zos.putNextEntry(entry);
            for (String line : expectedLines) {
                writer.write(line);
                writer.write(System.lineSeparator());
            }
            writer.flush();
            zos.closeEntry();
        }
        List<String> zipResult = new ArrayList<>();
        FileToBufferUtil.readIntoList(zipPath.toFile(), zipResult);
        assertThat("ZIP file content should be read correctly", zipResult,
                Matchers.contains("line1", "line2"));
        Files.deleteIfExists(zipPath);
    }
}
