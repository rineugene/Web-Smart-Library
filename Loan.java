package id.smartlibrary;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="loans")
public class Loan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private String barcode;
    private String bookTitle;
    private String memberCode;
    private String memberName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;

    public Loan() {}
    public Loan(String barcode,String bookTitle,String memberCode,String memberName,LocalDate borrowDate,LocalDate dueDate) {
        this.barcode=barcode; this.bookTitle=bookTitle; this.memberCode=memberCode;
        this.memberName=memberName; this.borrowDate=borrowDate; this.dueDate=dueDate; this.status="DIPINJAM";
    }
    public Long getId(){return id;}
    public String getBarcode(){return barcode;}
    public String getBookTitle(){return bookTitle;}
    public String getMemberCode(){return memberCode;}
    public String getMemberName(){return memberName;}
    public LocalDate getBorrowDate(){return borrowDate;}
    public LocalDate getDueDate(){return dueDate;}
    public LocalDate getReturnDate(){return returnDate;}
    public String getStatus(){return status;}
    public void setReturnDate(LocalDate v){returnDate=v;}
    public void setStatus(String v){status=v;}
}
