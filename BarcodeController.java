package id.smartlibrary;

import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/** Membuat kode buku berurutan BK001, BK002, dan seterusnya. */
@RestController
@RequestMapping("/api/barcodes")
@CrossOrigin
public class BarcodeController {
    private final BookRepository books;
    private final AtomicLong sequence = new AtomicLong(0);

    public BarcodeController(BookRepository books) {
        this.books = books;
    }

    @GetMapping("/generate")
    public synchronized Map<String, String> generateBarcode() {
        long highest = books.findAll().stream()
            .map(Book::getBarcode)
            .filter(code -> code != null && code.matches("BK\\d+"))
            .mapToLong(code -> {
                try { return Long.parseLong(code.substring(2)); }
                catch (NumberFormatException ex) { return 0L; }
            })
            .max().orElse(0L);
        long next = Math.max(highest, sequence.get()) + 1L;
        sequence.set(next);
        return Map.of("barcode", String.format("BK%03d", next));
    }
}
