package com.vybecabs;

import java.time.*;
import java.time.format.*;
import java.util.*;
import java.util.regex.*;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.*;
import static org.testng.Assert.*;

/** Validate the portal's inclusive business dates, without comparing unrelated timestamps. */
public final class DateRangeCheck {
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");
    private final WebDriver driver;
    private final Controls ui;
    private final LocalDate from, to;
    private final String area;
    private static final String CUSTOM = "quick-ride-components-ist-range-filter-select-01";
    private static final String PRESET = "dashboard-date-range-preset-";

    public DateRangeCheck(WebDriver driver, String area) {
        this.driver = driver;
        ui = new Controls(driver);
        this.area = area;
        to = LocalDate.parse(System.getProperty("date.to", LocalDate.now(IST).toString()));
        from = LocalDate.parse(System.getProperty("date.from", to.minusDays(6).toString()));
        if (from.isAfter(to)) throw new IllegalArgumentException("From " + from + " is after To " + to);
    }

    private static final Pattern DATE = Pattern.compile(
        "(?i)\\b(?:\\d{4}-\\d{2}-\\d{2}|\\d{1,2}[/.-]\\d{1,2}[/.-]\\d{4}|" +
        "\\d{1,2} [a-z]{3,9}(?: \\d{4})?|(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]* \\d{1,2}(?: \\d{4})?)\\b");
    static LocalDate parse(String cell, LocalDate from, LocalDate to) {
        var matcher = DATE.matcher(cell.replace(',', ' ').replace('\u00a0',' ').replaceAll("\\s+", " "));
        while (matcher.find()) {
            String value = matcher.group().replaceAll("(?i)Sept\\b", "Sep");
            for (String format : List.of("uuuu-MM-dd","d/M/uuuu","d-M-uuuu","d.M.uuuu",
                    "d MMM uuuu","d MMMM uuuu","MMM d uuuu","MMMM d uuuu",
                    "d MMM","d MMMM","MMM d","MMMM d")) {
                DateTimeFormatter parser = new DateTimeFormatterBuilder().parseCaseInsensitive()
                    .appendPattern(format).toFormatter(Locale.ENGLISH).withResolverStyle(ResolverStyle.STRICT);
                try {
                    if (format.contains("uuuu")) return LocalDate.parse(value, parser);
                    MonthDay md = MonthDay.parse(value, parser);
                    LocalDate candidate = null;
                    for (int year = from.getYear(); year <= to.getYear(); year++) {
                        if (!md.isValidYear(year)) continue;
                        LocalDate day = md.atYear(year);
                        if (day.isBefore(from) || day.isAfter(to)) continue;
                        if (candidate != null) throw new IllegalArgumentException("Year ambiguous for " + value);
                        candidate = day;
                    }
                    if (candidate != null) return candidate;
                    throw new IllegalArgumentException(value + " outside " + from + " through " + to);
                } catch (DateTimeParseException ignored) { }
            }
        }
        throw new IllegalArgumentException("No readable date in the result date column");
    }

    private boolean visible(String id) {
        return driver.findElements(TestIds.exact(id)).stream().anyMatch(WebElement::isDisplayed);
    }
    private String value(String id) {
        return ui.ready(id).getDomProperty("value");
    }
    private void set(String id, String date) {
        if (!value(id).equals(date)) ui.dateOrTime(id, date);
    }
    private void apply(String start, String end, String a, String b) {
        // Move the far boundary first if the new interval lies beyond the current maximum.
        String oldEnd = value(end);
        if (!oldEnd.isEmpty() && a.compareTo(oldEnd) > 0) {
            set(end,b);
            set(start,a);
        } else {
            set(start,a);
            set(end,b);
        }
        for (String run : List.of("report-run-button","safety-run-button","reports-real-report-view-button-refresh")) {
            if (visible(run)) {
                ui.ready(run);
                ui.clickCentered(TestIds.exact(run));
                break;
            }
        }
        TestIds.awaitStableResults(driver);
        assertEquals(value(start), a, area + " From date");
        assertEquals(value(end), b, area + " To date");
        if (visibleError()) fail(area + " reported a loading error for " + a + " through " + b);
    }
    private boolean visibleError() {
        String t = TestIds.text(driver).toLowerCase(Locale.ROOT);
        return t.contains("failed to load") || t.contains("could not load") ||
            t.contains("session no longer valid") || t.contains("something went wrong");
    }

    public record Result(String status, String details) {}

    public Result check(String start, String end) {
        String originalPreset = null, originalSelect = null;
        String range = from + " through " + to + " IST";
        System.out.println("[DATE RANGE] " + area + " | " + range);
        String priorFrom = visible(start) ? value(start) : null;
        String priorTo = visible(end) ? value(end) : null;
        try {
            if (visible(CUSTOM)) {
                Select select = new Select(ui.ready(CUSTOM));
                originalSelect = select.getFirstSelectedOption().getText();
                select.selectByVisibleText("Custom range");
            }
            if (visible(PRESET+"custom")) {
                originalPreset = driver.findElements(TestIds.prefix(PRESET)).stream()
                    .filter(e -> "true".equals(e.getDomAttribute("aria-pressed")))
                    .map(e -> e.getDomAttribute("data-testid")).findFirst().orElse(null);
                ui.clickCentered(TestIds.exact(PRESET+"custom"));
            }
            assertEquals(ui.ready(start).getDomProperty("type"), "date", area+" From field");
            assertEquals(ui.ready(end).getDomProperty("type"), "date", area+" To field");
            String a = priorFrom == null ? value(start) : priorFrom;
            String b = priorTo == null ? value(end) : priorTo;
            try {
                apply(start, end, from.toString(), to.toString());
                for (String field : List.of(start,end)) {
                    assertEquals(ui.ready(field).getDomProperty("validationMessage"), "", area+" invalid "+field);
                }
                Result result = inspect(range);
                System.out.println("[DATE "+result.status()+"] "+area+" | "+result.details());
                return result;
            } finally {
                apply(start, end, a, b);
            }
        } finally {
            if (originalSelect != null) new Select(ui.ready(CUSTOM)).selectByVisibleText(originalSelect);
            if (originalPreset != null && !originalPreset.endsWith("-custom"))
                ui.clickCentered(TestIds.exact(originalPreset));
            if (originalSelect != null || originalPreset != null) TestIds.awaitStableResults(driver);
        }
    }

    private String pager() {
        for (String id : List.of("pagination-next","trips-pagination-next","requests-pagination-next",
                "requirements-requirements-list-pagination-l322-next","trips-pagination-l149-next"))
            if (visible(id)) return id;
        return null;
    }
    private void turn(String button, String oldKey) {
        ui.clickCentered(TestIds.exact(button));
        ui.wait.withMessage("Pagination did not change after "+button).until(d -> {
            var rows = TestIds.tagged(d,"tr");
            return !rows.isEmpty() && rows.stream().noneMatch(e -> oldKey.equals(e.getDomAttribute("data-testid")));
        });
        TestIds.awaitStableResults(driver);
    }

    private Result inspect(String range) {
        int page=1, count=0;
        Map<LocalDate,Integer> days=new TreeMap<>();
        Set<String> seen = new HashSet<>();
        List<String> errors=new ArrayList<>();
        while (true) {
            if (visibleError()) fail(area+" failed to load page "+page);
            var headers=TestIds.tagged(driver,"th").stream().map(e->e.getDomAttribute("data-testid")).toList();
            int index=-1;
            for (int i=0;i<headers.size();i++) {
                if (headers.get(i).matches(".*-header-(service-date|date|requested|completed|start-date|skipped-on|requested-at|created-at)")) {
                    index=i;
                    break;
                }
            }
            var rows=TestIds.rows(driver);
            if (rows.isEmpty()) {
                if (page>1) fail(area+" unexpected empty page "+page);
                boolean empty = TestIds.text(driver).lines().anyMatch(line ->
                    line.strip().matches("(?i)^(no (?:matching |results|data|rides|trips|requests|records|incidents|rows|subscriptions|skipped|completed).*|0 (?:requests|trips|results).*)"));
                return new Result(empty ? "NO_DATA" : "CONTROL_ONLY",range+" | "+
                    (empty ? "Empty result displayed" : "No tagged result records to verify"));
            }
            if (index<0) {
                return new Result("CONTROL_ONLY", range+" | "+rows.size()+" visible rows without a recognized date column");
            }
            String first=rows.get(0).getDomAttribute("data-testid");
            for (var row:rows) {
                String key=row.getDomAttribute("data-testid");
                if (!seen.add(key)) fail(area+" duplicate result ID or repeated page "+page+" | "+key);
                var cells=TestIds.cells(row);
                count++;
                String location="page "+page+" row "+count+" | "+headers.get(index);
                if (cells.size()!=headers.size()) {
                    errors.add(location+" | header and cell counts differ");
                    continue;
                }
                try {
                    LocalDate actual=parse(cells.get(index),from,to);
                    days.merge(actual,1,Integer::sum);
                    if (actual.isBefore(from)||actual.isAfter(to)) errors.add(location+" | returned "+actual);
                } catch (IllegalArgumentException ex) {
                    errors.add(location+" | "+ex.getMessage());
                }
            }
            String next=pager();
            if (next==null) break;
            var button=driver.findElement(TestIds.exact(next));
            if (!button.isEnabled() || "true".equals(button.getDomAttribute("aria-disabled"))) break;
            turn(next,first);
            page++;
        }
        String details=range+" | "+count+" records on "+page+" page(s) | by date "+days;
        if (!errors.isEmpty()) {
            errors.forEach(error -> System.out.println("[DATE MISMATCH] "+area+" | "+error));
            fail(area+" | "+details+" | "+errors.size()+" errors | "+errors.get(0));
        }
        return new Result("PASS",details);
    }
}

