package com.fooddonation.service;

import com.fooddonation.dao.ReportDao;
import com.fooddonation.model.DashboardStats;
import com.fooddonation.model.User;
import com.fooddonation.util.AppException;
import com.fooddonation.util.CsvExporter;
import com.fooddonation.util.SimplePdfExporter;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ReportService {
    private static final DateTimeFormatter FILE_STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss");
    private final ReportDao reportDao;

    public ReportService(ReportDao reportDao) {
        this.reportDao = reportDao;
    }

    public DashboardStats stats(User user) throws AppException {
        return reportDao.getStats(user);
    }

    public List<String[]> monthlyAnalytics(User user) throws AppException {
        return reportDao.monthlyAnalytics(user);
    }

    public Path exportCsv(User user) throws AppException {
        Path file = Path.of("exports", "donation-report-" + FILE_STAMP.format(LocalDateTime.now()) + ".csv");
        CsvExporter.write(file, reportDao.donationReport(user));
        return file.toAbsolutePath();
    }

    public Path exportPdf(User user) throws AppException {
        Path file = Path.of("exports", "donation-report-" + FILE_STAMP.format(LocalDateTime.now()) + ".pdf");
        List<String[]> rows = reportDao.donationReport(user);
        List<String> lines = new ArrayList<>();
        for (String[] row : rows) {
            lines.add(String.join(" | ", row));
        }
        SimplePdfExporter.writeTextReport(file, "Food Donation Report", lines);
        return file.toAbsolutePath();
    }
}
