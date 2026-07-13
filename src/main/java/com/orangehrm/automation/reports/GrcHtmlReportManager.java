package com.orangehrm.automation.reports;

import com.orangehrm.automation.exceptions.FrameworkException;
import com.orangehrm.automation.logger.Log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Self-contained dark-themed HTML report — ported line-for-line in spirit from
 * the GRC Python project's {@code utilities/reporter.py}: gradient header,
 * summary cards (Total/Passed/Failed/Pass%/Fail%), one row per test with a
 * click-to-expand colorized log panel, and a screenshot modal on failure.
 * Zero external report library — same design choice the Python version made,
 * just plain HTML/CSS/JS written to one file.
 *
 * <p><b>One deliberate addition over the Python version:</b> a Browser column.
 * The GRC project ran one browser per session; this framework runs Chrome,
 * Firefox and Edge concurrently (Phase 6), so the same scenario appears three
 * times — the Browser column is what makes those three rows distinguishable.
 *
 * <p>Fed by {@code listeners.TestListener} (one {@link #recordResult} call per
 * test) and flushed once by {@code listeners.SuiteListener} at suite end,
 * mirroring pytest's {@code pytest_runtest_makereport}/{@code pytest_sessionfinish}
 * split in the Python project.
 */
public final class GrcHtmlReportManager {

    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss").withZone(ZoneId.systemDefault());

    private static final List<Row> RESULTS = Collections.synchronizedList(new ArrayList<>());

    private GrcHtmlReportManager() {
    }

    public record Row(String label, String module, String browser, String status,
                       double durationSeconds, String screenshotFileName, List<String> logs) {
    }

    public static void recordResult(String label, String module, String browser, String status,
                                     double durationSeconds, String screenshotFileName, List<String> logs) {
        RESULTS.add(new Row(label, module, browser, status, durationSeconds,
                screenshotFileName, logs != null ? logs : List.of()));
    }

    public static void reset() {
        RESULTS.clear();
    }

    /** Writes {@code reportsDir/orangehrm_<timestamp>.html}. Safe to call with zero recorded rows. */
    public static void generate(String reportsDir) {
        List<Row> rows;
        synchronized (RESULTS) {
            rows = new ArrayList<>(RESULTS);
        }

        Path dir = Path.of(reportsDir);
        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new FrameworkException("Could not create reports directory: " + dir, e);
        }

        Path reportFile = dir.resolve("orangehrm_" + TIMESTAMP_FORMAT.format(Instant.now()) + ".html");
        String html = buildHtml(rows);
        try {
            Files.writeString(reportFile, html);
        } catch (IOException e) {
            throw new FrameworkException("Could not write GRC-style HTML report: " + reportFile, e);
        }
        Log.info("GRC-style HTML report written to: {}", reportFile);
    }

    // ── HTML assembly ───────────────────────────────────────────────────────

    private static String buildHtml(List<Row> rows) {
        int total = rows.size();
        long passed = rows.stream().filter(r -> "PASSED".equals(r.status())).count();
        long failed = rows.stream().filter(r -> "FAILED".equals(r.status())).count();
        String passPct = total == 0 ? "0.0%" : String.format("%.1f%%", passed * 100.0 / total);
        String failPct = total == 0 ? "0.0%" : String.format("%.1f%%", failed * 100.0 / total);
        double totalDuration = rows.stream().mapToDouble(Row::durationSeconds).sum();

        String thead = "<th>#</th><th>Test Name</th><th>Module</th><th>Browser</th>"
                + "<th>Status</th><th>Duration</th><th>Screenshot</th>";
        String tbody = rowsHtml(rows);
        String now = java.time.LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        return wrap("OrangeHRM Cross-Browser Test Report", now, total, (int) passed, (int) failed,
                passPct, failPct, fmtDuration(totalDuration), thead, tbody);
    }

    private static String rowsHtml(List<Row> rows) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < rows.size(); i++) {
            Row row = rows.get(i);
            int rowNumber = i + 1;
            String badgeClass = switch (row.status()) {
                case "PASSED" -> "passed";
                case "FAILED" -> "failed";
                default -> "skipped";
            };
            String screenshotButton = "FAILED".equals(row.status()) ? screenshotButton(row, rowNumber) : "";
            String rowId = "log-" + rowNumber;
            String arrowId = "arrow-" + rowNumber;

            out.append("<tr class=\"data-row\" onclick=\"toggleLog('").append(rowId).append("','")
                    .append(arrowId).append("',event)\">")
                    .append("<td class=\"num\">").append(rowNumber).append("</td>")
                    .append("<td class=\"name\"><span id=\"").append(arrowId)
                    .append("\" class=\"arrow\">&#9658;</span>").append(escape(row.label())).append("</td>")
                    .append("<td>").append(escape(row.module())).append("</td>")
                    .append("<td>").append(escape(row.browser())).append("</td>")
                    .append("<td><span class=\"badge ").append(badgeClass).append("\">")
                    .append(row.status()).append("</span></td>")
                    .append("<td>").append(fmtDuration(row.durationSeconds())).append("</td>")
                    .append("<td>").append(screenshotButton).append("</td>")
                    .append("</tr>\n");

            out.append(logPanel(rowId, row.logs()));
        }
        return out.toString();
    }

    private static String screenshotButton(Row row, int rowNumber) {
        if (row.screenshotFileName() == null || row.screenshotFileName().isBlank()) {
            return "";
        }
        String path = "../screenshots/" + row.screenshotFileName();
        return "<button class=\"ss-btn\" title=\"View failure screenshot\" "
                + "onclick=\"openModal('" + path + "','" + escapeJs(row.label()) + "')\">" + SS_ICON + "</button>";
    }

    private static String logPanel(String rowId, List<String> logs) {
        String body;
        if (logs.isEmpty()) {
            body = "<span class=\"log-empty\">No log entries captured for this step.</span>";
        } else {
            body = "<pre class=\"log-pre\">" + escape(String.join("\n", logs)) + "</pre>";
        }
        return "<tr id=\"" + rowId + "\" class=\"log-row\">"
                + "<td colspan=\"7\"><div class=\"log-box\">" + body + "</div></td></tr>\n";
    }

    private static String fmtDuration(double seconds) {
        int total = (int) seconds;
        return String.format("%02d:%02d", total / 60, total % 60);
    }

    private static String escape(String value) {
        return value == null ? "" : value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private static String escapeJs(String value) {
        return value == null ? "" : value.replace("'", "\\'");
    }

    private static String wrap(String title, String now, int total, int passed, int failed,
                                String passPct, String failPct, String totalDuration,
                                String thead, String tbody) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>OrangeHRM – %s</title>
                <style>%s</style>
                </head>
                <body>
                <div class="header">
                  <h1>OrangeHRM &mdash; %s</h1>
                  <p>Generated on %s</p>
                </div>
                <div class="summary">
                  <div class="card total"><div class="count">%d</div><div class="label">Total</div></div>
                  <div class="card pass"><div class="count">%d</div><div class="label">Passed</div></div>
                  <div class="card fail"><div class="count">%d</div><div class="label">Failed</div></div>
                  <div class="card pass-pct"><div class="count">%s</div><div class="label">Pass Rate</div></div>
                  <div class="card fail-pct"><div class="count">%s</div><div class="label">Fail Rate</div></div>
                </div>
                <div class="tbl-wrap">
                  <div class="tbl-head">Test Results &nbsp;<span style="font-size:11px;font-weight:400;color:#999;">&#9658; Click a row to view logs</span></div>
                  <table>
                    <thead><tr>%s</tr></thead>
                    <tbody>
                %s
                    </tbody>
                    <tfoot>
                      <tr>
                        <td colspan="4" style="text-align:right;letter-spacing:.5px;text-transform:uppercase;font-size:11px;color:#777;">Total Duration</td>
                        <td>%s</td>
                        <td></td>
                        <td></td>
                      </tr>
                    </tfoot>
                  </table>
                </div>
                <div class="overlay" id="overlay" onclick="closeOnBg(event)">
                  <div class="modal">
                    <div class="modal-hdr">
                      <h3 id="modal-title">Failure Screenshot</h3>
                      <button class="close-btn" onclick="closeModal()">&#x2715;</button>
                    </div>
                    <img id="modal-img" src="" alt="screenshot">
                  </div>
                </div>
                <script>%s</script>
                </body>
                </html>
                """.formatted(title, CSS, title, now, total, passed, failed, passPct, failPct,
                thead, tbody, totalDuration, JS);
    }

    // ── HTML assets (ported from the GRC Python project's reporter.py) ─────

    private static final String SS_ICON =
            "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"16\" height=\"16\" viewBox=\"0 0 24 24\" "
                    + "fill=\"none\" stroke=\"currentColor\" stroke-width=\"2\" stroke-linecap=\"round\" "
                    + "stroke-linejoin=\"round\"><rect x=\"3\" y=\"3\" width=\"18\" height=\"18\" rx=\"2\"/>"
                    + "<circle cx=\"8.5\" cy=\"8.5\" r=\"1.5\"/><polyline points=\"21 15 16 10 5 21\"/></svg>";

    private static final String CSS = """
            *{margin:0;padding:0;box-sizing:border-box}
            body{font-family:'Segoe UI',Tahoma,Verdana,sans-serif;background:#f0f2f5;color:#333}
            .header{background:linear-gradient(135deg,#1a1a2e,#16213e,#0f3460);color:#fff;padding:28px 40px}
            .header h1{font-size:24px;font-weight:600;letter-spacing:.4px}
            .header p{margin-top:6px;opacity:.65;font-size:13px}
            .summary{display:flex;gap:18px;padding:28px 40px;flex-wrap:wrap}
            .card{background:#fff;border-radius:10px;padding:18px 28px;min-width:140px;text-align:center;
                   box-shadow:0 2px 8px rgba(0,0,0,.08);border-top:4px solid}
            .card.total{border-color:#4a90e2}.card.pass{border-color:#27ae60}.card.fail{border-color:#e74c3c}
            .card.pass-pct{border-color:#1abc9c}.card.fail-pct{border-color:#e67e22}
            .card .count{font-size:34px;font-weight:700;line-height:1}
            .card.total .count{color:#4a90e2}.card.pass .count{color:#27ae60}.card.fail .count{color:#e74c3c}
            .card.pass-pct .count{color:#1abc9c}.card.fail-pct .count{color:#e67e22}
            .card .label{margin-top:7px;font-size:11px;color:#999;text-transform:uppercase;letter-spacing:1px}
            tfoot tr{background:#f8f9fa;border-top:2px solid #eee}
            tfoot td{padding:12px 15px;font-size:13px;font-weight:600;color:#555}
            .tbl-wrap{margin:0 40px 40px;background:#fff;border-radius:10px;
                       box-shadow:0 2px 8px rgba(0,0,0,.08);overflow:hidden}
            .tbl-head{padding:16px 22px;border-bottom:1px solid #eee;font-size:15px;font-weight:600}
            table{width:100%;border-collapse:collapse}
            thead th{background:#f8f9fa;padding:11px 15px;text-align:left;font-size:11px;font-weight:600;
                      text-transform:uppercase;letter-spacing:.8px;color:#777;border-bottom:2px solid #eee}
            tbody tr.data-row{border-bottom:1px solid #f0f0f0;cursor:pointer;transition:background .12s}
            tbody tr.data-row:hover{background:#eef3ff}
            td{padding:13px 15px;font-size:13.5px;vertical-align:middle}
            td.num{color:#bbb;font-size:12px;width:40px}
            td.name{font-weight:500;color:#222}
            td.name .arrow{font-size:10px;color:#aaa;margin-right:6px;display:inline-block;
                            transition:transform .2s;line-height:1}
            td.name .arrow.open{transform:rotate(90deg)}
            .badge{display:inline-block;padding:3px 11px;border-radius:20px;
                    font-size:11.5px;font-weight:600;letter-spacing:.4px}
            .badge.passed{background:#e8f5e9;color:#2e7d32}
            .badge.failed{background:#fdecea;color:#c62828}
            .badge.skipped{background:#fff3e0;color:#e65100}
            .ss-btn{background:#fff8e1;border:1px solid #ffc107;border-radius:6px;padding:5px 9px;
                     cursor:pointer;color:#e67e00;display:inline-flex;align-items:center;transition:all .18s}
            .ss-btn:hover{background:#ffc107;color:#fff;border-color:#ffc107}
            tr.log-row{display:none}
            tr.log-row td{padding:0;border-bottom:2px solid #0f3460}
            .log-box{background:#0d1117;padding:14px 18px;max-height:320px;overflow-y:auto}
            .log-pre{font-family:'Consolas','Courier New',monospace;font-size:12px;
                      color:#c9d1d9;white-space:pre-wrap;word-break:break-word;margin:0;line-height:1.55}
            .log-empty{font-family:monospace;font-size:12px;color:#666;padding:4px 0;display:block}
            .log-info{color:#58a6ff}
            .log-pass{color:#3fb950}
            .log-error{color:#ff7b72}
            .log-warn{color:#e3b341}
            .log-other{color:#8b949e}
            .overlay{display:none;position:fixed;inset:0;background:rgba(0,0,0,.75);
                      z-index:999;align-items:center;justify-content:center}
            .overlay.on{display:flex}
            .modal{background:#fff;border-radius:12px;max-width:92vw;max-height:92vh;
                    overflow:hidden;box-shadow:0 20px 60px rgba(0,0,0,.5)}
            .modal-hdr{padding:14px 18px;display:flex;justify-content:space-between;
                        align-items:center;border-bottom:1px solid #eee}
            .modal-hdr h3{font-size:14px;color:#333;max-width:72vw;
                          overflow:hidden;text-overflow:ellipsis;white-space:nowrap}
            .close-btn{background:none;border:none;font-size:20px;cursor:pointer;
                        color:#aaa;line-height:1;padding:0 3px}
            .close-btn:hover{color:#333}
            #modal-img{display:block;max-width:88vw;max-height:80vh;object-fit:contain}
            """;

    private static final String JS = """
            function toggleLog(rowId, arrowId, event) {
              if (event && event.target && event.target.closest('.ss-btn')) return;
              var row = document.getElementById(rowId);
              var arrow = document.getElementById(arrowId);
              if (!row) return;
              var opening = row.style.display === 'none' || !row.style.display;
              row.style.display = opening ? 'table-row' : 'none';
              if (arrow) arrow.classList.toggle('open', opening);
              if (opening) {
                var pre = row.querySelector('.log-pre');
                if (pre && !pre.dataset.colorized) colorize(pre);
              }
            }
            function esc(s) {
              return s.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
            }
            function colorize(pre) {
              pre.dataset.colorized = '1';
              var lines = pre.textContent.split('\\n');
              var out = lines.map(function(line) {
                var cls = 'log-other';
                if (/\\[INFO\\s*\\]/.test(line)) {
                  cls = /passed|success|login|navigat|opened|clicked|selected/i.test(line) ? 'log-pass' : 'log-info';
                } else if (/\\[ERROR\\s*\\]/.test(line)) {
                  cls = 'log-error';
                } else if (/\\[WARN\\s*\\]/.test(line)) {
                  cls = 'log-warn';
                }
                return '<span class="' + cls + '">' + esc(line) + '</span>';
              });
              pre.innerHTML = out.join('\\n');
            }
            function openModal(src, name) {
              document.getElementById('modal-img').src = src;
              document.getElementById('modal-title').textContent = 'Failed: ' + name;
              document.getElementById('overlay').classList.add('on');
            }
            function closeModal() {
              document.getElementById('overlay').classList.remove('on');
              document.getElementById('modal-img').src = '';
            }
            function closeOnBg(e) {
              if (e.target === document.getElementById('overlay')) closeModal();
            }
            document.addEventListener('keydown', function(e) {
              if (e.key === 'Escape') closeModal();
            });
            """;
}
