package com.fooddonation.util;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class SimplePdfExporter {
    private SimplePdfExporter() {
    }

    public static void writeTextReport(Path file, String title, List<String> lines) throws AppException {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            List<String> printable = new ArrayList<>();
            printable.add(title);
            printable.add("Generated: " + DateTimeUtil.format(LocalDateTime.now()));
            printable.add("");
            printable.addAll(lines);
            Files.write(file, buildPdf(printable));
        } catch (IOException ex) {
            throw new AppException("Could not export PDF: " + ex.getMessage(), ex);
        }
    }

    private static byte[] buildPdf(List<String> lines) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        write(out, "%PDF-1.4\n");
        offsets.add(out.size());
        write(out, "1 0 obj << /Type /Catalog /Pages 2 0 R >> endobj\n");
        offsets.add(out.size());
        write(out, "2 0 obj << /Type /Pages /Kids [3 0 R] /Count 1 >> endobj\n");
        offsets.add(out.size());
        write(out, "3 0 obj << /Type /Page /Parent 2 0 R /MediaBox [0 0 612 792] "
                + "/Resources << /Font << /F1 4 0 R >> >> /Contents 5 0 R >> endobj\n");
        offsets.add(out.size());
        write(out, "4 0 obj << /Type /Font /Subtype /Type1 /BaseFont /Helvetica >> endobj\n");
        String stream = contentStream(lines);
        offsets.add(out.size());
        write(out, "5 0 obj << /Length " + stream.getBytes(StandardCharsets.ISO_8859_1).length + " >> stream\n");
        write(out, stream);
        write(out, "endstream endobj\n");
        int xref = out.size();
        write(out, "xref\n0 6\n0000000000 65535 f \n");
        for (int offset : offsets) {
            write(out, String.format("%010d 00000 n \n", offset));
        }
        write(out, "trailer << /Size 6 /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF");
        return out.toByteArray();
    }

    private static String contentStream(List<String> lines) {
        StringBuilder sb = new StringBuilder();
        sb.append("BT\n/F1 18 Tf\n50 745 Td\n(").append(escape(lines.get(0))).append(") Tj\n");
        sb.append("/F1 10 Tf\n0 -22 Td\n");
        int printed = 0;
        for (int i = 1; i < lines.size() && printed < 38; i++) {
            sb.append("(").append(escape(lines.get(i))).append(") Tj\n0 -16 Td\n");
            printed++;
        }
        sb.append("ET\n");
        return sb.toString();
    }

    private static String escape(String value) {
        return (value == null ? "" : value)
                .replace("\\", "\\\\")
                .replace("(", "\\(")
                .replace(")", "\\)")
                .replaceAll("[^\\x20-\\x7E]", " ");
    }

    private static void write(ByteArrayOutputStream out, String text) throws IOException {
        out.write(text.getBytes(StandardCharsets.ISO_8859_1));
    }
}
