package id.smartlibrary;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin
public class LibraryController {
    private static final long FINE_PER_DAY = 1000L; // Ubah tarif denda di sini.
    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;
    private final FineRepository fines;

    public LibraryController(BookRepository books, MemberRepository members, LoanRepository loans, FineRepository fines) {
        this.books=books; this.members=members; this.loans=loans; this.fines=fines;
    }

    @GetMapping("/books") public List<Book> books(){return books.findAll();}
    @PostMapping("/books") public ResponseEntity<?> addBook(@RequestBody BookInput x) {
        if(blank(x.barcode)||blank(x.title)||x.stock<1) return bad("Barcode, judul, dan stok minimal 1 wajib diisi.");
        String code=x.barcode.trim();
        if(books.findByBarcode(code).isPresent()) return bad("Barcode sudah digunakan.");
        return ResponseEntity.ok(books.save(new Book(code,x.title.trim(),safe(x.author),safe(x.category),x.stock)));
    }
    @PutMapping("/books/{id}") public ResponseEntity<?> updateBook(@PathVariable Long id,@RequestBody BookInput x) {
        Book b=books.findById(id).orElse(null); if(b==null)return bad("Buku tidak ditemukan.");
        if(blank(x.title)||x.stock<1)return bad("Judul wajib diisi dan stok minimal 1.");
        int borrowed=b.getStock()-b.getAvailable();
        if(x.stock<borrowed)return bad("Stok tidak boleh lebih kecil dari jumlah buku yang sedang dipinjam.");
        b.setTitle(x.title.trim());b.setAuthor(safe(x.author));b.setCategory(safe(x.category));
        b.setStock(x.stock);b.setAvailable(x.stock-borrowed);
        return ResponseEntity.ok(books.save(b));
    }
    @DeleteMapping("/books/{id}") public ResponseEntity<?> deleteBook(@PathVariable Long id) {
        Book b=books.findById(id).orElse(null);if(b==null)return bad("Buku tidak ditemukan.");
        if(b.getAvailable()!=b.getStock())return bad("Buku masih memiliki transaksi peminjaman aktif.");
        books.delete(b);return ok("Buku berhasil dihapus.");
    }

    @GetMapping("/members") public List<Member> members(){return members.findAll();}
    @PostMapping("/members") public ResponseEntity<?> addMember(@RequestBody MemberInput x) {
        if(blank(x.memberCode)||blank(x.name))return bad("Kode anggota dan nama wajib diisi.");
        if(members.findByMemberCode(x.memberCode.trim()).isPresent())return bad("Kode anggota sudah digunakan.");
        return ResponseEntity.ok(members.save(new Member(x.memberCode.trim(),x.name.trim(),safe(x.phone),safe(x.email),safe(x.address))));
    }
    @PutMapping("/members/{id}") public ResponseEntity<?> updateMember(@PathVariable Long id,@RequestBody MemberInput x) {
        Member m=members.findById(id).orElse(null);if(m==null)return bad("Anggota tidak ditemukan.");
        if(blank(x.name))return bad("Nama anggota wajib diisi.");
        m.setName(x.name.trim());m.setPhone(safe(x.phone));m.setEmail(safe(x.email));m.setAddress(safe(x.address));
        return ResponseEntity.ok(members.save(m));
    }
    @DeleteMapping("/members/{id}") public ResponseEntity<?> deleteMember(@PathVariable Long id) {
        Member m=members.findById(id).orElse(null);if(m==null)return bad("Anggota tidak ditemukan.");
        boolean active=loans.findAll().stream().anyMatch(l->l.getMemberCode().equals(m.getMemberCode())&&"DIPINJAM".equals(l.getStatus()));
        if(active)return bad("Anggota masih memiliki pinjaman aktif.");
        members.delete(m);return ok("Anggota berhasil dihapus.");
    }

    @PostMapping("/borrow") public ResponseEntity<?> borrow(@RequestBody BorrowInput x) {
        if(blank(x.barcode)||blank(x.memberCode))return bad("Barcode buku dan kode anggota wajib diisi.");
        Book b=books.findByBarcode(x.barcode.trim()).orElse(null);if(b==null)return bad("Barcode buku tidak ditemukan.");
        Member m=members.findByMemberCode(x.memberCode.trim()).orElse(null);if(m==null)return bad("Anggota tidak ditemukan. Daftarkan anggota terlebih dahulu.");
        if(b.getAvailable()<1)return bad("Stok buku sedang habis dipinjam.");
        int days=(x.loanDays==null||x.loanDays<1||x.loanDays>30)?7:x.loanDays;
        b.setAvailable(b.getAvailable()-1);books.save(b);
        Loan l=loans.save(new Loan(b.getBarcode(),b.getTitle(),m.getMemberCode(),m.getName(),LocalDate.now(),LocalDate.now().plusDays(days)));
        return ResponseEntity.ok(Map.of("message","Peminjaman berhasil dicatat.","loanId",l.getId(),"dueDate",l.getDueDate().toString()));
    }

    @PostMapping("/return") public ResponseEntity<?> returnBook(@RequestBody ReturnInput x) {
        if(blank(x.barcode))return bad("Barcode buku wajib diisi.");
        Loan l=loans.findFirstByBarcodeAndStatusOrderByIdDesc(x.barcode.trim(),"DIPINJAM").orElse(null);
        if(l==null)return bad("Tidak ada peminjaman aktif untuk barcode tersebut.");
        Book b=books.findByBarcode(x.barcode.trim()).orElse(null);if(b==null)return bad("Data buku tidak ditemukan.");
        LocalDate today=LocalDate.now(); int late=Math.max(0,(int)Duration.between(l.getDueDate().atStartOfDay(),today.atStartOfDay()).toDays());
        long amount=late*FINE_PER_DAY;
        l.setReturnDate(today);l.setStatus("DIKEMBALIKAN");loans.save(l);
        b.setAvailable(b.getAvailable()+1);books.save(b);
        if(amount>0)fines.save(new Fine(l.getId(),l.getMemberName(),l.getBookTitle(),late,amount));
        return ResponseEntity.ok(Map.of("message","Pengembalian berhasil dicatat.","lateDays",late,"fine",amount,"finePerDay",FINE_PER_DAY));
    }

    @GetMapping("/loans") public List<Loan> loans(){return loans.findAllByOrderByIdDesc();}
    @GetMapping("/fines") public List<Fine> fines(){return fines.findAll();}
    @PostMapping("/fines/{id}/pay") public ResponseEntity<?> payFine(@PathVariable Long id) {
        Fine f=fines.findById(id).orElse(null);if(f==null)return bad("Data denda tidak ditemukan.");
        f.setPaymentStatus("LUNAS");f.setPaidDate(LocalDate.now());fines.save(f);return ok("Denda ditandai lunas.");
    }
    @GetMapping("/reports") public Map<String,Object> reports() {
        List<Book> bs=books.findAll();List<Member> ms=members.findAll();List<Loan> ls=loans.findAll();List<Fine> fs=fines.findAll();
        long active=ls.stream().filter(l->"DIPINJAM".equals(l.getStatus())).count();
        long returned=ls.stream().filter(l->"DIKEMBALIKAN".equals(l.getStatus())).count();
        long unpaid=fs.stream().filter(f->!"LUNAS".equals(f.getPaymentStatus())).mapToLong(Fine::getAmount).sum();
        return Map.of("totalBooks",bs.size(),"totalCopies",bs.stream().mapToInt(Book::getStock).sum(),
          "availableCopies",bs.stream().mapToInt(Book::getAvailable).sum(),"totalMembers",ms.size(),
          "activeLoans",active,"returnedLoans",returned,"totalTransactions",ls.size(),
          "unpaidFines",unpaid,"fineTransactions",fs.size());
    }

    private boolean blank(String s){return s==null||s.isBlank();}
    private String safe(String s){return s==null?"":s.trim();}
    private ResponseEntity<Map<String,String>> bad(String msg){return ResponseEntity.badRequest().body(Map.of("message",msg));}
    private ResponseEntity<Map<String,String>> ok(String msg){return ResponseEntity.ok(Map.of("message",msg));}
    public static class BookInput {public String barcode,title,author,category;public int stock;}
    public static class MemberInput {public String memberCode,name,phone,email,address;}
    public static class BorrowInput {public String barcode,memberCode;public Integer loanDays;}
    public static class ReturnInput {public String barcode;}
}
