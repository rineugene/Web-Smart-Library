package id.smartlibrary;

import jakarta.persistence.*;

@Entity
@Table(name="books")
public class Book {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=80)
    private String barcode;
    @Column(nullable=false)
    private String title;
    private String author;
    private String category;
    private int stock;
    private int available;

    public Book() {}
    public Book(String barcode, String title, String author, String category, int stock) {
        this.barcode=barcode; this.title=title; this.author=author;
        this.category=category; this.stock=stock; this.available=stock;
    }
    public Long getId(){return id;}
    public String getBarcode(){return barcode;}
    public String getTitle(){return title;}
    public String getAuthor(){return author;}
    public String getCategory(){return category;}
    public int getStock(){return stock;}
    public int getAvailable(){return available;}
    public void setBarcode(String v){barcode=v;}
    public void setTitle(String v){title=v;}
    public void setAuthor(String v){author=v;}
    public void setCategory(String v){category=v;}
    public void setStock(int v){stock=v;}
    public void setAvailable(int v){available=v;}
}
