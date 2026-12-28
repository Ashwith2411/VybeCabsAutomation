package com.vybecabs.b2cops;

import com.vybecabs.TestIds;

import java.util.*;
import java.nio.file.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;
import org.testng.Assert;
import org.testng.Reporter;
import org.testng.annotations.Test;

public class FilterAuditTest extends BrowserSession {
    private final List<String> results = new ArrayList<>();
    private final Path output = Path.of("target", "filter-audit.csv");
    private static final String[][] PAGES = {
        {"/health","Health"}, {"/revenue","Revenue"}, {"/riders","Riders"},
        {"/drivers","Drivers"}, {"/drivers/applications","Driver Applications"},
        {"/coupons","Coupons"}, {"/notifications","Notifications"}, {"/support","Support"},
        {"/sos","Live & SOS"}, {"/quick-ride","Quick Ride — Overview"},
        {"/quick-ride/unsatisfied","Quick Ride — Unsatisfied Customers"},
        {"/quick-ride/broadcast","Quick Ride — Driver Broadcast"},
        {"/quick-ride/ratings","Quick Ride — Ratings & Reviews"},
        {"/quick-ride/revenue","Quick Ride — Revenue"}, {"/rides","Rides"},
        {"/ets/requests","ETS Requests"}, {"/ets","Subscriptions"},
        {"/ets/plan","Plan trips"}, {"/ets/history","Trip history"},
        {"/ets/skipped","Skipped rides"}, {"/ets/location-changes","Location changes"},
        {"/ets/revenue","B2C ETS Revenue"}
    };

    @Test(groups = "filter-audit", priority=460, description = "Exercise each visible filter option")
    public void auditFilters() throws IOException {
        results.clear();
        results.add("Module,Control,Option,Result,Details");
        Files.createDirectories(output.getParent());
        Files.write(output, results);

        try {
            for (String[] page : PAGES) {
                try {
                    ops.visit(page[0]);
                    new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                        TestIds.text(d).lines().anyMatch(page[1]::equals));
                    Reporter.log("Auditing " + page[1], true);
                    awaitResults();
                    auditSelects(page[1]);
                    auditInputs(page[1]);
                } catch (TimeoutException e) {
                    record(page[1], "page", "", "BLOCKED", "Page did not become ready within 10 seconds");
                } catch (RuntimeException | AssertionError e) {
                    record(page[1], "page", "", "FAIL", e.getClass().getSimpleName() + ": " + e.getMessage());
                }
            }
        } finally {
            Path out = Path.of("target", "filter-audit.csv");
            Files.createDirectories(out.getParent());
            Files.write(out, results);
            Reporter.log("Filter results: " + out.toAbsolutePath(), true);
        }
        long failedChecks = results.stream().filter(line -> line.contains(",\"FAIL\",") || line.contains(",\"BLOCKED\",")).count();
        Assert.assertEquals(failedChecks, 0L, "See target/filter-audit.csv for mismatches");
    }

    private void auditSelects(String page) {
        var selects = TestIds.tagged(driver,"select");
        int count = selects.size();
        for (int i = 0; i < count; i++) {

            WebElement control = selects.get(i);
            if (!control.isDisplayed() || !control.isEnabled()) continue;
            String key = control.getDomAttribute("data-testid");
            Select initial = new Select(control);
            if (page.equals("Notifications") && !key.equals("notifications-status-select")) continue;
            String original = initial.getFirstSelectedOption().getText();
            List<String> options = initial.getOptions().stream().filter(WebElement::isEnabled)
                    .map(WebElement::getText).toList();
            for (String label : options) {
                if (label.equals("Custom range")) {
                    try {
                        var range=DateFilterTest.custom(driver,page);
                        record(page,key,label,range.status(),range.details());
                    } catch (RuntimeException | AssertionError e) {
                        record(page,key,label,"FAIL",com.vybecabs.ConsoleReasons.describe(e));
                    }
                    continue;
                }
                try {
                    Select select = new Select(driver.findElement(TestIds.exact(key)));
                    select.selectByVisibleText(label);
                    new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
                        new Select(d.findElement(TestIds.exact(key))).getFirstSelectedOption().getText().equals(label));
                    awaitResults();
                    String column = columnFor(key, label);
                    if (column == null || isDefault(label)) {
                        record(page, key, label, "CONTROL_PASS", "Selection verified; result semantics require review");
                    } else {
                        var values = columnValues(column);
                        if (column.equals("RIDE") || column.equals("PAYMENT")) {
                            boolean first = key.endsWith("select-04");
                            values = values.stream().map(value -> {
                                String[] parts = value.split("\\R");
                                return parts[first ? 0 : parts.length - 1];
                            }).toList();
                        }
                        if (values.isEmpty()) {
                            record(page, key, label, "NO_DATA", "No matching rows or column unavailable");
                        } else {
                            boolean matches = values.stream().allMatch(v -> matchesLabel(v, label));
                            record(page, key, label, matches ? "PASS" : "FAIL", column + ": checked " + values.size()
                                + " visible rows" + (matches ? "" : "; displayed " + String.join(" | ", new LinkedHashSet<>(values))));
                        }
                    }
                } catch (TimeoutException e) {
                    record(page, key, label, "BLOCKED", "Results remained loading");
                } catch (RuntimeException | AssertionError e) {
                    record(page, key, label, "FAIL", e instanceof IllegalStateException
                        ? e.getClass().getSimpleName() + ": " + e.getMessage() : e.getClass().getSimpleName());
                }
            }
            new Select(driver.findElement(TestIds.exact(key))).selectByVisibleText(original);
            awaitResults();
        }
        if (count == 0) record(page, "select", "", "NONE", "No native select controls on page");
    }

    private void awaitResults() {
        long earliest = System.nanoTime() + Duration.ofMillis(700).toNanos();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> {
            if (System.nanoTime() < earliest) return false;
            return TestIds.settled(d);
        });
    }

    private String normalize(String value) {
        return value.toLowerCase(Locale.ROOT).replaceAll("\\s*\\(\\d+\\)$", "").strip();
    }

    private boolean matchesLabel(String value, String label) {
        String expected = normalize(label).replaceAll("\\s*\\([^)]*\\)$", "")
            .replace("cancelled", "canceled").strip();
        String actual = normalize(value).replace("cancelled", "canceled");
        return actual.equals(expected) || actual.startsWith(expected + "\n") || actual.startsWith(expected + " ");
    }

    private boolean isDefault(String label) {
        return label.startsWith("All ") || label.startsWith("Any ") || label.equals("Live: all")
                || label.equals("Open and resolved");
    }

    private String columnFor(String key, String label) {
        if (key.contains("coupons-coupons-page-select")) return "STATUS";
        if (key.contains("support-support-tickets-page-select-01")) return "STATUS";
        if (key.contains("support-support-tickets-page-select-02")) return "PRIORITY";
        if (key.equals("drivers-verification-select")) return "VERIFICATION";
        if (key.equals("drivers-live-status-select")) return "LIVE STATUS";
        if (key.contains("ets-ets-page-select-01")) return "PLAN";
        if (key.contains("ets-ets-page-select-02")) return "STATUS";
        if (key.contains("rides-rides-page-select-01")) return "STATUS";
        if (key.contains("rides-rides-page-select-02")) return "RIDE";
        if (key.contains("rides-rides-page-select-04") || key.contains("rides-rides-page-select-05")) return "PAYMENT";
        if (key.contains("notifications") || key.equals("Status")) return "STATUS";
        return null;
    }

    private List<String> columnValues(String header) {
        return TestIds.column(driver,header);
    }

    private void auditInputs(String page) {
        for (WebElement input : TestIds.tagged(driver,"input")) {
            if (!input.isDisplayed()) continue;
            String type = input.getDomProperty("type");
            if ("date".equals(type)) {
                record(page, Optional.ofNullable(input.getDomAttribute("data-testid")).orElse(type),
                        "", "SEPARATE_TEST", "DateFilterTest.checkDateRanges logs the date pair and validates all dated rows");
            } else if ("text".equals(type) || "search".equals(type)) {
                String hint = Optional.ofNullable(input.getDomAttribute("placeholder")).orElse("");
                String aria = Optional.ofNullable(input.getDomAttribute("aria-label")).orElse("");
                if (!(hint + " " + aria).toLowerCase(Locale.ROOT).contains("search")) continue;
                String key = Optional.ofNullable(input.getDomAttribute("data-testid")).orElse("search");
                String original = input.getDomProperty("value");
                if (TestIds.rows(driver).isEmpty()) {
                    record(page, key, "no-match search", "NO_DATA", "No baseline table rows");
                    continue;
                }
                try {
                    input.clear();
                    input.sendKeys("SELENIUMQANOMATCHZX");
                    new WebDriverWait(driver, Duration.ofSeconds(8)).until(d ->
                        TestIds.rows(d).isEmpty());
                    record(page, key, "no-match search", "PASS", "No data rows visible");
                } catch (TimeoutException e) {
                    record(page, key, "no-match search", "FAIL", "Data rows remained visible");
                } catch (RuntimeException e) {
                    record(page, key, "no-match search", "BLOCKED", e.getClass().getSimpleName());
                } finally {
                    try {
                        input.clear();
                        if (original != null && !original.isEmpty()) input.sendKeys(original);
                    } catch (RuntimeException ignored) {}
                }
            }
        }
    }

    private void record(String page, String control, String option, String status, String detail) {
        com.vybecabs.ConsoleReasons.check(status, page, control, option, detail == null ? "" : detail);
        String line = String.join(",", List.of(page, control, option, status, detail == null ? "" : detail)
                .stream().map(v -> "\"" + v.replace("\"", "\"\"").replace("\n", " ") + "\"").toList());
        results.add(line);
        try {
            Files.writeString(output, line + System.lineSeparator(), StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}


