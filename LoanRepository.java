package id.smartlibrary;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface LoanRepository extends JpaRepository<Loan,Long> {
    List<Loan> findAllByOrderByIdDesc();
    Optional<Loan> findFirstByBarcodeAndStatusOrderByIdDesc(String barcode,String status);
}
