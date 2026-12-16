package id.smartlibrary;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name="fines")
public class Fine {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    private Long loanId;
    private String memberName;
    private String bookTitle;
    private int lateDays;
    private long amount;
    private LocalDate paidDate;
    private String paymentStatus;

    public Fine() {}
    public Fine(Long loanId,String memberName,String bookTitle,int lateDays,long amount) {
        this.loanId=loanId; this.memberName=memberName; this.bookTitle=bookTitle;
        this.lateDays=lateDays; this.amount=amount; this.paymentStatus="BELUM BAYAR";
    }
    public Long getId(){return id;}
    public Long getLoanId(){return loanId;}
    public String getMemberName(){return memberName;}
    public String getBookTitle(){return bookTitle;}
    public int getLateDays(){return lateDays;}
    public long getAmount(){return amount;}
    public LocalDate getPaidDate(){return paidDate;}
    public String getPaymentStatus(){return paymentStatus;}
    public void setPaidDate(LocalDate v){paidDate=v;}
    public void setPaymentStatus(String v){paymentStatus=v;}
}
