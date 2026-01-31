package nhom5.lemanhcuong.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.proxy.HibernateProxy;

import java.util.ArrayList; 
import java.util.List;
import java.util.Objects; 

@Getter 
@Setter 
@ToString 
@RequiredArgsConstructor 
@AllArgsConstructor 
@Builder 
@Entity 
@Table(name = "category") 
public class Category { 
    @Id 
    @GeneratedValue(strategy = GenerationType.IDENTITY) 
    @Column(name = "id") 
    private Long id; 
 
    @Column(name = "name", length = 50, nullable = false) 
    private String name; 
 
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL) 
    @ToString.Exclude
    @JsonIgnoreProperties({"category", "hibernateLazyInitializer", "handler"})
    private List<Book> books = new ArrayList<>(); 
 
    @Override 
    public boolean equals(Object o) { 
        if (this == o) return true; 
        if (o == null || !(o instanceof Category)) return false; 
        Category category = (Category) o; 
        return getId() != null && Objects.equals(getId(), category.getId()); 
    } 
 
    @Override 
    public int hashCode() { 
        return getClass().hashCode(); 
    } 
} 