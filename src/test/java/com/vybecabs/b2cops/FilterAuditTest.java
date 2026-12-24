package com.vybecabs.b2cops;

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
                        d.findElements(By.cssSelector("main h1")).stream()
                            .anyMatch(h -> h.getText().equals(page[1])));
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
        By selects = By.cssSelector("main select");
        int count = driver.findElements(selects).size();
        for (int i = 0; i < count; i++) {
            final int index = i;
            WebElement control = driver.findElements(selects).get(i);
            if (!control.isDisplayed() || !control.isEnabled()) continue;
            String key = Optional.ofNullable(control.getDomAttribute("data-testid"))
                    .orElse(Optional.ofNullable(control.getDomAttribute("aria-label")).orElse("select-" + i));
            Select initial = new Select(control);
            if (page.equals("Notifications") && key.equals("select-0")) continue;
            String original = initial.getFirstSelectedOption().getText();
            List<String> options = initial.getOptions().stream().filter(WebElement::isEnabled)
                    .map(WebElement::getText).toList();
            for (String label : options) {
                if (label.equals("Custom range")) {
                    record(page, key, label, "PENDING", "Custom date bounds require a separate date test");
                    continue;
                }
                try {
                    Select select = new Select(driver.findElements(selects).get(index));
                    select.selectByVisibleText(label);
                    new WebDriverWait(driver, Duration.ofSeconds(15)).until(d ->
                        new Select(d.findElements(selects).get(index)).getFirstSelectedOption().getText().equals(label));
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
                    record(page, key, label, "FAIL", e.getClass().getSimpleName());
                }
            }
            new Select(driver.findElements(selects).get(index)).selectByVisibleText(original);
            awaitResults();
        }
        if (count == 0) record(page, "select", "", "NONE", "No native select controls on page");
    }

    private void awaitResults() {
        long earliest = System.nanoTime() + Duration.ofMillis(700).toNanos();
        new WebDriverWait(driver, Duration.ofSeconds(30)).until(d -> {
            if (System.nanoTime() < earliest) return false;
            var refresh = d.findElements(By.xpath("//main//button[normalize-space(.)='Refresh']"));
            return (refresh.isEmpty() || refresh.get(0).isEnabled())
                && d.findElements(By.cssSelector("main [aria-busy='true']")).isEmpty();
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
        if (key.equals("Verification state")) return "VERIFICATION";
        if (key.equals("Driver live status")) return "LIVE STATUS";
        if (key.contains("ets-ets-page-select-01")) return "PLAN";
        if (key.contains("ets-ets-page-select-02")) return "STATUS";
        if (key.contains("rides-rides-page-select-01")) return "STATUS";
        if (key.contains("rides-rides-page-select-02")) return "RIDE";
        if (key.contains("rides-rides-page-select-04") || key.contains("rides-rides-page-select-05")) return "PAYMENT";
        if (key.contains("notifications") || key.equals("Status")) return "STATUS";
        return null;
    }

    private List<String> columnValues(String header) {
        List<String> values = new ArrayList<>();
        for (WebElement table : driver.findElements(By.cssSelector("main table"))) {
            if (!table.isDisplayed()) continue;
            List<WebElement> headers = table.findElements(By.cssSelector("thead th"));
            for (int i = 0; i < headers.size(); i++) {
                if (!headers.get(i).getText().strip().equalsIgnoreCase(header)) continue;
                for (WebElement row : table.findElements(By.cssSelector("tbody tr"))) {
                    var cells = row.findElements(By.tagName("td"));
                    if (row.isDisplayed() && cells.size() > i && cells.size() == headers.size())
                        values.add(cells.get(i).getText());
                }
            }
        }
        return values;
    }

    private void auditInputs(String page) {
        for (WebElement input : driver.findElements(By.cssSelector("main input"))) {
            if (!input.isDisplayed()) continue;
            String type = input.getDomProperty("type");
            if ("date".equals(type)) {
                record(page, Optional.ofNullable(input.getDomAttribute("data-testid")).orElse(type),
                        "", "PENDING", "Date boundary behavior requires matching dated records");
            } else if ("text".equals(type) || "search".equals(type)) {
                String hint = Optional.ofNullable(input.getDomAttribute("placeholder")).orElse("");
                String aria = Optional.ofNullable(input.getDomAttribute("aria-label")).orElse("");
                if (!(hint + " " + aria).toLowerCase(Locale.ROOT).contains("search")) continue;
                String key = Optional.ofNullable(input.getDomAttribute("data-testid")).orElse("search");
                String original = input.getDomProperty("value");
                if (driver.findElements(By.cssSelector("main tbody tr td:not([colspan])")).stream()
                        .noneMatch(WebElement::isDisplayed)) {
                    record(page, key, "no-match search", "NO_DATA", "No baseline table rows");
                    continue;
                }
                try {
                    input.clear();
                    input.sendKeys("SELENIUMQANOMATCHZX");
                    new WebDriverWait(driver, Duration.ofSeconds(8)).until(d ->
                        d.findElements(By.cssSelector("main tbody tr td")).stream()
                            .filter(WebElement::isDisplayed)
                            .allMatch(cell -> cell.getDomAttribute("colspan") != null));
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


