package notemanager.auth;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);

    @Transactional
    @Modifying(clearAutomatically = true)
    @Query("update Account a set a.displayUsername = :spelling where a.id = :id and a.displayUsername is null")
    void setInitialDisplayUsername(long id, String spelling);
}
