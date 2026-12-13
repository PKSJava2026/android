package com.beta.expedition.android;

import com.beta.expedition.android.model.TableDto;
import com.beta.expedition.android.util.CsvWriter;
import com.beta.expedition.android.util.XlsxWriter;

import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static org.junit.Assert.assertTrue;

public class ExportWritersTest {

    @Test
    public void csvWriterEscapesSemicolonAndAddsBom() {
        TableDto table = new TableDto("Orders", List.of("ID", "Cargo"),
                List.of(List.of(1, "Груз; хрупкий")));
        String csv = new String(CsvWriter.write(table), StandardCharsets.UTF_8);
        assertTrue(csv.startsWith("\uFEFFID;Cargo"));
        assertTrue(csv.contains("1;\"Груз; хрупкий\""));
    }

    @Test
    public void xlsxWriterProducesValidZipEntries() throws Exception {
        TableDto table = new TableDto("Stats", List.of("Name", "Value"),
                List.of(List.of("Total", 42)));
        byte[] bytes = XlsxWriter.write(List.of(table));
        Set<String> entries = new HashSet<>();
        try (ZipInputStream zis = new ZipInputStream(new ByteArrayInputStream(bytes))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                entries.add(entry.getName());
            }
        }
        assertTrue(entries.contains("[Content_Types].xml"));
        assertTrue(entries.contains("xl/workbook.xml"));
        assertTrue(entries.contains("xl/worksheets/sheet1.xml"));
    }
}
