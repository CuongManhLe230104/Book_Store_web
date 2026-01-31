package nhom5.lemanhcuong.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "books")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "Tên sách không được để trống")
    @Column(nullable = false, length = 200)
    private String title;
    
    @NotBlank(message = "Tác giả không được để trống")
    @Column(nullable = false, length = 100)
    private String author;
    
    @Min(value = 1000, message = "Năm xuất bản phải lớn hơn 1000")
    @Max(value = 9999, message = "Năm xuất bản phải nhỏ hơn 10000")
    @Column(name = "publication_year")
    private int publicationYear;
    
    @Min(value = 0, message = "Giá sách phải lớn hơn hoặc bằng 0")
    @Column(nullable = false)
    private double price;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    @ToString.Exclude
    @JsonIgnoreProperties({"books", "hibernateLazyInitializer", "handler"})
    private Category category;
    //constructor, getter, setter, toString, default constructor, copy constructor
    /* 
    public Book() {
    }
    //default constructor
    public Book(int bookId, String title, String author, int publicationYear, double price) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.price = price;
    }
    //getter
    public int getBookId() {
        return bookId;
    }
    public String getTitle() {
        return title;
    }
    public String getAuthor() {
        return author;
    }
    public int getPublicationYear() {
        return publicationYear;
    }
    public double getPrice() {
        return price;
    }
    //setter
    public void setBookId(int bookId) {
        this.bookId = bookId;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public void setAuthor(String author) {
        this.author = author;
    }
    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }
    public void setPrice(double price) {
        this.price = price;
    }
    //toString
    @Override
    public String toString() {
        return "Book{" +
                "bookId=" + bookId +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", publicationYear=" + publicationYear +
                ", price=" + price +
                '}';
    }
                */
}
