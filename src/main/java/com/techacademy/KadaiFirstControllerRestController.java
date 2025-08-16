package com.techacademy;


	import org.springframework.http.MediaType;
	import org.springframework.http.ResponseEntity;
	import org.springframework.web.bind.annotation.*;

	import java.math.BigDecimal;
	import java.math.RoundingMode;
	import java.time.LocalDate;
	import java.time.format.DateTimeFormatter;
	import java.time.format.DateTimeParseException;
	import java.time.format.ResolverStyle;
	import java.time.format.TextStyle;
	import java.util.Locale;

	@RestController
	@RequestMapping(produces = MediaType.TEXT_HTML_VALUE) // 既定で text/html を返す
	public class KadaiFirstControllerRestController {

	    // yyyymmdd を厳密に判定（例: 20250230 は 400）
	    private static final DateTimeFormatter DATE8 =
	            DateTimeFormatter.ofPattern("uuuuMMdd").withResolverStyle(ResolverStyle.STRICT);

	    // 共通の簡易HTMLレイアウト
	    private static String page(String title, String body) {
	        StringBuilder sb = new StringBuilder();
	        sb.append("<!doctype html><html lang=\"en\"><head>")
	          .append("<meta charset=\"utf-8\"><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">")
	          .append("<title>").append(title).append("</title>")
	          .append("<style>")
	          .append("body{font-family:system-ui,-apple-system,Segoe UI,Roboto,Helvetica,Arial,sans-serif;line-height:1.6;margin:2rem;}")
	          .append(".card{max-width:640px;border:1px solid #e5e7eb;border-radius:12px;padding:1.25rem;box-shadow:0 1px 2px rgba(0,0,0,.05)}")
	          .append(".title{font-size:1.25rem;font-weight:600;margin-bottom:.5rem}.muted{color:#6b7280}")
	          .append(".value{font-size:1.875rem;font-weight:700;margin:.25rem 0}")
	          .append("a{color:#2563eb;text-decoration:none}a:hover{text-decoration:underline}")
	          .append(".grid{display:grid;gap:.5rem}.hint{font-size:.9rem;color:#6b7280}")
	          .append("</style></head><body><div class=\"card\">")
	          .append(body)
	          .append("<div class=\"hint\">Back to examples: <a href=\"/\">Home</a></div>")
	          .append("</div></body></html>");
	        return sb.toString();
	    }

	    /** ホーム（リンク集） */
	    @GetMapping("/")
	    public ResponseEntity<String> home() {
	        String body = ""
	            + "<div class=\"title\">Kadai — Browser Demo</div>"
	            + "<div class=\"grid\">"
	            +   "<div>曜日: <a href=\"/dayofweek/20250814\">/dayofweek/20250814</a></div>"
	            +   "<div>足し算: <a href=\"/plus/6/3\">/plus/6/3</a></div>"
	            +   "<div>引き算: <a href=\"/minus/6/3\">/minus/6/3</a></div>"
	            +   "<div>掛け算: <a href=\"/times/6/3\">/times/6/3</a></div>"
	            +   "<div>割り算: <a href=\"/divide/6/3\">/divide/6/3</a>、小数例: <a href=\"/divide/7/3\">/divide/7/3</a></div>"
	            + "</div>"
	            + "<p class=\"muted\">URL を直接開くだけで結果が“ページ表示”されます。</p>";
	        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(page("Kadai Demo", body));
	    }

	    // 仕様①：dispDayOfWeek
	    // 例: GET /dayofweek/20250814 → "Thursday"
	    @GetMapping("/dayofweek/{yyyymmdd}")
	    public ResponseEntity<String> dispDayOfWeek(@PathVariable String yyyymmdd) {
	        try {
	            LocalDate date = LocalDate.parse(yyyymmdd, DATE8);
	            String dow = date.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH); // 英語固定
	            String body = "<div class=\"title\">Day of Week</div>"
	                        + "<div class=\"muted\">Input: " + yyyymmdd + "</div>"
	                        + "<div class=\"value\">" + dow + "</div>";
	            return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(page("Day of Week", body));
	        } catch (DateTimeParseException e) {
	            String body = "<div class=\"title\">Invalid date</div>"
	                        + "<div class=\"muted\">Use yyyymmdd (e.g. 20250814)</div>"
	                        + "<div class=\"value\">" + yyyymmdd + "</div>";
	            return ResponseEntity.badRequest().contentType(MediaType.TEXT_HTML).body(page("Invalid date", body));
	        }
	    }

	    // 仕様②：calcPlus
	    @GetMapping("/plus/{a}/{b}")
	    public ResponseEntity<String> calcPlus(@PathVariable BigDecimal a, @PathVariable BigDecimal b) {
	        String result = a.add(b).stripTrailingZeros().toPlainString();
	        String body = "<div class=\"title\">Addition</div>"
	                    + "<div class=\"muted\">/plus/" + a.toPlainString() + "/" + b.toPlainString() + "</div>"
	                    + "<div class=\"value\">" + result + "</div>";
	        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(page("Addition Result", body));
	    }

	    // 仕様②：calcMinus
	    @GetMapping("/minus/{a}/{b}")
	    public ResponseEntity<String> calcMinus(@PathVariable BigDecimal a, @PathVariable BigDecimal b) {
	        String result = a.subtract(b).stripTrailingZeros().toPlainString();
	        String body = "<div class=\"title\">Subtraction</div>"
	                    + "<div class=\"muted\">/minus/" + a.toPlainString() + "/" + b.toPlainString() + "</div>"
	                    + "<div class=\"value\">" + result + "</div>";
	        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(page("Subtraction Result", body));
	    }

	    // 仕様②：calcTimes（※誤記「:calcTimes」を修正）
	    @GetMapping("/times/{a}/{b}")
	    public ResponseEntity<String> calcTimes(@PathVariable BigDecimal a, @PathVariable BigDecimal b) {
	        String result = a.multiply(b).stripTrailingZeros().toPlainString();
	        String body = "<div class=\"title\">Multiplication</div>"
	                    + "<div class=\"muted\">/times/" + a.toPlainString() + "/" + b.toPlainString() + "</div>"
	                    + "<div class=\"value\">" + result + "</div>";
	        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(page("Multiplication Result", body));
	    }

	    // 仕様②：calcDivide（0除算防止、丸めは HALF_UP で小数10桁）
	    @GetMapping("/divide/{a}/{b}")
	    public ResponseEntity<String> calcDivide(@PathVariable BigDecimal a, @PathVariable BigDecimal b) {
	        if (b.compareTo(BigDecimal.ZERO) == 0) {
	            String body = "<div class=\"title\">Division Error</div>"
	                        + "<div class=\"muted\">/divide/" + a.toPlainString() + "/" + b.toPlainString() + "</div>"
	                        + "<div class=\"value\">Division by zero is not allowed.</div>";
	            return ResponseEntity.badRequest().contentType(MediaType.TEXT_HTML).body(page("Division Error", body));
	        }
	        String result = a.divide(b, 10, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
	        String body = "<div class=\"title\">Division</div>"
	                    + "<div class=\"muted\">/divide/" + a.toPlainString() + "/" + b.toPlainString() + "</div>"
	                    + "<div class=\"value\">" + result + "</div>";
	        return ResponseEntity.ok().contentType(MediaType.TEXT_HTML).body(page("Division Result", body));
	    }
	}